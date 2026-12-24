package dev.kubetv.core.engine

import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import dev.kubetv.core.model.RendererBackend
import java.io.File

/**
 * Centralized runtime and directory layout contract aligned with MojoLauncher's
 * internal storage layout so OpenJDK runtimes, instances, and modloaders remain compatible.
 */
data class EnginePaths(
    val rootDir: File,
    val runtimesDir: File,
    val instancesDir: File,
    val controlsDir: File,
    val logsDir: File,
    val cacheDir: File,
) {
    companion object {
        fun fromContext(context: Context): EnginePaths {
            val base = context.getExternalFilesDir(null) ?: context.filesDir
            return EnginePaths(
                rootDir = base,
                runtimesDir = File(context.filesDir, "runtimes"),
                instancesDir = File(base, "instances"),
                controlsDir = File(base, "controlmap"),
                logsDir = File(base, "logs"),
                cacheDir = File(context.cacheDir, "mojo_cache"),
            )
        }
    }
}

data class EngineCapabilities(
    val nativeSubmodulesEnabled: Boolean,
    val isAndroidTv: Boolean,
    val totalRamMb: Int,
    val supportsVulkan: Boolean,
    val supportedRenderers: List<RendererBackend>,
) {
    companion object {
        fun detect(context: Context): EngineCapabilities {
            val pm = context.packageManager
            val isTv = pm.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
            val supportsVulkan = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                pm.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_VERSION)
            } else {
                false
            }
            val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            val memInfo = ActivityManager.MemoryInfo()
            activityManager?.getMemoryInfo(memInfo)
            val totalRamMb = (memInfo.totalMem / (1024L * 1024L)).toInt().coerceAtLeast(1024)

            val renderers = RendererBackend.entries.filter { backend ->
                !backend.requiresVulkan || supportsVulkan
            }

            return EngineCapabilities(
                nativeSubmodulesEnabled = BuildConfig.NATIVE_SUBMODULES_ENABLED,
                isAndroidTv = isTv,
                totalRamMb = totalRamMb,
                supportsVulkan = supportsVulkan,
                supportedRenderers = renderers,
            )
        }
    }
}
