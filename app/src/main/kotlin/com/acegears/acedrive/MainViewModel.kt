package com.acegears.acedrive

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acegears.acedrive.core.domain.device.DrivingStateSource
import com.acegears.acedrive.core.domain.safety.DrivingState
import com.acegears.acedrive.core.domain.settings.SettingsRepository
import com.acegears.acedrive.core.domain.settings.UserSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalTime
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

data class MainUiState(
    /** False until saved settings have loaded, so the first frame never flashes the wrong theme. */
    val ready: Boolean = false,
    val settings: UserSettings = UserSettings(),
    val activeThemeId: String = UserSettings.DEFAULT_THEME_ID,
    val drivingState: DrivingState = DrivingState.UNKNOWN,
)

@HiltViewModel
class MainViewModel @Inject constructor(
    settingsRepository: SettingsRepository,
    drivingStateSource: DrivingStateSource,
) : ViewModel() {

    private val isDaytime = flow {
        while (true) {
            emit(LocalTime.now().hour in DAY_START_HOUR until DAY_END_HOUR)
            delay(30_000)
        }
    }.distinctUntilChanged()

    val uiState: StateFlow<MainUiState> = combine(
        settingsRepository.settings,
        drivingStateSource.status,
        isDaytime,
    ) { settings, motion, daytime ->
        MainUiState(
            ready = true,
            settings = settings,
            activeThemeId = if (settings.autoDayNight && daytime) UserSettings.DAY_THEME_ID else settings.themeId,
            drivingState = motion.state,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MainUiState())

    private companion object {
        const val DAY_START_HOUR = 7
        const val DAY_END_HOUR = 19
    }
}
