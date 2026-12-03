package com.example.shifttracker.domain.repository

import com.example.shifttracker.domain.model.ThemeMode
import com.example.shifttracker.domain.model.TrackingSettings
import com.example.shifttracker.domain.model.WorkEntry
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface WorkEntryRepository {
    fun observeEntries(start: LocalDate, end: LocalDate): Flow<List<WorkEntry>>
    suspend fun save(entry: WorkEntry)   // insert or update
}

interface SettingsRepository {
    val settings: Flow<TrackingSettings>
    suspend fun setTrackingStartDate(date: LocalDate)
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setHasSeenOnboarding(seen: Boolean)
    suspend fun ensureInitialized()
}
