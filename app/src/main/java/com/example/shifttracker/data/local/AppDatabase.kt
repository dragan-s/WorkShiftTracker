package com.example.shifttracker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.shifttracker.data.local.dao.WorkEntryDao
import com.example.shifttracker.data.local.entity.WorkEntryEntity

// Never use fallbackToDestructiveMigration(): history is kept indefinitely.
@Database(entities = [WorkEntryEntity::class], version = 1, exportSchema = true)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun workEntryDao(): WorkEntryDao
}
