package com.example.shifttracker.domain.usecase

import com.example.shifttracker.domain.holiday.HolidayProvider
import com.example.shifttracker.domain.model.CalendarDay
import com.example.shifttracker.domain.model.MonthCalendar
import com.example.shifttracker.domain.model.TrackingState
import com.example.shifttracker.domain.repository.SettingsRepository
import com.example.shifttracker.domain.repository.WorkEntryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate
import java.time.YearMonth

class ObserveMonthCalendarUseCase(
    private val entries: WorkEntryRepository,
    private val settings: SettingsRepository,
    private val holidays: HolidayProvider,
    private val calculate: CalculateMonthlyStatistics
) {
    operator fun invoke(month: YearMonth, today: LocalDate): Flow<MonthCalendar> {
        val holidayMap = holidays.holidaysInMonth(month)
        return combine(
            entries.observeEntries(month.atDay(1), month.atEndOfMonth()),
            settings.settings
        ) { list, s ->
            val byDate = list.associate { it.date to it }
            val start = s.trackingStartDate
            val days = (1..month.lengthOfMonth()).map { n ->
                val date = month.atDay(n)
                val entry = byDate[date]
                CalendarDay(
                    date = date,
                    primaryStatus = entry?.primaryStatus,
                    primaryHours = entry?.primaryHours ?: 8,
                    secondaryStatus = entry?.secondaryStatus,
                    secondaryHours = entry?.secondaryHours ?: 0,
                    holiday = holidayMap[date],
                    trackingState = when {
                        date < start -> TrackingState.BEFORE_START
                        date > today -> TrackingState.FUTURE
                        else -> TrackingState.TRACKED
                    },
                    isToday = date == today,
                    editCheck = EditPolicy.check(date, today, start)
                )
            }
            MonthCalendar(month, days, calculate(days))
        }
    }
}
