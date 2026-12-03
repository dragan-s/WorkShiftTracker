package com.example.shifttracker.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.shifttracker.domain.model.ThemeMode
import com.example.shifttracker.domain.model.TrackingSettings
import com.example.shifttracker.domain.repository.SettingsRepository
import com.example.shifttracker.domain.time.DateProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class SettingsRepositoryImpl(
    private val dataStore: DataStore<Preferences>,
    private val dateProvider: DateProvider
) : SettingsRepository {

    private object Keys {
        val START_DATE = longPreferencesKey("tracking_start_date")   // epoch day
        val THEME = stringPreferencesKey("theme_mode")
        val HAS_SEEN_ONBOARDING = booleanPreferencesKey("has_seen_onboarding")
    }

    override val settings: Flow<TrackingSettings> = dataStore.data.map { p ->
        TrackingSettings(
            trackingStartDate = p[Keys.START_DATE]?.let(LocalDate::ofEpochDay) ?: dateProvider.today(),
            themeMode = p[Keys.THEME]
                ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
            hasSeenOnboarding = p[Keys.HAS_SEEN_ONBOARDING] ?: false
        )
    }

    override suspend fun setTrackingStartDate(date: LocalDate) {
        dataStore.edit { it[Keys.START_DATE] = date.toEpochDay() }
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[Keys.THEME] = mode.name }
    }

    override suspend fun setHasSeenOnboarding(seen: Boolean) {
        dataStore.edit { it[Keys.HAS_SEEN_ONBOARDING] = seen }
    }

    override suspend fun ensureInitialized() {
        dataStore.edit { p ->
            if (Keys.START_DATE !in p) p[Keys.START_DATE] = dateProvider.today().toEpochDay()
        }
    }
}
