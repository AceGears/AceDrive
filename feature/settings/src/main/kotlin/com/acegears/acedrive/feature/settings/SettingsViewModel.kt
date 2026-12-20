package com.acegears.acedrive.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acegears.acedrive.core.domain.device.DrivingStateSource
import com.acegears.acedrive.core.domain.settings.SettingsRepository
import com.acegears.acedrive.core.domain.settings.SpeedUnit
import com.acegears.acedrive.core.domain.settings.UserSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val settings: UserSettings = UserSettings(),
    val locationPermissionGranted: Boolean = false,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository,
    private val drivingStateSource: DrivingStateSource,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        repository.settings,
        drivingStateSource.status,
    ) { settings, motion -> SettingsUiState(settings, motion.locationPermissionGranted) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun setTheme(id: String) = update { it.copy(themeId = id) }
    fun setAutoDayNight(enabled: Boolean) = update { it.copy(autoDayNight = enabled) }
    fun setSpeedUnit(unit: SpeedUnit) = update { it.copy(speedUnit = unit) }
    fun setReducedMotion(enabled: Boolean) = update { it.copy(reducedMotion = enabled) }
    fun setHighContrast(enabled: Boolean) = update { it.copy(highContrast = enabled) }
    fun setHaptics(enabled: Boolean) = update { it.copy(haptics = enabled) }
    fun setTextScale(scale: Float) = update {
        it.copy(textScale = scale.coerceIn(UserSettings.MIN_TEXT_SCALE, UserSettings.MAX_TEXT_SCALE))
    }

    fun resetAll() {
        viewModelScope.launch { repository.reset() }
    }

    /** Permissions can change in system settings while the app is in the background. */
    fun onResume() = drivingStateSource.onPermissionChanged()

    private fun update(transform: (UserSettings) -> UserSettings) {
        viewModelScope.launch { repository.update(transform) }
    }
}
