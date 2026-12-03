package com.example.shifttracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.shifttracker.domain.model.WorkEntry
import com.example.shifttracker.domain.model.WorkStatus
import java.time.LocalDate

@Entity(tableName = "work_entries")
data class WorkEntryEntity(
    @PrimaryKey val date: LocalDate,   // stored as ISO text, e.g. "2026-12-02"
    val status: WorkStatus             // stored as enum name
)

fun WorkEntryEntity.toDomain() = WorkEntry(date, status)
fun WorkEntry.toEntity() = WorkEntryEntity(date, status)
