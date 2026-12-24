package dev.kubetv.core.engine

import android.content.Context
import dev.kubetv.core.model.AccountSession
import dev.kubetv.core.model.GameInstance
import dev.kubetv.core.model.LaunchState
import dev.kubetv.core.model.LogEntry
import dev.kubetv.core.model.LogLevel
import dev.kubetv.core.model.ModLoader
import dev.kubetv.core.model.RamProfileCalculator
import dev.kubetv.core.model.RendererBackend
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow

/**
 * Default adapter ready to delegate to upstream `git.artdeell.mojo.*` classes once
 * `vendor/mojo` submodules are enabled (`-Pkubetv.enableNativeSubmodules=true`).
 *
 * When native submodules are disabled, it runs with safe local sample state so the
 * Mobile + Android TV Compose UI, animations, and CI/CD pipeline can be developed and tested immediately.
 */
class DefaultMojoEngineBridge(
    context: Context,
) : MojoEngineBridge {

    override val paths: EnginePaths = EnginePaths.fromContext(context)
    override val capabilities: EngineCapabilities = EngineCapabilities.detect(context)

    private val _launchState = MutableStateFlow<LaunchState>(LaunchState.Idle)
    override val launchState: StateFlow<LaunchState> = _launchState.asStateFlow()

    private val _activeAccount = MutableStateFlow<AccountSession?>(null)
    override val activeAccount: StateFlow<AccountSession?> = _activeAccount.asStateFlow()

    private val _instances = MutableStateFlow<List<GameInstance>>(emptyList())
    override val instances: StateFlow<List<GameInstance>> = _instances.asStateFlow()

    private val _inputConfiguration = MutableStateFlow(
        InputConfiguration.defaultFor(capabilities.isAndroidTv),
    )
    override val inputConfiguration: StateFlow<InputConfiguration> = _inputConfiguration.asStateFlow()

    override suspend fun refreshInstances() {
        // Simulate asynchronous metadata scan (displays skeleton loaders on first load)
        delay(650)

        val safeDefaultRam = RamProfileCalculator
            .safeCapMb(capabilities.totalRamMb, capabilities.isAndroidTv)
            .coerceAtMost(1536)

        val defaultRenderer = if (capabilities.isAndroidTv) {
            RendererBackend.GL4ES
        } else {
            RendererBackend.LTW
        }

        // TODO(native): Replace with git.artdeell.mojo.instances.Instances.loadAll()
        _instances.value = listOf(
            GameInstance(
                id = "survival-1-21-4",
                name = "Supervivencia TV",
                minecraftVersion = "1.21.4",
                modLoader = ModLoader.FABRIC,
                modLoaderVersion = "0.16.10",
                runtimeName = "OpenJDK 21",
                renderer = defaultRenderer,
                allocatedRamMb = safeDefaultRam,
                lastPlayedEpochMs = System.currentTimeMillis() - 86_400_000L,
                playTimeMinutes = 420,
                accentHex = 0xFF39D98A,
            ),
            GameInstance(
                id = "vanilla-classic",
                name = "Vanilla Clásico",
                minecraftVersion = "1.12.2",
                modLoader = ModLoader.FORGE,
                modLoaderVersion = "14.23.5.2860",
                runtimeName = "OpenJDK 8",
                renderer = RendererBackend.GL4ES,
                allocatedRamMb = safeDefaultRam.coerceAtMost(1024),
                lastPlayedEpochMs = System.currentTimeMillis() - 604_800_000L,
                playTimeMinutes = 195,
                accentHex = 0xFF56CCF2,
            ),
            GameInstance(
                id = "neoforge-co-op",
                name = "Co-op Modpack",
                minecraftVersion = "1.21.1",
                modLoader = ModLoader.NEOFORGE,
                modLoaderVersion = "21.1.122",
                runtimeName = "OpenJDK 21",
                renderer = if (capabilities.supportsVulkan) RendererBackend.LTW else RendererBackend.GL4ES,
                allocatedRamMb = RamProfileCalculator
                    .safeCapMb(capabilities.totalRamMb, capabilities.isAndroidTv)
                    .coerceAtMost(2560),
                modpackSource = "Modrinth",
                playTimeMinutes = 85,
                accentHex = 0xFFFFB74D,
            ),
        )
    }

    override suspend fun signInWithMicrosoft() {
        // IMPORTANT: No client secrets are hardcoded. Delegate to MojoLauncher's
        // git.artdeell.mojo.authenticator.BackgroundLogin using the user's official
        // Microsoft OAuth flow and Minecraft: Java Edition entitlement check.
        _activeAccount.value = AccountSession(
            profileId = "pending-oauth",
            username = "Requiere login Microsoft",
            isMicrosoftAuthenticated = false,
            ownsJavaEdition = false,
        )
    }

    override suspend fun signOut() {
        _activeAccount.value = null
    }

    override suspend fun updateInstance(instance: GameInstance) {
        val safeCap = RamProfileCalculator.safeCapMb(capabilities.totalRamMb, capabilities.isAndroidTv)
        val clamped = instance.copy(allocatedRamMb = instance.allocatedRamMb.coerceIn(512, safeCap.coerceAtLeast(512)))
        _instances.value = _instances.value.map { current ->
            if (current.id == clamped.id) clamped else current
        }
        // TODO(native): Persist via git.artdeell.mojo.instances.Instance.write()
    }

    override suspend fun installModLoader(instanceId: String, loader: ModLoader, loaderVersion: String) {
        _launchState.value = LaunchState.PreparingRuntime(
            instanceId = instanceId,
            stepLabel = "Instalando ${loader.displayName} $loaderVersion…",
            progress = 0.5f,
        )
        delay(500)
        _instances.value = _instances.value.map { current ->
            if (current.id == instanceId) {
                current.copy(modLoader = loader, modLoaderVersion = loaderVersion)
            } else {
                current
            }
        }
        _launchState.value = LaunchState.Idle
    }

    override suspend fun launchInstance(instanceId: String) {
        val instance = _instances.value.find { it.id == instanceId } ?: return

        if (!capabilities.nativeSubmodulesEnabled) {
            _launchState.value = LaunchState.Error(
                instanceId = instanceId,
                message = "Motor nativo MojoLauncher no compilado en este build. " +
                    "Inicializa vendor/mojo y compila con -Pkubetv.enableNativeSubmodules=true.",
                logPath = "${paths.logsDir.absolutePath}/latestlog.txt",
            )
            return
        }

        _launchState.value = LaunchState.PreparingRuntime(
            instanceId = instanceId,
            stepLabel = "Verificando ${instance.runtimeName} (${instance.renderer.displayName})…",
            progress = 0.35f,
        )
        delay(400)
        _launchState.value = LaunchState.Launching(instanceId = instanceId)
        // TODO(native): Start isolated git.artdeell.mojo.game.GameActivity with instance extras
    }

    override fun observeLogs(instanceId: String): Flow<List<LogEntry>> = flow {
        emit(
            listOf(
                LogEntry(
                    timestampMs = System.currentTimeMillis(),
                    level = LogLevel.INFO,
                    tag = "KubeTV/Engine",
                    message = "Instancia=$instanceId | TV=${capabilities.isAndroidTv} | " +
                        "RAM=${capabilities.totalRamMb} MB | Nativos=${capabilities.nativeSubmodulesEnabled}",
                ),
                LogEntry(
                    timestampMs = System.currentTimeMillis(),
                    level = LogLevel.INFO,
                    tag = "KubeTV/Input",
                    message = "Modo entrada=${_inputConfiguration.value.mode.displayName} | " +
                        "SDL3=${_inputConfiguration.value.enableSdl3GamepadBackend}",
                ),
            ),
        )
    }

    override fun setInputConfiguration(config: InputConfiguration) {
        _inputConfiguration.value = config
    }
}
