package com.acegears.acedrive.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acegears.acedrive.core.domain.apps.AppCatalog
import com.acegears.acedrive.core.domain.apps.AppEntry
import com.acegears.acedrive.core.domain.device.BatteryStatus
import com.acegears.acedrive.core.domain.device.DeviceBatterySource
import com.acegears.acedrive.core.domain.device.DrivingStateSource
import com.acegears.acedrive.core.domain.safety.DrivingState
import com.acegears.acedrive.core.domain.settings.SettingsRepository
import com.acegears.acedrive.core.domain.settings.SpeedUnit
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardUiState(
    val now: LocalDateTime = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES),
    /** Speed in [speedUnit], or null when there is no reliable reading. */
    val speed: Float? = null,
    val speedUnit: SpeedUnit = SpeedUnit.KMH,
    val drivingState: DrivingState = DrivingState.UNKNOWN,
    val locationPermissionGranted: Boolean = false,
    val battery: BatteryStatus? = null,
    val favorites: List<AppEntry> = emptyList(),
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    settingsRepository: SettingsRepository,
    private val drivingStateSource: DrivingStateSource,
    batterySource: DeviceBatterySource,
    private val appCatalog: AppCatalog,
) : ViewModel() {

    private val installedApps = MutableStateFlow<List<AppEntry>>(emptyList())

    // Emits once a minute; the clock shows no seconds, so nothing redraws more often than that.
    private val clock = flow {
        while (true) {
            emit(LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES))
            delay(1_000)
        }
    }.distinctUntilChanged()

    val uiState: StateFlow<DashboardUiState> = combine(
        settingsRepository.settings,
        drivingStateSource.status,
        batterySource.status,
        clock,
        installedApps,
    ) { settings, motion, battery, now, apps ->
        DashboardUiState(
            now = now,
            speed = motion.speedMps?.let { it * settings.speedUnit.perMps },
            speedUnit = settings.speedUnit,
            drivingState = motion.state,
            locationPermissionGranted = motion.locationPermissionGranted,
            battery = battery,
            favorites = apps.filter { it.packageName in settings.favorites },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    /** Reloads installed apps so favourites reflect installs and removals. */
    fun refreshApps() {
        viewModelScope.launch {
            installedApps.value = runCatching { appCatalog.installedApps() }.getOrDefault(emptyList())
        }
    }

    fun onLocationPermissionResult() = drivingStateSource.onPermissionChanged()
}
