package dev.kubetv.core.engine

import dev.kubetv.core.model.AccountSession
import dev.kubetv.core.model.GameInstance
import dev.kubetv.core.model.LaunchState
import dev.kubetv.core.model.LogEntry
import dev.kubetv.core.model.ModLoader
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Decouples Jetpack Compose UI (Mobile & Android TV) from MojoLauncher's
 * Fragment/View, JNI, and runtime internals (`git.artdeell.mojo.*`).
 */
interface MojoEngineBridge {
    val capabilities: EngineCapabilities
    val paths: EnginePaths
    val launchState: StateFlow<LaunchState>
    val activeAccount: StateFlow<AccountSession?>
    val instances: StateFlow<List<GameInstance>>
    val inputConfiguration: StateFlow<InputConfiguration>

    /** Loads instances from MojoLauncher-compatible metadata JSON files. */
    suspend fun refreshInstances()

    /** Starts the official Microsoft OAuth2 / Minecraft ownership verification flow (no embedded secrets). */
    suspend fun signInWithMicrosoft()

    /** Clears active session tokens from encrypted local storage. */
    suspend fun signOut()

    /** Updates RAM/renderer/runtime parameters with device-safe OOM guardrails. */
    suspend fun updateInstance(instance: GameInstance)

    /** Triggers Fabric, Forge, NeoForge, or Quilt installation via MojoLauncher's installer pipeline. */
    suspend fun installModLoader(instanceId: String, loader: ModLoader, loaderVersion: String)

    /** Launches the selected instance inside the isolated `:game` process. */
    suspend fun launchInstance(instanceId: String)

    /** Streams structured runtime/crash logs from `logs/latestlog.txt`. */
    fun observeLogs(instanceId: String): Flow<List<LogEntry>>

    /** Updates input mode (Touch overlay, SDL3 Gamepad, Keyboard/Mouse, or TV D-pad hybrid). */
    fun setInputConfiguration(config: InputConfiguration)
}
