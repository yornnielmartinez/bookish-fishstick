package dev.kubetv.feature.home

import dev.kubetv.core.engine.luanti.LuantiReleaseConfig
import dev.kubetv.core.model.LocalPlayerProfile
import dev.kubetv.core.model.LuantiGamePreset
import dev.kubetv.core.model.LuantiInstallState

enum class HomeTab(val label: String) {
    PLAY("Jugar"),
    PROFILES("Perfiles locales"),
    GAMES("Juegos gratis"),
}

data class HomeUiState(
    val isAndroidTv: Boolean = false,
    val detectedAbi: String = "arm64-v8a",
    val totalDeviceRamMb: Int = 2048,
    val activeTab: HomeTab = HomeTab.PLAY,
    val installState: LuantiInstallState = LuantiInstallState.Checking,
    val profiles: List<LocalPlayerProfile> = emptyList(),
    val activeProfileId: String = "",
    val gamePresets: List<LuantiGamePreset> = LuantiReleaseConfig.freeGamesCatalog,
    val statusMessage: String? = null,
    val showCreateProfileDialog: Boolean = false,
) {
    val activeProfile: LocalPlayerProfile?
        get() = profiles.find { it.id == activeProfileId } ?: profiles.firstOrNull()
}
