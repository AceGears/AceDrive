package com.acegears.acedrive.core.domain.device

import com.acegears.acedrive.core.domain.safety.MotionStatus
import kotlinx.coroutines.flow.Flow

interface DrivingStateSource {
    val status: Flow<MotionStatus>

    /** Call after the user answers a location permission prompt so tracking can (re)start. */
    fun onPermissionChanged()
}

/** Battery of the device running AceDrive (not the vehicle). */
data class BatteryStatus(val percent: Int, val charging: Boolean)

interface DeviceBatterySource {
    /** Emits null until the system reports a level. */
    val status: Flow<BatteryStatus?>
}
