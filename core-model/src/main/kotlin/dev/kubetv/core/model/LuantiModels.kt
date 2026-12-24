package dev.kubetv.core.model

import kotlinx.serialization.Serializable

/**
 * Real offline/local player profile stored purely on device for Luanti (Minetest).
 * Requires no Microsoft account, cloud login, or paid license.
 */
@Serializable
data class LocalPlayerProfile(
    val id: String,
    val displayName: String,
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val preferredGameName: String = "Minetest Game",
    val viewRangeBlocks: Int = 100,
    val accentHex: Long = 0xFF39D98A,
)

@Serializable
sealed interface LuantiInstallState {
    data object Checking : LuantiInstallState
    data object NotInstalled : LuantiInstallState
    data class Installed(
        val packageName: String,
        val versionName: String,
        val versionCode: Long,
    ) : LuantiInstallState
    data class Downloading(
        val abi: String,
        val progress: Float,
        val downloadedMb: Float,
        val totalMb: Float,
    ) : LuantiInstallState
    data class ReadyToInstall(
        val apkPath: String,
        val abi: String,
    ) : LuantiInstallState
    data class Error(
        val message: String,
    ) : LuantiInstallState
}

@Serializable
data class LuantiGamePreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val contentDbUrl: String,
    val tag: String,
    val accentHex: Long,
)
