package com.example.shifttracker.data.local

import androidx.room.TypeConverter
import com.example.shifttracker.domain.model.WorkStatus
import java.time.LocalDate

class Converters {
    @TypeConverter fun fromDate(d: LocalDate?): String? = d?.toString()
    @TypeConverter fun toDate(s: String?): LocalDate? = s?.let(LocalDate::parse)
    @TypeConverter fun fromStatus(s: WorkStatus?): String? = s?.name
    @TypeConverter fun toStatus(s: String?): WorkStatus? = s?.let(WorkStatus::valueOf)
}
