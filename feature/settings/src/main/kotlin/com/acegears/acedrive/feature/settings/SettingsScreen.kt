package com.acegears.acedrive.feature.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acegears.acedrive.core.designsystem.component.AceCard
import com.acegears.acedrive.core.designsystem.component.AceLabel
import com.acegears.acedrive.core.designsystem.theme.Ace
import com.acegears.acedrive.core.designsystem.theme.AceThemeSpec
import com.acegears.acedrive.core.designsystem.theme.AceThemes
import com.acegears.acedrive.core.domain.settings.SpeedUnit
import com.acegears.acedrive.core.domain.settings.UserSettings
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(modifier: Modifier = Modifier, viewModel: SettingsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = state.settings
    val context = LocalContext.current
    val p = Ace.ui.palette
    var confirmReset by remember { mutableStateOf(false) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onResume() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val section = Modifier.widthIn(max = 840.dp).fillMaxWidth()

        AceCard(section) {
            AceLabel("Appearance")
            Spacer(Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(AceThemes.all, key = { it.id }) { theme ->
                    ThemeSwatch(
                        theme = theme,
                        isSelected = theme.id == settings.themeId,
                        onClick = { viewModel.setTheme(theme.id) },
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            SwitchRow(
                title = "Automatic day and night",
                description = "Use Arctic from 07:00 to 19:00 and your chosen theme at night.",
                checked = settings.autoDayNight,
                onCheckedChange = viewModel::setAutoDayNight,
            )
        }

        AceCard(section) {
            AceLabel("Display and accessibility")
            SwitchRow(
                title = "Reduce motion",
                description = "Change values instantly instead of animating them.",
                checked = settings.reducedMotion,
                onCheckedChange = viewModel::setReducedMotion,
            )
            SwitchRow(
                title = "High contrast",
                description = "Pure black or white backgrounds with maximum-contrast text.",
                checked = settings.highContrast,
                onCheckedChange = viewModel::setHighContrast,
            )
            SwitchRow(
                title = "Haptic feedback",
                description = "Vibrate lightly when cards are tapped.",
                checked = settings.haptics,
                onCheckedChange = viewModel::setHaptics,
            )
            Spacer(Modifier.height(8.dp))
            var sliderValue by remember(settings.textScale) { mutableFloatStateOf(settings.textScale) }
            Text(
                "Text size: ${(sliderValue * 100).roundToInt()}%",
                style = MaterialTheme.typography.titleMedium,
                color = p.textPrimary,
            )
            Slider(
                value = sliderValue,
                onValueChange = { sliderValue = it },
                onValueChangeFinished = { viewModel.setTextScale(sliderValue) },
                valueRange = UserSettings.MIN_TEXT_SCALE..UserSettings.MAX_TEXT_SCALE,
            )
        }

        AceCard(section) {
            AceLabel("Units")
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SpeedUnit.entries.forEach { unit ->
                    FilterChip(
                        selected = settings.speedUnit == unit,
                        onClick = { viewModel.setSpeedUnit(unit) },
                        label = { Text(unit.label) },
                    )
                }
            }
        }

        AceCard(section) {
            AceLabel("Privacy")
            Spacer(Modifier.height(8.dp))
            Text(
                if (state.locationPermissionGranted) "Location: allowed" else "Location: not allowed",
                style = MaterialTheme.typography.titleMedium,
                color = p.textPrimary,
            )
            Text(
                "Used only on this device to show speed and detect when you are parked. " +
                    "Nothing is stored or sent anywhere. AceDrive has no account, analytics or ads " +
                    "and does not request internet access.",
                style = MaterialTheme.typography.bodyMedium,
                color = p.textSecondary,
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { context.openOwnAppSettings() }) { Text("Manage permissions") }
                OutlinedButton(onClick = { confirmReset = true }) { Text("Reset all settings") }
            }
        }

        AceCard(section) {
            AceLabel("About")
            Spacer(Modifier.height(8.dp))
            Text(
                "AceDrive ${context.versionName()}",
                style = MaterialTheme.typography.titleMedium,
                color = p.textPrimary,
            )
            Text(
                "An independent in-car companion. It is not Android Auto, does not project to " +
                    "Android Auto head units, and never bypasses vehicle or platform safety restrictions.",
                style = MaterialTheme.typography.bodyMedium,
                color = p.textSecondary,
            )
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset all settings?") },
            text = { Text("Your theme, display options, favourites and hidden apps return to their defaults.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmReset = false
                    viewModel.resetAll()
                }) { Text("Reset") }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun SwitchRow(title: String, description: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val p = Ace.ui.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Switch) { onCheckedChange(!checked) }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = p.textSecondary)
        }
        Spacer(Modifier.width(16.dp))
        // The row is the click target; the switch only displays the state.
        Switch(checked = checked, onCheckedChange = null)
    }
}

/** A miniature of the theme drawn in its own colours and corner shape. */
@Composable
private fun ThemeSwatch(theme: AceThemeSpec, isSelected: Boolean, onClick: () -> Unit) {
    val ui = Ace.ui
    val tp = theme.palette
    val shape = RoundedCornerShape(theme.cornerRadius.coerceAtMost(20.dp))
    Column(
        modifier = Modifier
            .width(156.dp)
            .clip(shape)
            .background(tp.background)
            .border(
                width = if (isSelected) 3.dp else 1.dp,
                color = if (isSelected) ui.palette.accent else ui.palette.outline,
                shape = shape,
            )
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { selected = isSelected }
            .padding(12.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape((theme.cornerRadius * 0.5f).coerceAtMost(12.dp)))
                .background(tp.surface)
                .padding(10.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(18.dp).clip(CircleShape).background(tp.accent))
                Box(Modifier.size(18.dp).clip(CircleShape).background(tp.accentSecondary))
                Box(Modifier.width(40.dp).height(6.dp).clip(CircleShape).background(tp.textSecondary))
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            theme.displayName,
            style = MaterialTheme.typography.titleSmall,
            color = tp.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            theme.tagline,
            style = MaterialTheme.typography.bodySmall,
            color = tp.textSecondary,
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun Context.openOwnAppSettings() {
    runCatching {
        startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}

private fun Context.versionName(): String =
    runCatching { packageManager.getPackageInfo(packageName, 0).versionName }.getOrNull() ?: ""
