package com.acegears.acedrive.core.domain.safety

/**
 * Whether the vehicle is moving. [UNKNOWN] means movement could not be determined reliably
 * and must always be treated as restrictively as [DRIVING].
 */
enum class DrivingState { PARKED, DRIVING, UNKNOWN }

/** One speed reading. [timestampMs] must come from a monotonic clock (elapsed realtime). */
data class MotionSample(val speedMps: Float, val timestampMs: Long)

/** What the rest of the app observes about vehicle movement. */
data class MotionStatus(
    val state: DrivingState,
    /** Null when there is no fresh reading. Never substitute a made-up value. */
    val speedMps: Float?,
    val locationPermissionGranted: Boolean,
)
