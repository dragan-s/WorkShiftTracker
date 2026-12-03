package com.example.shifttracker.presentation.calendar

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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModel(
    observeMonth: ObserveMonthCalendarUseCase,
    private val saveEntry: SaveWorkEntryUseCase,
    private val dateProvider: DateProvider
) : ViewModel() {

    private val month = MutableStateFlow(YearMonth.from(dateProvider.today()))
    private val today = MutableStateFlow(dateProvider.today())
    private val dialogDate = MutableStateFlow<LocalDate?>(null)

    val uiState: StateFlow<CalendarUiState> =
        combine(month, today) { m, t -> m to t }
            .flatMapLatest { (m, t) -> observeMonth(m, t) }
            .combine(dialogDate) { calendar, dialog -> calendar.toUiState(dialog) }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                CalendarUiState.initial(month.value)
            )

    fun onPreviousMonth() = month.update { it.minusMonths(1) }
    fun onNextMonth() = month.update { it.plusMonths(1) }

    /** Refreshes "today" so a midnight rollover is picked up. */
    fun onScreenResumed() { today.value = dateProvider.today() }

    fun onDayClick(date: LocalDate) {
        val editable = uiState.value.days.firstOrNull { it.date == date }?.isEditable == true
        if (editable) dialogDate.value = date
    }

    fun onStatusSelected(status: WorkStatus) {
        val date = dialogDate.value ?: return
        viewModelScope.launch {
            saveEntry(date, status)   // domain re-validates the date
            dialogDate.value = null
        }
    }

    fun onDialogDismiss() { dialogDate.value = null }
}
