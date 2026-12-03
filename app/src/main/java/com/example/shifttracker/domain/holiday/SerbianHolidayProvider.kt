package com.example.shifttracker.domain.holiday

import com.example.shifttracker.domain.holiday.HolidayCategory.*
import com.example.shifttracker.domain.holiday.HolidayId.*
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.util.concurrent.ConcurrentHashMap

/**
 * Pure, offline computation of Serbian holidays.
 * Verify against the Law on State and Other Holidays; ad hoc government decisions
 * can be added to [exceptions].
 */
class SerbianHolidayProvider : HolidayProvider {

    private val cache = ConcurrentHashMap<Int, Map<LocalDate, Holiday>>()

    /** year -> extra holidays (rare ad hoc decisions). */
    private val exceptions: Map<Int, List<Holiday>> = emptyMap()

    override fun holidaysInMonth(month: YearMonth): Map<LocalDate, Holiday> =
        yearHolidays(month.year).filterKeys { YearMonth.from(it) == month }

    private fun yearHolidays(year: Int): Map<LocalDate, Holiday> =
        cache.getOrPut(year) { compute(year) }

    private fun compute(year: Int): Map<LocalDate, Holiday> {
        fun d(m: Int, day: Int) = LocalDate.of(year, m, day)
        fun h(date: LocalDate, id: HolidayId, cat: HolidayCategory, nonWorking: Boolean = true) =
            Holiday(date, id, cat, nonWorking)

        val easter = OrthodoxEaster.of(year)
        val base = listOf(
            h(d(1, 1), NEW_YEAR_1, STATE),
            h(d(1, 2), NEW_YEAR_2, STATE),
            h(d(1, 7), ORTHODOX_CHRISTMAS, RELIGIOUS),
            h(d(2, 15), STATEHOOD_DAY_1, STATE),
            h(d(2, 16), STATEHOOD_DAY_2, STATE),
            h(easter.minusDays(2), GOOD_FRIDAY, RELIGIOUS),
            h(easter, EASTER_SUNDAY, RELIGIOUS),
            h(easter.plusDays(1), EASTER_MONDAY, RELIGIOUS),
            h(d(5, 1), LABOUR_DAY_1, STATE),
            h(d(5, 2), LABOUR_DAY_2, STATE),
            h(d(11, 11), ARMISTICE_DAY, STATE),
            // Commemorative days: observed as working days
            h(d(4, 22), HOLOCAUST_REMEMBRANCE_DAY, COMMEMORATIVE, nonWorking = false),
            h(d(6, 28), VIDOVDAN, COMMEMORATIVE, nonWorking = false),
            h(d(10, 21), WWII_VICTIMS_DAY, COMMEMORATIVE, nonWorking = false)
        ) + exceptions[year].orEmpty()

        // Transfer rule: a state holiday on Sunday moves to the next free day.
        val occupied = base.filter { it.isNonWorking }.map { it.date }.toMutableSet()
        val substitutes = base
            .filter { it.category == STATE && it.isNonWorking && it.date.dayOfWeek == DayOfWeek.SUNDAY }
            .sortedBy { it.date }
            .map {
                var candidate = it.date.plusDays(1)
                while (candidate in occupied) candidate = candidate.plusDays(1)
                occupied += candidate
                Holiday(candidate, SUBSTITUTE, STATE, isNonWorking = true, isSubstitute = true)
            }
        return (base + substitutes).associateBy { it.date }
    }
}
