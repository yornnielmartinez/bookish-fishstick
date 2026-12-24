package dev.kubetv.feature.home

import dev.kubetv.core.model.AccountSession
import dev.kubetv.core.model.GameInstance
import dev.kubetv.core.model.LaunchState
import dev.kubetv.core.model.RamProfile

enum class HomeTab(val label: String) {
    PLAY("Play"),
    INSTANCES("Instancias"),
    CONTROLS("Controles"),
    LOGS("Logs"),
}

data class HomeUiState(
    val isLoading: Boolean = true,
    val isAndroidTv: Boolean = false,
    val totalDeviceRamMb: Int = 2048,
    val nativeSubmodulesEnabled: Boolean = false,
    val activeTab: HomeTab = HomeTab.PLAY,
    val account: AccountSession? = null,
    val instances: List<GameInstance> = emptyList(),
    val selectedInstanceId: String? = null,
    val ramProfiles: List<RamProfile> = emptyList(),
    val launchState: LaunchState = LaunchState.Idle,
    val showRamPicker: Boolean = false,
) {
    val selectedInstance: GameInstance?
        get() = instances.find { it.id == selectedInstanceId } ?: instances.firstOrNull()
}
