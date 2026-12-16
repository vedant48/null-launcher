package com.vedant.nullapp.updater

import kotlinx.serialization.Serializable

/** The update.json asset published with every release. */
@Serializable
data class UpdateManifest(
    val versionCode: Int,
    val versionName: String,
    val assets: Map<String, UpdateAsset> = emptyMap(),
)

@Serializable
data class UpdateAsset(
    val name: String,
    val sha256: String,
)

/** The asset keys update.json is expected to carry. */
object AbiKeys {
    const val ARM64 = "arm64-v8a"
    const val ARMV7 = "armeabi-v7a"
    const val X86_64 = "x86_64"
    const val UNIVERSAL = "universal"

    /** Picks the asset key for this device, falling back to the universal APK. */
    fun forDevice(supportedAbis: List<String>, available: Set<String>): String {
        val match = supportedAbis.firstOrNull { it in available && it != UNIVERSAL }
        return match ?: UNIVERSAL
    }
}

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data class Available(val versionName: String, val versionCode: Int, val assetKey: String) : UpdateState
    data object Downloading : UpdateState
    data class Ready(val versionName: String, val filePath: String) : UpdateState
    data class Failed(val message: String) : UpdateState
}


/** The running build, so the updater can compare version codes. */
data class AppVersion(val versionCode: Int, val versionName: String)
