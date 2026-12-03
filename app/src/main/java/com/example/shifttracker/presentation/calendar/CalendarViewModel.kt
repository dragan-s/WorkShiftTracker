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

    val uiState: StateFlow<CalendarUiState> =
        combine(month, today) { m, t -> m to t }
            .flatMapLatest { (m, t) -> observeMonth(m, t) }
            .combine(dialogDate) { calendar, dialog -> calendar.toUiState(dialog) }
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
        }
    }

    fun onStatusSelected(status: WorkStatus) {
        val date = dialogDate.value ?: return
        viewModelScope.launch {
            saveEntry(date, status)   // domain re-validates the date
            dialogDate.value = null
            savedStateHandle.remove<Long>(KEY_DIALOG_DATE)
        }
    }

    fun onDialogDismiss() {
        dialogDate.value = null
        savedStateHandle.remove<Long>(KEY_DIALOG_DATE)
    }
}
