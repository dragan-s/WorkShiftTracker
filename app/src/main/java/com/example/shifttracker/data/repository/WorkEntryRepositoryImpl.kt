package com.example.shifttracker.data.repository

import com.example.shifttracker.data.local.dao.WorkEntryDao
import com.example.shifttracker.data.local.entity.toDomain
import com.example.shifttracker.data.local.entity.toEntity
import com.example.shifttracker.domain.model.WorkEntry
import com.example.shifttracker.domain.repository.WorkEntryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class WorkEntryRepositoryImpl(private val dao: WorkEntryDao) : WorkEntryRepository {
    override fun observeEntries(start: LocalDate, end: LocalDate): Flow<List<WorkEntry>> =
        dao.observeBetween(start, end).map { list -> list.map { it.toDomain() } }

    override suspend fun save(entry: WorkEntry) = dao.upsert(entry.toEntity())
}
