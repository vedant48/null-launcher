package com.vedant.nullapp.updater

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import android.os.Build
import com.vedant.nullapp.core.model.CardJson
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import java.io.File
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * The whole update path: check, download into cache, verify the hash, hand the
 * file to the system installer. Nothing here installs without a tap.
 */
@Singleton
class UpdateRepository @Inject constructor(
    private val client: HttpClient,
    private val checker: UpdateChecker,
    private val installer: UpdateInstaller,
    private val preferences: UpdatePreferences,
    @ApplicationContext private val context: Context,
) {

    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state: StateFlow<UpdateState> = _state

    /**
     * Asks GitHub for the latest release, at most once every few hours: a
     * launcher starts far too often to hit the network on every unlock.
     */
    suspend fun check(currentVersionCode: Int, force: Boolean = false) {
        if (_state.value is UpdateState.Downloading) return
        val now = System.currentTimeMillis()
        if (!force && !preferences.isDue(now)) return
        _state.value = UpdateState.Checking
        _state.value = checker.latest(currentVersionCode, Build.SUPPORTED_ABIS.toList())
        preferences.markChecked(now)
    }

    fun dismiss() {
        if (_state.value !is UpdateState.Downloading) _state.value = UpdateState.Idle
    }

    fun canInstall(): Boolean = installer.canInstall()

    fun permissionIntent() = installer.permissionIntent()

    /** Downloads the APK for this device, verifies its SHA-256, then opens the installer. */
    suspend fun downloadAndInstall(versionName: String, assetKey: String): Boolean = withContext(Dispatchers.IO) {
        val previous = _state.value
        _state.value = UpdateState.Downloading
        try {
            val release = fetchLatestRelease()
                ?: return@withContext fail("Could not read the latest release", previous)
            val manifest = release.manifest ?: return@withContext fail("update.json is missing", previous)
            val asset = manifest.assets[assetKey] ?: manifest.assets[AbiKeys.UNIVERSAL]
                ?: return@withContext fail("No APK for this device in the release", previous)
            val url = release.urls[asset.name]
                ?: return@withContext fail("${asset.name} is not attached to the release", previous)

            val response = client.get(url)
            if (!response.status.isSuccess()) {
                return@withContext fail("Download answered ${response.status.value}", previous)
            }
            val bytes: ByteArray = response.body()
            val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
                .joinToString("") { "%02x".format(it) }
            if (!digest.equals(asset.sha256, ignoreCase = true)) {
                return@withContext fail("The download did not match its SHA-256", previous)
            }

            val dir = File(context.cacheDir, "updates").apply { mkdirs() }
            val file = File(dir, asset.name)
            file.writeBytes(bytes)
            if (!installer.install(file)) {
                return@withContext fail("The system installer did not open", previous)
            }
            _state.value = UpdateState.Ready(versionName, file.absolutePath)
            true
        } catch (t: Throwable) {
            fail(t.message ?: "Update failed", previous)
        }
    }

    private fun fail(message: String, previous: UpdateState): Boolean {
        _state.value = if (previous is UpdateState.Available) previous else UpdateState.Failed(message)
        return false
    }

    private data class Release(val manifest: UpdateManifest?, val urls: Map<String, String>)

    private suspend fun fetchLatestRelease(): Release? {
        val response = client.get("https://api.github.com/repos/vedant48/null-launcher/releases/latest")
        if (!response.status.isSuccess()) return null
        val assets = Json.parseToJsonElement(response.bodyAsText()).jsonObject["assets"]?.jsonArray ?: return null
        val objects = assets.mapNotNull { it.jsonObject }
        val urls = objects.mapNotNull { asset ->
            val name = asset["name"]?.jsonPrimitive?.content ?: return@mapNotNull null
            val url = asset["browser_download_url"]?.jsonPrimitive?.content ?: return@mapNotNull null
            name to url
        }.toMap()
        val manifestUrl = urls["update.json"] ?: return Release(null, urls)
        val body = client.get(manifestUrl)
        if (!body.status.isSuccess()) return Release(null, urls)
        val manifest = runCatching {
            CardJson.format.decodeFromString(UpdateManifest.serializer(), body.bodyAsText())
        }.getOrNull()
        return Release(manifest, urls)
    }
}
