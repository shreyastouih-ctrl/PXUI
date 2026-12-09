package com.pxui.launcher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pxui.launcher.ui.LauncherViewModel
import com.pxui.launcher.ui.PixelLauncherRoot
import com.pxui.launcher.ui.theme.PXUITheme

class MainActivity : ComponentActivity() {
    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            PXUITheme(
                dynamicColor = true,
                useWarmExpressivePalette = state.layoutState.prefs.useWarmExpressivePalette,
                palettePreset = state.layoutState.prefs.palettePreset,
                cardOpacity = state.layoutState.prefs.cardOpacity,
            ) {
                PixelLauncherRoot(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshDefaultLauncherStatus()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
            viewModel.closeDrawer()
            viewModel.closeFolder()
            viewModel.dismissAppMenu()
            viewModel.dismissWorkspaceMenu()
            viewModel.closeSettings()
        }
    }
}
