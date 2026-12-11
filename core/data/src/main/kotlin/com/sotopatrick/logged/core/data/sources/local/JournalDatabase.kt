package com.sotopatrick.logged.core.data.sources.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/** Room database containing on-device journal entries and bullets. */
@Database(
    entities = [EntryEntity::class, BulletEntity::class],
    version = 1,
    exportSchema = true,
)
@TypeConverters(JournalTypeConverters::class)
abstract class JournalDatabase : RoomDatabase() {
    /** Provides journal data access operations. */
    abstract fun journalDao(): JournalDao
}
