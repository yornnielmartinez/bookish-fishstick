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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val uiModeManager = getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
        val isTvMode = uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION

        val app = application as KubeTvApplication

        setContent {
            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.Factory(app.engineBridge),
            )
            val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()

            KubeTvTheme(isTvMode = isTvMode || uiState.isAndroidTv) {
                HomeScreen(
                    uiState = uiState,
                    onSelectTab = homeViewModel::selectTab,
                    onSelectInstance = homeViewModel::selectInstance,
                    onLaunchClick = homeViewModel::launchSelected,
                    onToggleRamPicker = homeViewModel::toggleRamPicker,
                    onApplyRamProfile = homeViewModel::applyRamProfile,
                    onSignInClick = homeViewModel::signInMicrosoft,
                )
            }
        }
    }
}
