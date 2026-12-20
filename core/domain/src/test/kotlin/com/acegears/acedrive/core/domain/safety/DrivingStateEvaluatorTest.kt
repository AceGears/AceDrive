package com.acegears.acedrive.core.domain.safety

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DrivingStateEvaluatorTest {

    private val evaluator = DrivingStateEvaluator(
        drivingThresholdMps = 2.2f,
        stationaryThresholdMps = 1.0f,
        parkedDwellMs = 20_000,
        staleAfterMs = 10_000,
    )

    @Test
    fun `no samples is unknown`() {
        assertEquals(DrivingState.UNKNOWN, evaluator.evaluate(0))
        assertNull(evaluator.freshSpeed(0))
    }

    @Test
    fun `moving sample is driving immediately`() {
        evaluator.onSample(MotionSample(15f, 1_000))
        assertEquals(DrivingState.DRIVING, evaluator.evaluate(1_000))
    }

    @Test
    fun `short stop stays driving`() {
        evaluator.onSample(MotionSample(15f, 0))
        for (t in 1_000L..15_000L step 1_000) evaluator.onSample(MotionSample(0f, t))
        assertEquals(DrivingState.DRIVING, evaluator.evaluate(15_000))
    }

    @Test
    fun `sustained stop becomes parked`() {
        for (t in 0L..20_000L step 1_000) evaluator.onSample(MotionSample(0.2f, t))
        assertEquals(DrivingState.PARKED, evaluator.evaluate(20_000))
    }

    @Test
    fun `creeping speed between thresholds is driving`() {
        for (t in 0L..30_000L step 1_000) evaluator.onSample(MotionSample(1.5f, t))
        assertEquals(DrivingState.DRIVING, evaluator.evaluate(30_000))
    }

    @Test
    fun `movement cancels parked`() {
        for (t in 0L..25_000L step 1_000) evaluator.onSample(MotionSample(0f, t))
        assertEquals(DrivingState.PARKED, evaluator.evaluate(25_000))
        evaluator.onSample(MotionSample(5f, 26_000))
        assertEquals(DrivingState.DRIVING, evaluator.evaluate(26_000))
    }

    @Test
    fun `stale data is unknown`() {
        for (t in 0L..25_000L step 1_000) evaluator.onSample(MotionSample(0f, t))
        assertEquals(DrivingState.UNKNOWN, evaluator.evaluate(36_000))
        assertNull(evaluator.freshSpeed(36_000))
    }

    @Test
    fun `a gap in data restarts the parked dwell`() {
        for (t in 0L..25_000L step 1_000) evaluator.onSample(MotionSample(0f, t))
        evaluator.onSample(MotionSample(0f, 60_000))
        assertEquals(DrivingState.DRIVING, evaluator.evaluate(60_000))
        for (t in 61_000L..80_000L step 1_000) evaluator.onSample(MotionSample(0f, t))
        assertEquals(DrivingState.PARKED, evaluator.evaluate(80_000))
    }

    @Test
    fun `reset returns to unknown`() {
        evaluator.onSample(MotionSample(10f, 0))
        evaluator.reset()
        assertEquals(DrivingState.UNKNOWN, evaluator.evaluate(0))
    }
}
