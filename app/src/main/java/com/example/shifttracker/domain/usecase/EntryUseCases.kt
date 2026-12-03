package com.example.shifttracker.domain.usecase

import com.example.shifttracker.domain.model.EditCheck
import com.example.shifttracker.domain.model.WorkEntry
import com.example.shifttracker.domain.model.WorkStatus
import com.example.shifttracker.domain.repository.SettingsRepository
import com.example.shifttracker.domain.repository.WorkEntryRepository
import com.example.shifttracker.domain.time.DateProvider
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class ValidateDateEditableUseCase(
    private val settings: SettingsRepository,
    private val dateProvider: DateProvider
) {
    suspend operator fun invoke(date: LocalDate): EditCheck =
        EditPolicy.check(date, dateProvider.today(), settings.settings.first().trackingStartDate)
}

sealed interface SaveResult {
    data object Saved : SaveResult
    data class Rejected(val reason: EditCheck) : SaveResult
}

/** Covers both creating and updating an entry (upsert by date). */
class SaveWorkEntryUseCase(
    private val repository: WorkEntryRepository,
    private val validate: ValidateDateEditableUseCase
) {
    suspend operator fun invoke(date: LocalDate, status: WorkStatus): SaveResult {
        val check = validate(date)
        if (check != EditCheck.EDITABLE) return SaveResult.Rejected(check)
        repository.save(WorkEntry(date, status))
        return SaveResult.Saved
    }
}
