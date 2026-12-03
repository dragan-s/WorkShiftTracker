package com.example.shifttracker.domain.usecase

import com.example.shifttracker.domain.model.EditCheck
import java.time.LocalDate
import java.time.YearMonth

object EditPolicy {
    fun check(date: LocalDate, today: LocalDate, trackingStart: LocalDate): EditCheck = when {
        date < trackingStart -> EditCheck.BEFORE_TRACKING_START
        YearMonth.from(date) < YearMonth.from(today) -> EditCheck.PREVIOUS_MONTH
        date > today -> EditCheck.FUTURE_DATE
        else -> EditCheck.EDITABLE
    }
}
