package com.example.shifttracker.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.shifttracker.data.local.entity.WorkEntryEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface WorkEntryDao {
    @Query("SELECT * FROM work_entries WHERE date BETWEEN :start AND :end ORDER BY date")
    fun observeBetween(start: LocalDate, end: LocalDate): Flow<List<WorkEntryEntity>>

    @Upsert
    suspend fun upsert(entity: WorkEntryEntity)
}
