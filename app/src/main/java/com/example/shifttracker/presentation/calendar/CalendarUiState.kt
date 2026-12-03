package com.example.shifttracker.presentation.calendar

import androidx.compose.runtime.Immutable
import com.example.shifttracker.domain.holiday.Holiday
import com.example.shifttracker.domain.model.EditCheck
import com.example.shifttracker.domain.model.MonthCalendar
import com.example.shifttracker.domain.model.MonthlyStatistics
import com.example.shifttracker.domain.model.TrackingState
import com.example.shifttracker.domain.model.WorkStatus
import java.time.LocalDate
import java.time.YearMonth

@Immutable
data class CalendarDayUi(
    val date: LocalDate,
    val status: WorkStatus?,
    val holiday: Holiday?,
    val isToday: Boolean,
    val isEditable: Boolean,
    val isInTrackingPeriod: Boolean
)

@Immutable
data class DayDialogState(val date: LocalDate, val currentStatus: WorkStatus?, val holiday: Holiday?)

@Immutable
data class CalendarUiState(
    val month: YearMonth,
    val leadingBlanks: Int = 0,          // Monday-first grid offset
    val days: List<CalendarDayUi> = emptyList(),
    val statistics: MonthlyStatistics? = null,
    val isLoading: Boolean = true,
    val dialog: DayDialogState? = null
) {
    companion object { fun initial(month: YearMonth) = CalendarUiState(month) }
}

fun MonthCalendar.toUiState(dialogDate: LocalDate?): CalendarUiState {
    val dayUis = days.map {
        CalendarDayUi(
            date = it.date,
            status = it.status,
            holiday = it.holiday,
            isToday = it.isToday,
            isEditable = it.editCheck == EditCheck.EDITABLE,
            isInTrackingPeriod = it.trackingState != TrackingState.BEFORE_START
        )
    }
    val dialog = dialogDate
        ?.let { d -> dayUis.firstOrNull { it.date == d && it.isEditable } }
        ?.let { DayDialogState(it.date, it.status, it.holiday) }
    return CalendarUiState(
        month = month,
        leadingBlanks = month.atDay(1).dayOfWeek.value - 1,
        days = dayUis,
        statistics = statistics,
        isLoading = false,
        dialog = dialog
    )
}
