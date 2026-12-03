package com.example.shifttracker.domain.holiday

import java.time.LocalDate
import java.time.YearMonth

enum class HolidayCategory { STATE, RELIGIOUS, COMMEMORATIVE }

enum class HolidayId {
    NEW_YEAR_1, NEW_YEAR_2, ORTHODOX_CHRISTMAS, STATEHOOD_DAY_1, STATEHOOD_DAY_2,
    GOOD_FRIDAY, EASTER_SUNDAY, EASTER_MONDAY, LABOUR_DAY_1, LABOUR_DAY_2, ARMISTICE_DAY,
    HOLOCAUST_REMEMBRANCE_DAY, VIDOVDAN, WWII_VICTIMS_DAY, SUBSTITUTE
}

data class Holiday(
    val date: LocalDate,
    val id: HolidayId,
    val category: HolidayCategory,
    val isNonWorking: Boolean,
    val isSubstitute: Boolean = false
)

interface HolidayProvider {
    fun holidaysInMonth(month: YearMonth): Map<LocalDate, Holiday>
}
