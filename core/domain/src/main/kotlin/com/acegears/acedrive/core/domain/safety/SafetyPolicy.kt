package com.acegears.acedrive.core.domain.safety

import com.acegears.acedrive.core.domain.apps.AppCategory

/**
 * The single place that decides what is allowed in each [DrivingState].
 * Everything visually distracting is allowed only when PARKED; UNKNOWN is as strict as DRIVING.
 */
object SafetyPolicy {

    private val parkedOnlyCategories = setOf(AppCategory.VIDEO, AppCategory.GAME, AppCategory.BROWSER)

    fun isParkedOnly(category: AppCategory): Boolean = category in parkedOnlyCategories

    fun canLaunch(category: AppCategory, state: DrivingState): Boolean =
        state == DrivingState.PARKED || !isParkedOnly(category)

    /** Decorative backdrops, glows and other non-essential effects. */
    fun ambientEffectsAllowed(state: DrivingState): Boolean = state == DrivingState.PARKED
}
