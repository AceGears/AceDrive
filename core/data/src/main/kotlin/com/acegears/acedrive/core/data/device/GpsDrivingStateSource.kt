package com.acegears.acedrive.core.data.device

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import android.os.SystemClock
import androidx.core.content.ContextCompat
import com.acegears.acedrive.core.domain.device.DrivingStateSource
import com.acegears.acedrive.core.domain.safety.DrivingState
import com.acegears.acedrive.core.domain.safety.DrivingStateEvaluator
import com.acegears.acedrive.core.domain.safety.MotionSample
import com.acegears.acedrive.core.domain.safety.MotionStatus
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

/**
 * Derives the driving state from GPS speed. GPS is only active while something is observing
 * [status] (plus a 5 s grace period), so nothing runs in the background.
 *
 * Without permission, without a GPS receiver, or without a fresh fix the state is UNKNOWN,
 * which the rest of the app treats as restrictively as DRIVING.
 */
@Singleton
class GpsDrivingStateSource @Inject constructor(
    @ApplicationContext private val context: Context,
) : DrivingStateSource {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val permissionEpoch = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    override val status: StateFlow<MotionStatus> = permissionEpoch
        .flatMapLatest { if (hasPermission()) tracked() else flowOf(unknown(permission = false)) }
        .stateIn(scope, SharingStarted.WhileSubscribed(5_000), unknown(hasPermission()))

    override fun onPermissionChanged() {
        permissionEpoch.update { it + 1 }
    }

    private fun unknown(permission: Boolean) = MotionStatus(DrivingState.UNKNOWN, null, permission)

    private fun hasPermission(): Boolean = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED

    private fun tracked(): Flow<MotionStatus> {
        val evaluator = DrivingStateEvaluator()
        var lastFed: MotionSample? = null
        val samples: Flow<MotionSample?> = speedSamples().map<MotionSample, MotionSample?> { it }.onStart { emit(null) }
        val ticks = flow {
            while (true) {
                emit(Unit)
                delay(1_000)
            }
        }
        // The tick re-evaluates once a second so stale data and the parked dwell are noticed
        // even when no new sample arrives.
        return combine(samples, ticks) { sample, _ -> sample }
            .map { sample ->
                if (sample != null && sample !== lastFed) {
                    evaluator.onSample(sample)
                    lastFed = sample
                }
                val now = SystemClock.elapsedRealtime()
                MotionStatus(evaluator.evaluate(now), evaluator.freshSpeed(now), locationPermissionGranted = true)
            }
            .distinctUntilChanged()
            .flowOn(Dispatchers.Default)
    }

    @SuppressLint("MissingPermission") // Checked by hasPermission(); a late revocation is caught below.
    private fun speedSamples(): Flow<MotionSample> = callbackFlow {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        // Explicit object rather than a lambda: before API 30 the other callbacks are abstract.
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                if (location.hasSpeed()) {
                    trySend(MotionSample(location.speed, location.elapsedRealtimeNanos / 1_000_000))
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
            override fun onProviderEnabled(provider: String) = Unit
            override fun onProviderDisabled(provider: String) = Unit
        }
        val registered = manager != null && runCatching {
            if (LocationManager.GPS_PROVIDER !in manager.allProviders) return@runCatching false
            manager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1_000L, 0f, listener, Looper.getMainLooper())
            true
        }.getOrDefault(false)
        awaitClose { if (registered) manager?.removeUpdates(listener) }
    }
}
