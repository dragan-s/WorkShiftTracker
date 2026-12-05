package com.example.shifttracker.domain.model

import com.example.shifttracker.domain.holiday.Holiday
import java.time.LocalDate
import java.time.YearMonth

enum class WorkStatus(val isWorking: Boolean) {
    FIRST_SHIFT(true), SECOND_SHIFT(true), THIRD_SHIFT(true),
    SICK_LEAVE(false), DAY_OFF(false), ANNUAL_LEAVE(false)
}

data class WorkEntry(
    val date: LocalDate,
    val primaryStatus: WorkStatus,
    val primaryHours: Int = 8,
    val secondaryStatus: WorkStatus? = null,
    val secondaryHours: Int = 0
)

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class TrackingSettings(
    val trackingStartDate: LocalDate,
    val themeMode: ThemeMode,
    val hasSeenOnboarding: Boolean = false
)

enum class TrackingState { BEFORE_START, TRACKED, FUTURE }

enum class EditCheck { EDITABLE, FUTURE_DATE, PREVIOUS_MONTH, BEFORE_TRACKING_START }

data class CalendarDay(
    val date: LocalDate,
    val primaryStatus: WorkStatus?,          // null = unrecorded
    val primaryHours: Int = 8,
    val secondaryStatus: WorkStatus? = null,
    val secondaryHours: Int = 0,
    val holiday: Holiday? = null,
    val trackingState: TrackingState,
    val isToday: Boolean,
    val editCheck: EditCheck
)

data class MonthlyStatistics(
    val firstShifts: Int = 0,
    val secondShifts: Int = 0,
    val thirdShifts: Int = 0,
    val sickLeave: Int = 0,
    val daysOff: Int = 0,
    val annualLeave: Int = 0,
    val publicHolidays: Int = 0,
    val unrecordedDays: Int = 0,
    val totalWorkingHours: Int = 0,
    val workingDays: Int = 0
) {
    val nonWorkingDays get() = sickLeave + daysOff + annualLeave
}

data class MonthCalendar(
    val month: YearMonth,
    val days: List<CalendarDay>,
    val statistics: MonthlyStatistics
)
