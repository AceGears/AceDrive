package com.acegears.acedrive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acegears.acedrive.core.designsystem.theme.AceDriveTheme
import com.acegears.acedrive.core.designsystem.theme.AceThemes
import com.acegears.acedrive.core.domain.safety.SafetyPolicy
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val theme = AceThemes.byId(state.activeThemeId)

            // Keep status and navigation bar icons legible on both light and dark themes.
            DisposableEffect(theme.isDark) {
                val barStyle = if (theme.isDark) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
                onDispose {}
            }

            if (state.ready) {
                AceDriveTheme(
                    spec = theme,
                    highContrast = state.settings.highContrast,
                    reducedMotion = state.settings.reducedMotion,
                    ambientEffects = SafetyPolicy.ambientEffectsAllowed(state.drivingState),
                    haptics = state.settings.haptics,
                    textScale = state.settings.textScale,
                ) {
                    AceDriveApp(drivingState = state.drivingState)
                }
            }
        }
    }
}
