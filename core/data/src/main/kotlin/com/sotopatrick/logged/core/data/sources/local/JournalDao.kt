package com.sotopatrick.logged.core.data.sources.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import java.time.LocalDate

/** Data access operations for journal entries and bullets. */
@Dao
interface JournalDao {
    /** Returns the entry for [date], or null when no entry exists. */
    @Query("SELECT * FROM entries WHERE date = :date")
    suspend fun getEntry(date: LocalDate): EntryEntity?

    /** Inserts or replaces [entry], using its date as the unique key. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEntry(entry: EntryEntity)

    /** Returns bullets for [entryDate] ordered by section and position. */
    @Query(
        "SELECT * FROM bullets WHERE entryDate = :entryDate " +
            "ORDER BY section ASC, position ASC",
    )
    suspend fun getBullets(entryDate: LocalDate): List<BulletEntity>

    /** Inserts or replaces [bullet], using its identifier as the unique key. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBullet(bullet: BulletEntity)

    /** Deletes [bullet] when it exists. */
    @Delete
    suspend fun deleteBullet(bullet: BulletEntity): Int

    /** Returns the bullet with [id], or null when no bullet exists. */
    @Query("SELECT * FROM bullets WHERE id = :id")
    suspend fun getBullet(id: String): BulletEntity?
}
