package com.acegears.acedrive.core.domain.settings

import kotlinx.coroutines.flow.Flow

enum class SpeedUnit(val label: String, val perMps: Float) {
    KMH("km/h", 3.6f),
    MPH("mph", 2.2369363f),
}

data class UserSettings(
    val themeId: String = DEFAULT_THEME_ID,
    /** Use the light day theme between 07:00 and 19:00 and [themeId] otherwise. */
    val autoDayNight: Boolean = false,
    val speedUnit: SpeedUnit = SpeedUnit.KMH,
    val reducedMotion: Boolean = false,
    val highContrast: Boolean = false,
    val haptics: Boolean = true,
    val textScale: Float = 1f,
    val favorites: Set<String> = emptySet(),
    val hidden: Set<String> = emptySet(),
) {
    companion object {
        const val DEFAULT_THEME_ID = "obsidian"
        const val DAY_THEME_ID = "arctic"
        const val MIN_TEXT_SCALE = 0.85f
        const val MAX_TEXT_SCALE = 1.4f
    }
}

interface SettingsRepository {
    val settings: Flow<UserSettings>
    suspend fun update(transform: (UserSettings) -> UserSettings)
    suspend fun reset()
}
