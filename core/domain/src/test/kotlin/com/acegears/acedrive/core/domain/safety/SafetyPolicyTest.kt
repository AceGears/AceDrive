package com.acegears.acedrive.core.domain.safety

import com.acegears.acedrive.core.domain.apps.AppCategory
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SafetyPolicyTest {

    @Test
    fun `video games and browsers are blocked unless parked`() {
        for (category in listOf(AppCategory.VIDEO, AppCategory.GAME, AppCategory.BROWSER)) {
            assertFalse(SafetyPolicy.canLaunch(category, DrivingState.DRIVING))
            assertFalse(SafetyPolicy.canLaunch(category, DrivingState.UNKNOWN))
            assertTrue(SafetyPolicy.canLaunch(category, DrivingState.PARKED))
        }
    }

    @Test
    fun `driving categories are always launchable`() {
        for (state in DrivingState.entries) {
            assertTrue(SafetyPolicy.canLaunch(AppCategory.NAVIGATION, state))
            assertTrue(SafetyPolicy.canLaunch(AppCategory.AUDIO, state))
        }
    }

    @Test
    fun `ambient effects only when parked`() {
        assertTrue(SafetyPolicy.ambientEffectsAllowed(DrivingState.PARKED))
        assertFalse(SafetyPolicy.ambientEffectsAllowed(DrivingState.DRIVING))
        assertFalse(SafetyPolicy.ambientEffectsAllowed(DrivingState.UNKNOWN))
    }
}
