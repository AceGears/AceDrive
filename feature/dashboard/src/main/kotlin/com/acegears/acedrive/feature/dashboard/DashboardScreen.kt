package com.acegears.acedrive.feature.dashboard

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acegears.acedrive.core.designsystem.component.AceCard
import com.acegears.acedrive.core.designsystem.component.AceLabel
import com.acegears.acedrive.core.designsystem.component.AppIcon
import com.acegears.acedrive.core.designsystem.component.SpeedGauge
import com.acegears.acedrive.core.designsystem.component.launchPackage
import com.acegears.acedrive.core.designsystem.theme.Ace
import com.acegears.acedrive.core.domain.apps.AppEntry
import com.acegears.acedrive.core.domain.safety.DrivingState
import com.acegears.acedrive.core.domain.safety.SafetyPolicy
import com.acegears.acedrive.core.domain.settings.SpeedUnit
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun DashboardScreen(
    onOpenAppLibrary: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refreshApps() }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { viewModel.onLocationPermissionResult() }
    val requestLocation = { permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) }

    BoxWithConstraints(modifier.fillMaxSize()) {
        // Sized from the available height so the gauge never pushes its caption off screen.
        val gaugeSize = (maxHeight - 250.dp).coerceIn(140.dp, 420.dp)
        if (maxWidth >= 720.dp) {
            Row(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SpeedCard(state, requestLocation, gaugeSize, Modifier.weight(1.1f).fillMaxHeight())
                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    ClockCard(state, Modifier.fillMaxWidth())
                    StatusCard(state, Modifier.fillMaxWidth())
                    FavoritesCard(state, onOpenAppLibrary, Modifier.fillMaxWidth())
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ClockCard(state, Modifier.fillMaxWidth())
                SpeedCard(state, requestLocation, 300.dp, Modifier.fillMaxWidth())
                StatusCard(state, Modifier.fillMaxWidth())
                FavoritesCard(state, onOpenAppLibrary, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun SpeedCard(
    state: DashboardUiState,
    onRequestLocation: () -> Unit,
    gaugeMaxSize: Dp,
    modifier: Modifier,
) {
    val p = Ace.ui.palette
    AceCard(modifier) {
        AceLabel("Speed")
        Spacer(Modifier.height(8.dp))
        SpeedGauge(
            value = state.speed,
            maxValue = if (state.speedUnit == SpeedUnit.KMH) 240f else 150f,
            unitLabel = state.speedUnit.label,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .widthIn(max = gaugeMaxSize)
                .fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        when {
            !state.locationPermissionGranted -> Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    "Location access is needed to measure speed and detect when you are parked.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.textSecondary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Button(onClick = onRequestLocation) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Allow location")
                }
            }

            state.speed == null -> Text(
                "Waiting for a GPS fix",
                style = MaterialTheme.typography.bodyMedium,
                color = p.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            else -> Text(
                "GPS speed",
                style = MaterialTheme.typography.bodyMedium,
                color = p.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private val timeFormat = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
private val dateFormat = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)

@Composable
private fun ClockCard(state: DashboardUiState, modifier: Modifier) {
    val p = Ace.ui.palette
    AceCard(modifier) {
        Text(
            state.now.format(timeFormat),
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.SemiBold,
            color = p.textPrimary,
        )
        Text(state.now.format(dateFormat), style = MaterialTheme.typography.titleMedium, color = p.textSecondary)
    }
}

@Composable
private fun StatusCard(state: DashboardUiState, modifier: Modifier) {
    val p = Ace.ui.palette
    AceCard(modifier) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Column(Modifier.weight(1f)) {
                AceLabel("Mode")
                // Standing still but not yet long enough to count as parked.
                val stopped = state.drivingState == DrivingState.DRIVING && (state.speed ?: 99f) < 3f
                val (title, color) = when {
                    state.drivingState == DrivingState.PARKED -> "Parked" to p.positive
                    stopped -> "Stopped" to p.warning
                    state.drivingState == DrivingState.DRIVING -> "Driving" to p.warning
                    else -> "Unknown" to p.warning
                }
                Text(title, style = MaterialTheme.typography.headlineSmall, color = color)
                Text(
                    when {
                        state.drivingState == DrivingState.PARKED -> "All features available"
                        stopped -> "Parked features unlock after 20 seconds at a standstill"
                        state.drivingState == DrivingState.DRIVING -> "Video, games and browsers are locked"
                        else -> "Movement can't be confirmed, so driving limits apply"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary,
                )
            }
            Column(Modifier.weight(1f)) {
                AceLabel("Device battery")
                val battery = state.battery
                Text(
                    if (battery == null) "—" else "${battery.percent}%",
                    style = MaterialTheme.typography.headlineSmall,
                    color = if (battery != null && battery.percent <= 15 && !battery.charging) p.critical else p.textPrimary,
                )
                Text(
                    when {
                        battery == null -> "Not reported"
                        battery.charging -> "Charging"
                        else -> "On battery"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary,
                )
            }
        }
    }
}

@Composable
private fun FavoritesCard(state: DashboardUiState, onOpenAppLibrary: () -> Unit, modifier: Modifier) {
    val p = Ace.ui.palette
    val context = LocalContext.current
    var notice by remember { mutableStateOf<String?>(null) }

    AceCard(modifier) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            AceLabel("Favourites", Modifier.weight(1f))
            TextButton(onClick = onOpenAppLibrary) { Text("All apps") }
        }
        if (state.favorites.isEmpty()) {
            Text(
                "Long-press an app in the library to add it here.",
                style = MaterialTheme.typography.bodyMedium,
                color = p.textSecondary,
            )
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(state.favorites, key = { it.packageName }) { app ->
                    FavoriteItem(
                        app = app,
                        locked = !SafetyPolicy.canLaunch(app.category, state.drivingState),
                        onClick = {
                            notice = when {
                                !SafetyPolicy.canLaunch(app.category, state.drivingState) ->
                                    "${app.label} is available when parked."
                                !context.launchPackage(app.packageName) -> "${app.label} could not be opened."
                                else -> null
                            }
                        },
                    )
                }
            }
        }
        notice?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, style = MaterialTheme.typography.bodySmall, color = p.warning)
        }
    }
}

@Composable
private fun FavoriteItem(app: AppEntry, locked: Boolean, onClick: () -> Unit) {
    val p = Ace.ui.palette
    Column(
        modifier = Modifier.width(88.dp).clickable(onClick = onClick).padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (locked) {
            Icon(
                Icons.Filled.Lock,
                contentDescription = "Locked while driving",
                tint = p.textSecondary,
                modifier = Modifier.size(56.dp).padding(12.dp),
            )
        } else {
            AppIcon(app.packageName, contentDescription = null, modifier = Modifier.size(56.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(
            app.label,
            style = MaterialTheme.typography.labelMedium,
            color = if (locked) p.textSecondary else p.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
