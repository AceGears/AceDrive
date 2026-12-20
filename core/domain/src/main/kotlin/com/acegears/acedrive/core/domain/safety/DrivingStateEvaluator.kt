package com.acegears.acedrive.core.domain.safety

/**
 * Turns a stream of speed samples into a [DrivingState], erring on the side of restriction:
 *
 * - any fresh sample at or above [drivingThresholdMps] means DRIVING immediately;
 * - PARKED is reported only after speed has stayed below [stationaryThresholdMps] for
 *   [parkedDwellMs] without a gap in the data (so a stop at traffic lights stays DRIVING);
 * - no sample, or a sample older than [staleAfterMs], means UNKNOWN.
 *
 * Not thread-safe: confine an instance to one coroutine.
 */
class DrivingStateEvaluator(
    private val drivingThresholdMps: Float = 2.2f,
    private val stationaryThresholdMps: Float = 1.0f,
    private val parkedDwellMs: Long = 20_000,
    private val staleAfterMs: Long = 10_000,
) {
    private var lastSample: MotionSample? = null
    private var stationarySinceMs: Long? = null

    fun onSample(sample: MotionSample) {
        val previous = lastSample
        val gap = previous != null && sample.timestampMs - previous.timestampMs > staleAfterMs
        if (sample.speedMps < stationaryThresholdMps) {
            // A gap in the data could hide movement, so the dwell timer restarts after one.
            if (stationarySinceMs == null || gap) stationarySinceMs = sample.timestampMs
        } else {
            stationarySinceMs = null
        }
        lastSample = sample
    }

    fun reset() {
        lastSample = null
        stationarySinceMs = null
    }

    fun evaluate(nowMs: Long): DrivingState {
        val sample = lastSample ?: return DrivingState.UNKNOWN
        if (nowMs - sample.timestampMs > staleAfterMs) return DrivingState.UNKNOWN
        if (sample.speedMps >= drivingThresholdMps) return DrivingState.DRIVING
        val since = stationarySinceMs ?: return DrivingState.DRIVING
        return if (nowMs - since >= parkedDwellMs) DrivingState.PARKED else DrivingState.DRIVING
    }

    /** The latest speed if it is still fresh at [nowMs], otherwise null. */
    fun freshSpeed(nowMs: Long): Float? {
        val sample = lastSample ?: return null
        return if (nowMs - sample.timestampMs > staleAfterMs) null else sample.speedMps
    }
}
