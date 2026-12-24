package dev.kubetv.core.model

import kotlinx.serialization.Serializable
import kotlin.math.min

@Serializable
enum class FormFactor {
    PHONE,
    TABLET,
    ANDROID_TV,
}

@Serializable
data class RamProfile(
    val id: String,
    val label: String,
    val heapMb: Int,
    val description: String,
    val isRecommendedForTv: Boolean = false,
    val isUnsafeForDevice: Boolean = false,
)

/**
 * Calculates safe JVM heap profiles based on physical device RAM so low-memory
 * Android TV boxes (1.5 GB - 3 GB) avoid Android LMK kills during chunk loading.
 */
object RamProfileCalculator {
    private const val MIN_HEAP_MB = 512
    private const val TV_SAFETY_RESERVE_MB = 768
    private const val MOBILE_SAFETY_RESERVE_MB = 640

    fun safeCapMb(totalDeviceRamMb: Int, isTvDevice: Boolean): Int {
        val reserve = if (isTvDevice) TV_SAFETY_RESERVE_MB else MOBILE_SAFETY_RESERVE_MB
        val computed = (totalDeviceRamMb - reserve).coerceAtLeast(MIN_HEAP_MB)
        // Round down to nearest 128 MB step for predictable JVM ergonomics
        return (computed / 128) * 128
    }

    fun buildProfiles(totalDeviceRamMb: Int, isTvDevice: Boolean): List<RamProfile> {
        val safeCap = safeCapMb(totalDeviceRamMb, isTvDevice)
        val presets = listOf(
            RamProfile(
                id = "eco",
                label = "Eco (TV Box 1.5–2 GB)",
                heapMb = 768,
                description = "Estable para versiones clásicas y Vanilla ligero",
                isRecommendedForTv = totalDeviceRamMb <= 2048,
            ),
            RamProfile(
                id = "balanced",
                label = "Equilibrado",
                heapMb = min(1536, safeCap).coerceAtLeast(MIN_HEAP_MB),
                description = "Recomendado para Vanilla 1.20+ o Fabric con Sodium",
                isRecommendedForTv = totalDeviceRamMb in 2049..4096,
            ),
            RamProfile(
                id = "modded",
                label = "Modpacks",
                heapMb = 2560,
                description = "Ideal para Forge / NeoForge / Fabric con 50+ mods",
                isRecommendedForTv = isTvDevice && totalDeviceRamMb > 4096,
            ),
            RamProfile(
                id = "max",
                label = "Alto rendimiento",
                heapMb = 4096,
                description = "Solo para dispositivos de 6 GB+ RAM física",
            ),
        )

        return presets.map { profile ->
            profile.copy(isUnsafeForDevice = profile.heapMb > safeCap)
        }
    }
}
