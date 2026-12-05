package com.example.shifttracker.presentation.calendar

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shifttracker.domain.model.WorkStatus
import com.example.shifttracker.domain.time.DateProvider
import com.example.shifttracker.domain.usecase.ObserveMonthCalendarUseCase
import com.example.shifttracker.domain.usecase.SaveWorkEntryUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModel(
    private val savedStateHandle: SavedStateHandle,
    observeMonth: ObserveMonthCalendarUseCase,
    private val saveEntry: SaveWorkEntryUseCase,
    private val dateProvider: DateProvider
) : ViewModel() {

    private companion object {
        const val KEY_YEAR = "key_year"
        const val KEY_MONTH = "key_month"
        const val KEY_DIALOG_DATE = "key_dialog_date"
    }

    private val initialMonth = run {
        val y = savedStateHandle.get<Int>(KEY_YEAR)
        val m = savedStateHandle.get<Int>(KEY_MONTH)
        if (y != null && m != null) YearMonth.of(y, m) else YearMonth.from(dateProvider.today())
    }

    private val month = MutableStateFlow(initialMonth)
    private val today = MutableStateFlow(dateProvider.today())

    private val savedDialogEpochDay = savedStateHandle.get<Long>(KEY_DIALOG_DATE)
    private val dialogDate = MutableStateFlow(savedDialogEpochDay?.let { LocalDate.ofEpochDay(it) })
    private val dialogStepState = MutableStateFlow<CalendarDialogStep?>(null)

    val uiState: StateFlow<CalendarUiState> =
        combine(month, today) { m, t -> m to t }
            .flatMapLatest { (m, t) -> observeMonth(m, t) }
            .combine(dialogDate) { calendar, dialog -> calendar to dialog }
            .combine(dialogStepState) { (calendar, dialog), step ->
                calendar.toUiState(dialog, step)
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                CalendarUiState.initial(month.value)
            )

    fun onPreviousMonth() {
        val next = month.value.minusMonths(1)
        month.value = next
        savedStateHandle[KEY_YEAR] = next.year
        savedStateHandle[KEY_MONTH] = next.monthValue
    }

    fun onNextMonth() {
        val next = month.value.plusMonths(1)
        month.value = next
        savedStateHandle[KEY_YEAR] = next.year
        savedStateHandle[KEY_MONTH] = next.monthValue
    }

    /** Refreshes "today" so a midnight rollover is picked up. */
    fun onScreenResumed() { today.value = dateProvider.today() }

    fun onDayClick(date: LocalDate) {
        val editable = uiState.value.days.firstOrNull { it.date == date }?.isEditable == true
        if (editable) {
            dialogDate.value = date
            savedStateHandle[KEY_DIALOG_DATE] = date.toEpochDay()
            dialogStepState.value = null
        }
    }

    fun onStatusSelected(status: WorkStatus) {
        val date = dialogDate.value ?: savedStateHandle.get<Long>(KEY_DIALOG_DATE)?.let { LocalDate.ofEpochDay(it) } ?: return
        if (status == WorkStatus.FIRST_SHIFT || status == WorkStatus.SECOND_SHIFT || status == WorkStatus.THIRD_SHIFT) {
            val currentDay = uiState.value.days.firstOrNull { it.date == date }
            val initialHours = if (currentDay?.status == status) currentDay.hours else 8
            dialogDate.value = null
            savedStateHandle.remove<Long>(KEY_DIALOG_DATE)
            dialogStepState.value = CalendarDialogStep.PrimaryHours(date, status, initialHours)
        } else {
            dialogDate.value = null
            savedStateHandle.remove<Long>(KEY_DIALOG_DATE)
            dialogStepState.value = null
            viewModelScope.launch {
                saveEntry(date, status, 0, null, 0)
            }
        }
    }

    fun onPrimaryHoursConfirmed(hours: Int) {
        val step = dialogStepState.value as? CalendarDialogStep.PrimaryHours ?: return
        dialogStepState.value = CalendarDialogStep.AskSecondary(step.date, step.status, hours)
    }

    fun onAskSecondaryResult(addSecondary: Boolean) {
        val step = dialogStepState.value as? CalendarDialogStep.AskSecondary ?: return
        if (addSecondary) {
            dialogStepState.value = CalendarDialogStep.SecondaryStatus(step.date, step.primaryStatus, step.primaryHours)
        } else {
            dialogDate.value = null
            savedStateHandle.remove<Long>(KEY_DIALOG_DATE)
            dialogStepState.value = null
            viewModelScope.launch {
                saveEntry(step.date, step.primaryStatus, step.primaryHours, null, 0)
            }
        }
    }

    fun onSecondaryStatusSelected(secondaryStatus: WorkStatus) {
        val step = dialogStepState.value as? CalendarDialogStep.SecondaryStatus ?: return
        dialogStepState.value = CalendarDialogStep.SecondaryHours(step.date, step.primaryStatus, step.primaryHours, secondaryStatus, 4)
    }

    fun onSecondaryHoursConfirmed(secondaryHours: Int) {
        val step = dialogStepState.value as? CalendarDialogStep.SecondaryHours ?: return
        dialogDate.value = null
        savedStateHandle.remove<Long>(KEY_DIALOG_DATE)
        dialogStepState.value = null
        viewModelScope.launch {
            saveEntry(step.date, step.primaryStatus, step.primaryHours, step.secondaryStatus, secondaryHours)
        }
    }

    fun onDialogDismiss() {
        dialogDate.value = null
        savedStateHandle.remove<Long>(KEY_DIALOG_DATE)
        dialogStepState.value = null
    }
}
