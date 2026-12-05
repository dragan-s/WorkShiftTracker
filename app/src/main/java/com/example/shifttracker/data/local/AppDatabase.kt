package com.example.shifttracker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.shifttracker.data.local.dao.WorkEntryDao
import com.example.shifttracker.data.local.entity.WorkEntryEntity

@Database(entities = [WorkEntryEntity::class], version = 3, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun workEntryDao(): WorkEntryDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE work_entries ADD COLUMN hours INTEGER NOT NULL DEFAULT 8")
            }
        }
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE IF NOT EXISTS `work_entries_new` (`date` TEXT NOT NULL, `primaryStatus` TEXT NOT NULL, `primaryHours` INTEGER NOT NULL, `secondaryStatus` TEXT, `secondaryHours` INTEGER NOT NULL, PRIMARY KEY(`date`))")
                database.execSQL("INSERT INTO work_entries_new (date, primaryStatus, primaryHours, secondaryStatus, secondaryHours) SELECT date, status, hours, NULL, 0 FROM work_entries")
                database.execSQL("DROP TABLE work_entries")
                database.execSQL("ALTER TABLE work_entries_new RENAME TO work_entries")
            }
        }
    }
}
