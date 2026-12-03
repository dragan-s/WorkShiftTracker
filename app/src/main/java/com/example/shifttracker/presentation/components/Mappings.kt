package com.example.shifttracker.presentation.components

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.example.shifttracker.R
import com.example.shifttracker.domain.holiday.HolidayId
import com.example.shifttracker.domain.holiday.HolidayId.*
import com.example.shifttracker.domain.model.WorkStatus
import com.example.shifttracker.domain.model.WorkStatus.*

@StringRes
fun WorkStatus.labelRes(): Int = when (this) {
    FIRST_SHIFT -> R.string.status_first_shift
    SECOND_SHIFT -> R.string.status_second_shift
    THIRD_SHIFT -> R.string.status_third_shift
    SICK_LEAVE -> R.string.status_sick_leave
    DAY_OFF -> R.string.status_day_off
    ANNUAL_LEAVE -> R.string.status_annual_leave
}

fun WorkStatus.shortCode(): String = when (this) {
    FIRST_SHIFT -> "I"
    SECOND_SHIFT -> "II"
    THIRD_SHIFT -> "III"
    SICK_LEAVE -> "S"
    DAY_OFF -> "O"
    ANNUAL_LEAVE -> "A"
}

fun WorkStatus.color(): Color = when (this) {
    FIRST_SHIFT -> Color(0xFFFFE082)
    SECOND_SHIFT -> Color(0xFFFFAB91)
    THIRD_SHIFT -> Color(0xFFB39DDB)
    SICK_LEAVE -> Color(0xFFEF9A9A)
    DAY_OFF -> Color(0xFFA5D6A7)
    ANNUAL_LEAVE -> Color(0xFF81D4FA)
}

@StringRes
fun HolidayId.nameRes(): Int = when (this) {
    NEW_YEAR_1 -> R.string.holiday_new_year_1
    NEW_YEAR_2 -> R.string.holiday_new_year_2
    ORTHODOX_CHRISTMAS -> R.string.holiday_orthodox_christmas
    STATEHOOD_DAY_1 -> R.string.holiday_statehood_1
    STATEHOOD_DAY_2 -> R.string.holiday_statehood_2
    GOOD_FRIDAY -> R.string.holiday_good_friday
    EASTER_SUNDAY -> R.string.holiday_easter_sunday
    EASTER_MONDAY -> R.string.holiday_easter_monday
    LABOUR_DAY_1 -> R.string.holiday_labour_1
    LABOUR_DAY_2 -> R.string.holiday_labour_2
    ARMISTICE_DAY -> R.string.holiday_armistice
    HOLOCAUST_REMEMBRANCE_DAY -> R.string.holiday_holocaust
    VIDOVDAN -> R.string.holiday_vidovdan
    WWII_VICTIMS_DAY -> R.string.holiday_wwii_victims
    SUBSTITUTE -> R.string.holiday_substitute
}
