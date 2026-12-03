package com.example.shifttracker.domain.holiday

import java.time.LocalDate

/** Julian computus shifted to the Gregorian calendar (+13 days). Valid for 1900..2099. */
object OrthodoxEaster {
    fun of(year: Int): LocalDate {
        val a = year % 4
        val b = year % 7
        val c = year % 19
        val d = (19 * c + 15) % 30
        val e = (2 * a + 4 * b - d + 34) % 7
        val month = (d + e + 114) / 31
        val day = (d + e + 114) % 31 + 1
        return LocalDate.of(year, month, day).plusDays(13)
    }
}
