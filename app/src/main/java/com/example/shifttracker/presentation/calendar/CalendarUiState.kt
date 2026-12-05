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
    val hours: Int,
    val secondaryStatus: WorkStatus?,
    val secondaryHours: Int,
    val holiday: Holiday?,
    val isToday: Boolean,
    val isEditable: Boolean,
    val isInTrackingPeriod: Boolean
)

@Immutable
data class DayDialogState(
    val date: LocalDate,
    val currentStatus: WorkStatus?,
    val currentHours: Int,
    val secondaryStatus: WorkStatus?,
    val secondaryHours: Int,
    val holiday: Holiday?
)

sealed interface CalendarDialogStep {
    data class PrimaryHours(val date: LocalDate, val status: WorkStatus, val initialHours: Int) : CalendarDialogStep
    data class AskSecondary(val date: LocalDate, val primaryStatus: WorkStatus, val primaryHours: Int) : CalendarDialogStep
    data class SecondaryStatus(val date: LocalDate, val primaryStatus: WorkStatus, val primaryHours: Int) : CalendarDialogStep
    data class SecondaryHours(val date: LocalDate, val primaryStatus: WorkStatus, val primaryHours: Int, val secondaryStatus: WorkStatus, val initialHours: Int) : CalendarDialogStep
}

@Immutable
data class CalendarUiState(
    val month: YearMonth,
    val leadingBlanks: Int = 0,          // Monday-first grid offset
    val days: List<CalendarDayUi> = emptyList(),
    val statistics: MonthlyStatistics? = null,
    val isLoading: Boolean = true,
    val dialog: DayDialogState? = null,
    val dialogStep: CalendarDialogStep? = null
) {
    companion object { fun initial(month: YearMonth) = CalendarUiState(month) }
}

fun MonthCalendar.toUiState(dialogDate: LocalDate?, step: CalendarDialogStep?): CalendarUiState {
    val dayUis = days.map {
        CalendarDayUi(
            date = it.date,
            status = it.primaryStatus,
            hours = it.primaryHours,
            secondaryStatus = it.secondaryStatus,
            secondaryHours = it.secondaryHours,
            holiday = it.holiday,
            isToday = it.isToday,
            isEditable = it.editCheck == EditCheck.EDITABLE,
            isInTrackingPeriod = it.trackingState != TrackingState.BEFORE_START
        )
    }
    val dialog = dialogDate
        ?.let { d -> dayUis.firstOrNull { it.date == d && it.isEditable } }
        ?.let { DayDialogState(it.date, it.status, it.hours, it.secondaryStatus, it.secondaryHours, it.holiday) }
    return CalendarUiState(
        month = month,
        leadingBlanks = month.atDay(1).dayOfWeek.value - 1,
        days = dayUis,
        statistics = statistics,
        isLoading = false,
        dialog = if (step == null) dialog else null,
        dialogStep = step
    )
}
