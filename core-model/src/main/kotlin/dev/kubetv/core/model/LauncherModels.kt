package dev.kubetv.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class ModLoader(val displayName: String) {
    VANILLA("Vanilla"),
    FABRIC("Fabric"),
    FORGE("Forge"),
    NEOFORGE("NeoForge"),
    QUILT("Quilt"),
}

/**
 * Renderer identifiers aligned with MojoLauncher's GameRenderer / Renderers definitions.
 */
@Serializable
enum class RendererBackend(
    val mojoId: String,
    val displayName: String,
    val summary: String,
    val requiresVulkan: Boolean = false,
) {
    LTW(
        mojoId = "opengles3_ltw",
        displayName = "OpenLTW",
        summary = "Core OpenGL sobre OpenGL ES 3 (recomendado para 1.17+)",
    ),
    GL4ES(
        mojoId = "opengles2",
        displayName = "GL4ES",
        summary = "OpenGL 2.x de compatibilidad (recomendado para TV boxes antiguos / clásicas)",
    ),
    FREEDRENO(
        mojoId = "mesa_freedreno",
        displayName = "Freedreno",
        summary = "Mesa3D nativo para GPU Qualcomm Adreno",
    ),
    ZINK(
        mojoId = "mesa_zink",
        displayName = "Zink",
        summary = "OpenGL sobre Vulkan (requiere driver Vulkan estable)",
        requiresVulkan = true,
    ),
    TURNIP_ZINK(
        mojoId = "mesa_turnip_zink",
        displayName = "Turnip + Zink",
        summary = "Driver Turnip externo + Zink para Adreno",
        requiresVulkan = true,
    ),
}

@Serializable
enum class InputMode(val displayName: String) {
    TOUCH_CONTROLS("Controles táctiles"),
    GAMEPAD_SDL3("Mando / Gamepad (SDL3)"),
    KEYBOARD_MOUSE("Teclado y ratón"),
    TV_DPAD_HYBRID("D-pad / Mando TV"),
}

@Serializable
data class GameInstance(
    val id: String,
    val name: String,
    val minecraftVersion: String,
    val modLoader: ModLoader = ModLoader.VANILLA,
    val modLoaderVersion: String? = null,
    val runtimeName: String = "Internal (OpenJDK)",
    val renderer: RendererBackend = RendererBackend.GL4ES,
    val allocatedRamMb: Int = 1536,
    val lastPlayedEpochMs: Long? = null,
    val playTimeMinutes: Long = 0,
    val modpackSource: String? = null,
    val iconPath: String? = null,
    val accentHex: Long = 0xFF39D98A,
    val sharedData: Boolean = false,
    val customJvmArgs: String? = null,
)

@Serializable
data class AccountSession(
    val profileId: String,
    val username: String,
    val isMicrosoftAuthenticated: Boolean,
    val ownsJavaEdition: Boolean,
    val skinHeadUrl: String? = null,
)

@Serializable
sealed interface LaunchState {
    data object Idle : LaunchState

    data class PreparingRuntime(
        val instanceId: String,
        val stepLabel: String,
        val progress: Float,
    ) : LaunchState

    data class Launching(
        val instanceId: String,
        val pidHint: String? = null,
    ) : LaunchState

    data class Running(
        val instanceId: String,
        val elapsedSeconds: Long,
    ) : LaunchState

    data class Error(
        val instanceId: String,
        val message: String,
        val logPath: String? = null,
    ) : LaunchState
}

@Serializable
data class LogEntry(
    val timestampMs: Long,
    val level: LogLevel,
    val tag: String,
    val message: String,
)

@Serializable
enum class LogLevel {
    DEBUG,
    INFO,
    WARN,
    ERROR,
}
