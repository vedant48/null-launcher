package com.vedant.nullapp.updater

import com.vedant.nullapp.core.model.CardJson
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** Reads the latest release and its update.json asset. Never throws. */
class UpdateChecker @Inject constructor(
    private val client: HttpClient,
    private val config: UpdateConfig,
) {

    suspend fun latest(currentVersionCode: Int, deviceAbis: List<String>): UpdateState = withContext(Dispatchers.IO) {
        try {
            val release = client.get("${config.apiBase}/repos/${config.repo}/releases/latest") {
                header("Accept", "application/vnd.github+json")
            }
            if (!release.status.isSuccess()) {
                return@withContext UpdateState.Failed("GitHub answered ${release.status.value}")
            }
            val root = Json.parseToJsonElement(release.bodyAsText()).jsonObject
            val assets = root["assets"]?.jsonArray ?: return@withContext UpdateState.Failed("Release has no assets")
            val manifestUrl = assets.mapNotNull { it.jsonObject }
                .firstOrNull { it["name"]?.jsonPrimitive?.content == "update.json" }
                ?.get("browser_download_url")?.jsonPrimitive?.content
                ?: return@withContext UpdateState.Failed("Release has no update.json")

            val manifestResponse = client.get(manifestUrl)
            if (!manifestResponse.status.isSuccess()) {
                return@withContext UpdateState.Failed("update.json answered ${manifestResponse.status.value}")
            }
            val manifest = CardJson.format.decodeFromString(
                UpdateManifest.serializer(),
                manifestResponse.bodyAsText(),
            )
            if (manifest.versionCode <= currentVersionCode) {
                return@withContext UpdateState.Idle
            }
            UpdateState.Available(
                versionName = manifest.versionName,
                versionCode = manifest.versionCode,
                assetKey = AbiKeys.forDevice(deviceAbis, manifest.assets.keys),
            )
        } catch (t: Throwable) {
            UpdateState.Failed(t.message ?: "Update check failed")
        }
    }
}

data class UpdateConfig(
    val repo: String = "vedant48/null-launcher",
    val apiBase: String = "https://api.github.com",
)
