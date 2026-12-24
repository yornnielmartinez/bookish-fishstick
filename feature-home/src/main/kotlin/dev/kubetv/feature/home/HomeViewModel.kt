package dev.kubetv.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import dev.kubetv.core.engine.MojoEngineBridge
import dev.kubetv.core.model.RamProfile
import dev.kubetv.core.model.RamProfileCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    private val engineBridge: MojoEngineBridge,
) : ViewModel() {

    private val isLoading = MutableStateFlow(true)
    private val activeTab = MutableStateFlow(HomeTab.PLAY)
    private val selectedInstanceId = MutableStateFlow<String?>(null)
    private val showRamPicker = MutableStateFlow(false)

    private val ramProfiles: List<RamProfile> = RamProfileCalculator.buildProfiles(
        totalDeviceRamMb = engineBridge.capabilities.totalRamMb,
        isTvDevice = engineBridge.capabilities.isAndroidTv,
    )

    val uiState: StateFlow<HomeUiState> = combine(
        isLoading,
        activeTab,
        selectedInstanceId,
        showRamPicker,
        engineBridge.instances,
        engineBridge.activeAccount,
        engineBridge.launchState,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val loading = values[0] as Boolean
        val tab = values[1] as HomeTab
        val selectedId = values[2] as String?
        val ramOpen = values[3] as Boolean
        @Suppress("UNCHECKED_CAST")
        val instances = values[4] as List<dev.kubetv.core.model.GameInstance>
        val account = values[5] as dev.kubetv.core.model.AccountSession?
        val launchState = values[6] as dev.kubetv.core.model.LaunchState

        HomeUiState(
            isLoading = loading,
            isAndroidTv = engineBridge.capabilities.isAndroidTv,
            totalDeviceRamMb = engineBridge.capabilities.totalRamMb,
            nativeSubmodulesEnabled = engineBridge.capabilities.nativeSubmodulesEnabled,
            activeTab = tab,
            account = account,
            instances = instances,
            selectedInstanceId = selectedId ?: instances.firstOrNull()?.id,
            ramProfiles = ramProfiles,
            launchState = launchState,
            showRamPicker = ramOpen,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(
            isAndroidTv = engineBridge.capabilities.isAndroidTv,
            totalDeviceRamMb = engineBridge.capabilities.totalRamMb,
            nativeSubmodulesEnabled = engineBridge.capabilities.nativeSubmodulesEnabled,
            ramProfiles = ramProfiles,
        ),
    )

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            isLoading.value = true
            engineBridge.refreshInstances()
            if (selectedInstanceId.value == null) {
                selectedInstanceId.value = engineBridge.instances.value.firstOrNull()?.id
            }
            isLoading.value = false
        }
    }

    fun selectTab(tab: HomeTab) {
        activeTab.value = tab
    }

    fun selectInstance(instanceId: String) {
        selectedInstanceId.value = instanceId
    }

    fun toggleRamPicker(visible: Boolean) {
        showRamPicker.value = visible
    }

    fun applyRamProfile(profile: RamProfile) {
        if (profile.isUnsafeForDevice) return
        val current = uiState.value.selectedInstance ?: return
        viewModelScope.launch {
            engineBridge.updateInstance(current.copy(allocatedRamMb = profile.heapMb))
            showRamPicker.value = false
        }
    }

    fun launchSelected() {
        val id = uiState.value.selectedInstance?.id ?: return
        viewModelScope.launch {
            engineBridge.launchInstance(id)
        }
    }

    fun signInMicrosoft() {
        viewModelScope.launch {
            engineBridge.signInWithMicrosoft()
        }
    }

    class Factory(
        private val engineBridge: MojoEngineBridge,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(engineBridge) as T
        }
    }
}
