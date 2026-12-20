package com.acegears.acedrive.core.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.acegears.acedrive.core.domain.settings.SettingsRepository
import com.acegears.acedrive.core.domain.settings.SpeedUnit
import com.acegears.acedrive.core.domain.settings.UserSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

// A corrupted file is replaced with defaults instead of crashing the app.
private val Context.settingsStore: DataStore<Preferences> by preferencesDataStore(
    name = "settings",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

@Singleton
class DataStoreSettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : SettingsRepository {

    override val settings: Flow<UserSettings> = context.settingsStore.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map(::read)

    override suspend fun update(transform: (UserSettings) -> UserSettings) {
        context.settingsStore.edit { prefs -> write(prefs, transform(read(prefs))) }
    }

    override suspend fun reset() {
        context.settingsStore.edit { it.clear() }
    }

    private fun read(prefs: Preferences): UserSettings {
        val defaults = UserSettings()
        return UserSettings(
            themeId = prefs[Keys.theme] ?: defaults.themeId,
            autoDayNight = prefs[Keys.autoDayNight] ?: defaults.autoDayNight,
            speedUnit = prefs[Keys.speedUnit]
                ?.let { name -> SpeedUnit.entries.firstOrNull { it.name == name } }
                ?: defaults.speedUnit,
            reducedMotion = prefs[Keys.reducedMotion] ?: defaults.reducedMotion,
            highContrast = prefs[Keys.highContrast] ?: defaults.highContrast,
            haptics = prefs[Keys.haptics] ?: defaults.haptics,
            textScale = (prefs[Keys.textScale] ?: defaults.textScale)
                .coerceIn(UserSettings.MIN_TEXT_SCALE, UserSettings.MAX_TEXT_SCALE),
            favorites = prefs[Keys.favorites] ?: defaults.favorites,
            hidden = prefs[Keys.hidden] ?: defaults.hidden,
        )
    }

    private fun write(prefs: MutablePreferences, s: UserSettings) {
        prefs[Keys.theme] = s.themeId
        prefs[Keys.autoDayNight] = s.autoDayNight
        prefs[Keys.speedUnit] = s.speedUnit.name
        prefs[Keys.reducedMotion] = s.reducedMotion
        prefs[Keys.highContrast] = s.highContrast
        prefs[Keys.haptics] = s.haptics
        prefs[Keys.textScale] = s.textScale
        prefs[Keys.favorites] = s.favorites
        prefs[Keys.hidden] = s.hidden
    }

    private object Keys {
        val theme = stringPreferencesKey("theme_id")
        val autoDayNight = booleanPreferencesKey("auto_day_night")
        val speedUnit = stringPreferencesKey("speed_unit")
        val reducedMotion = booleanPreferencesKey("reduced_motion")
        val highContrast = booleanPreferencesKey("high_contrast")
        val haptics = booleanPreferencesKey("haptics")
        val textScale = floatPreferencesKey("text_scale")
        val favorites = stringSetPreferencesKey("favorites")
        val hidden = stringSetPreferencesKey("hidden")
    }
}
