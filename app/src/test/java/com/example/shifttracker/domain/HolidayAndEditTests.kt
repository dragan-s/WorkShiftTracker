package com.example.shifttracker.domain

import com.example.shifttracker.domain.holiday.HolidayId
import com.example.shifttracker.domain.holiday.OrthodoxEaster
import com.example.shifttracker.domain.holiday.SerbianHolidayProvider
import com.example.shifttracker.domain.model.*
import com.example.shifttracker.domain.usecase.CalculateMonthlyStatistics
import com.example.shifttracker.domain.usecase.EditPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class HolidayAndEditTests {

    @Test fun orthodoxEasterDates() {
        assertEquals(LocalDate.of(2023, 4, 16), OrthodoxEaster.of(2023))
        assertEquals(LocalDate.of(2024, 5, 5), OrthodoxEaster.of(2024))
        assertEquals(LocalDate.of(2025, 4, 20), OrthodoxEaster.of(2025))
        assertEquals(LocalDate.of(2026, 4, 12), OrthodoxEaster.of(2026))
    }

    @Test fun newYearOnSundayMovesToJan3() {   // 1 Jan 2023 was a Sunday
        val jan = SerbianHolidayProvider().holidaysInMonth(YearMonth.of(2023, 1))
        assertEquals(HolidayId.SUBSTITUTE, jan[LocalDate.of(2023, 1, 3)]?.id)
    }

    @Test fun commemorativeDaysAreWorking() {
        val apr = SerbianHolidayProvider().holidaysInMonth(YearMonth.of(2026, 4))
        assertFalse(apr.getValue(LocalDate.of(2026, 4, 22)).isNonWorking)
    }

    @Test fun editPolicy() {
        val today = LocalDate.of(2026, 12, 10)
        val start = LocalDate.of(2026, 11, 15)
        assertEquals(EditCheck.EDITABLE, EditPolicy.check(today, today, start))
        assertEquals(EditCheck.FUTURE_DATE, EditPolicy.check(today.plusDays(1), today, start))
        assertEquals(EditCheck.PREVIOUS_MONTH, EditPolicy.check(LocalDate.of(2026, 11, 20), today, start))
        assertEquals(EditCheck.BEFORE_TRACKING_START, EditPolicy.check(LocalDate.of(2026, 11, 1), today, start))
    }

    @Test fun statisticsExcludeUntrackedAndOverlapHolidays() {
        fun day(d: Int, s: WorkStatus?, state: TrackingState) = CalendarDay(
            LocalDate.of(2026, 12, d), s, null, state, false, EditCheck.EDITABLE
        )
        val stats = CalculateMonthlyStatistics()(
            listOf(
                day(1, WorkStatus.FIRST_SHIFT, TrackingState.TRACKED),
                day(2, WorkStatus.DAY_OFF, TrackingState.TRACKED),
                day(3, null, TrackingState.TRACKED),
                day(4, WorkStatus.SECOND_SHIFT, TrackingState.BEFORE_START),
                day(5, WorkStatus.THIRD_SHIFT, TrackingState.FUTURE)
            )
        )
        assertEquals(1, stats.workingDays)
        assertEquals(1, stats.nonWorkingDays)
        assertEquals(1, stats.unrecordedDays)
        assertTrue(stats.secondShifts == 0 && stats.thirdShifts == 0)
    }
}
