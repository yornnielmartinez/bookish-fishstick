package dev.kubetv.launcher

import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.kubetv.core.designsystem.theme.KubeTvTheme
import dev.kubetv.feature.home.HomeScreen
import dev.kubetv.feature.home.HomeViewModel

class MainActivity : ComponentActivity() {

    private lateinit var app: KubeTvApplication

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val uiModeManager = getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
        val isTvMode = uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION

        app = application as KubeTvApplication

        setContent {
            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.Factory(app.luantiManager),
            )
            val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()

            KubeTvTheme(isTvMode = isTvMode || uiState.isAndroidTv) {
                HomeScreen(
                    uiState = uiState,
                    onSelectTab = homeViewModel::selectTab,
                    onPrimaryAction = homeViewModel::onPrimaryAction,
                    onRefreshStatus = homeViewModel::refreshStatus,
                    onSelectProfile = homeViewModel::selectProfile,
                    onCreateProfile = homeViewModel::createProfile,
                    onDeleteProfile = homeViewModel::deleteProfile,
                    onToggleProfilesDialog = homeViewModel::toggleProfilesDialog,
                    onOpenGameUrl = homeViewModel::openGameUrl,
                    onDismissMessage = homeViewModel::dismissMessage,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Automatically detect when Android finishes installing Luanti
        app.luantiManager.refreshInstallStatus()
    }
}
