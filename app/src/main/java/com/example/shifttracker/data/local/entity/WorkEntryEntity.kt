package com.example.shifttracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.shifttracker.domain.model.WorkEntry
import com.example.shifttracker.domain.model.WorkStatus
import java.time.LocalDate

@Entity(tableName = "work_entries")
data class WorkEntryEntity(
    @PrimaryKey val date: LocalDate,
    val primaryStatus: WorkStatus,
    val primaryHours: Int = 8,
    val secondaryStatus: WorkStatus? = null,
    val secondaryHours: Int = 0
)

fun WorkEntryEntity.toDomain() = WorkEntry(date, primaryStatus, primaryHours, secondaryStatus, secondaryHours)
fun WorkEntry.toEntity() = WorkEntryEntity(date, primaryStatus, primaryHours, secondaryStatus, secondaryHours)
