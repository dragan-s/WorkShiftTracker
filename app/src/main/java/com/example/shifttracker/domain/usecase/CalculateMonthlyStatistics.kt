package com.example.shifttracker.domain.usecase

import com.example.shifttracker.domain.model.CalendarDay
import com.example.shifttracker.domain.model.MonthlyStatistics
import com.example.shifttracker.domain.model.TrackingState
import com.example.shifttracker.domain.model.WorkStatus
import com.example.shifttracker.domain.model.WorkStatus.*

class CalculateMonthlyStatistics {
    operator fun invoke(days: List<CalendarDay>): MonthlyStatistics {
        val tracked = days.filter { it.trackingState == TrackingState.TRACKED }
        val counts = tracked.mapNotNull { it.status }.groupingBy { it }.eachCount()
        fun n(s: WorkStatus) = counts[s] ?: 0
        return MonthlyStatistics(
            firstShifts = n(FIRST_SHIFT),
            secondShifts = n(SECOND_SHIFT),
            thirdShifts = n(THIRD_SHIFT),
            sickLeave = n(SICK_LEAVE),
            daysOff = n(DAY_OFF),
            annualLeave = n(ANNUAL_LEAVE),
            publicHolidays = tracked.count { it.holiday?.isNonWorking == true },
            unrecordedDays = tracked.count { it.status == null }
        )
    }
}
