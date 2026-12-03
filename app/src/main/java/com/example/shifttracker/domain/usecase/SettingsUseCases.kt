package com.example.shifttracker.domain.usecase

import com.example.shifttracker.domain.model.ThemeMode
import com.example.shifttracker.domain.model.TrackingSettings
import com.example.shifttracker.domain.repository.SettingsRepository
import com.example.shifttracker.domain.time.DateProvider
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class ObserveTrackingSettingsUseCase(private val repository: SettingsRepository) {
    operator fun invoke(): Flow<TrackingSettings> = repository.settings
}

class UpdateThemeModeUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(mode: ThemeMode) = repository.setThemeMode(mode)
}

class MarkOnboardingSeenUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke() = repository.setHasSeenOnboarding(true)
}

/** Only touches DataStore: existing work entries are never modified or deleted. */
class UpdateTrackingStartDateUseCase(
    private val repository: SettingsRepository,
    private val dateProvider: DateProvider
) {
    suspend operator fun invoke(date: LocalDate): Boolean {
        if (date > dateProvider.today()) return false
        repository.setTrackingStartDate(date)
        return true
    }
}
