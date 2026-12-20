package com.acegears.acedrive

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.acegears.acedrive.core.designsystem.component.AceBackdrop
import com.acegears.acedrive.core.designsystem.theme.Ace
import com.acegears.acedrive.core.domain.safety.DrivingState
import com.acegears.acedrive.feature.applibrary.AppLibraryScreen
import com.acegears.acedrive.feature.dashboard.DashboardScreen
import com.acegears.acedrive.feature.settings.SettingsScreen

private enum class Destination(val label: String, val icon: ImageVector) {
    DASHBOARD("Dashboard", Icons.Filled.Home),
    APPS("Apps", Icons.AutoMirrored.Filled.List),
    SETTINGS("Settings", Icons.Filled.Settings),
}

/** App shell: themed backdrop, adaptive navigation (rail on wide screens, bar on narrow) and the safety banner. */
@Composable
fun AceDriveApp(drivingState: DrivingState) {
    var current by rememberSaveable { mutableStateOf(Destination.DASHBOARD) }

    AceBackdrop {
        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            val wide = maxWidth >= 720.dp
            val content: @Composable (Modifier) -> Unit = { modifier ->
                Column(modifier) {
                    SafetyBanner(drivingState)
                    Crossfade(
                        targetState = current,
                        animationSpec = Ace.ui.motion(),
                        modifier = Modifier.fillMaxSize(),
                        label = "destination",
                    ) { destination ->
                        when (destination) {
                            Destination.DASHBOARD -> DashboardScreen(onOpenAppLibrary = { current = Destination.APPS })
                            Destination.APPS -> AppLibraryScreen()
                            Destination.SETTINGS -> SettingsScreen()
                        }
                    }
                }
            }

            if (wide) {
                Row(Modifier.fillMaxSize()) {
                    NavigationRail(containerColor = Color.Transparent, windowInsets = WindowInsets(0, 0, 0, 0)) {
                        Destination.entries.forEach { destination ->
                            NavigationRailItem(
                                selected = current == destination,
                                onClick = { current = destination },
                                icon = { Icon(destination.icon, contentDescription = null) },
                                label = { Text(destination.label) },
                            )
                        }
                    }
                    content(Modifier.weight(1f))
                }
            } else {
                Column(Modifier.fillMaxSize()) {
                    content(Modifier.weight(1f))
                    NavigationBar(containerColor = Color.Transparent, windowInsets = WindowInsets(0, 0, 0, 0)) {
                        Destination.entries.forEach { destination ->
                            NavigationBarItem(
                                selected = current == destination,
                                onClick = { current = destination },
                                icon = { Icon(destination.icon, contentDescription = null) },
                                label = { Text(destination.label) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SafetyBanner(drivingState: DrivingState) {
    if (drivingState == DrivingState.PARKED) return
    val p = Ace.ui.palette
    Box(Modifier.fillMaxWidth().background(p.warning.copy(alpha = 0.16f)).padding(horizontal = 16.dp, vertical = 6.dp)) {
        Text(
            text = if (drivingState == DrivingState.DRIVING) {
                "Driving limits are on: video, games, browsers and background effects are off."
            } else {
                "Movement can't be confirmed, so driving limits apply."
            },
            style = MaterialTheme.typography.labelLarge,
            color = p.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
