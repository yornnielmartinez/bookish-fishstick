package dev.kubetv.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import dev.kubetv.core.engine.luanti.LuantiEngineManager
import dev.kubetv.core.model.LocalPlayerProfile
import dev.kubetv.core.model.LuantiInstallState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    private val luantiManager: LuantiEngineManager,
) : ViewModel() {

    private val activeTab = MutableStateFlow(HomeTab.PLAY)
    private val showCreateProfileDialog = MutableStateFlow(false)

    val uiState: StateFlow<HomeUiState> = combine(
        activeTab,
        luantiManager.installState,
        luantiManager.profileStore.profiles,
        luantiManager.profileStore.activeProfileId,
        luantiManager.statusMessage,
        showCreateProfileDialog,
    ) { values ->
        val tab = values[0] as HomeTab
        val installState = values[1] as LuantiInstallState
        @Suppress("UNCHECKED_CAST")
        val profiles = values[2] as List<LocalPlayerProfile>
        val activeProfileId = values[3] as String
        val statusMessage = values[4] as String?
        val showDialog = values[5] as Boolean

        HomeUiState(
            isAndroidTv = luantiManager.isAndroidTv,
            detectedAbi = luantiManager.detectedAbi,
            totalDeviceRamMb = luantiManager.totalRamMb,
            activeTab = tab,
            installState = installState,
            profiles = profiles,
            activeProfileId = activeProfileId,
            statusMessage = statusMessage,
            showCreateProfileDialog = showDialog,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(
            isAndroidTv = luantiManager.isAndroidTv,
            detectedAbi = luantiManager.detectedAbi,
            totalDeviceRamMb = luantiManager.totalRamMb,
        ),
    )

    init {
        luantiManager.refreshInstallStatus()
    }

    fun selectTab(tab: HomeTab) {
        activeTab.value = tab
    }

    fun refreshStatus() {
        luantiManager.refreshInstallStatus()
    }

    fun onPrimaryAction() {
        when (uiState.value.installState) {
            is LuantiInstallState.Installed -> luantiManager.launchLuanti()
            is LuantiInstallState.ReadyToInstall -> luantiManager.installDownloadedApk()
            is LuantiInstallState.Downloading -> Unit
            is LuantiInstallState.Checking -> luantiManager.refreshInstallStatus()
            is LuantiInstallState.NotInstalled,
            is LuantiInstallState.Error,
            -> {
                viewModelScope.launch {
                    luantiManager.downloadOfficialApk()
                }
            }
        }
    }

    fun selectProfile(profileId: String) {
        luantiManager.profileStore.setActiveProfile(profileId)
    }

    fun createProfile(name: String) {
        luantiManager.profileStore.addProfile(name)
        showCreateProfileDialog.value = false
    }

    fun deleteProfile(profileId: String) {
        luantiManager.profileStore.deleteProfile(profileId)
    }

    fun toggleProfilesDialog(visible: Boolean) {
        showCreateProfileDialog.value = visible
    }

    fun openGameUrl(url: String) {
        luantiManager.openExternalUrl(url)
    }

    fun dismissMessage() {
        luantiManager.clearStatusMessage()
    }

    class Factory(
        private val luantiManager: LuantiEngineManager,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(luantiManager) as T
        }
    }
}
