package com.sotopatrick.logged.core.data.repositories

import com.sotopatrick.logged.core.model.Bullet
import com.sotopatrick.logged.core.model.Entry
import com.sotopatrick.logged.core.model.EntryWithBullets
import com.sotopatrick.logged.core.model.JournalResult
import java.time.LocalDate

/** Access to journal entries and bullets stored on the device. */
interface JournalRepository {
    /** Returns the entry of [date] with its bullets ordered by section and position, or null if none exists. */
    suspend fun getEntry(date: LocalDate): JournalResult<EntryWithBullets?>

    /** Creates or replaces the entry of `entry.date` and returns the stored entry. */
    suspend fun saveEntry(entry: Entry): JournalResult<Entry>

    /** Creates or replaces the bullet with the same id and updates its entry's `updatedAt`. */
    suspend fun saveBullet(bullet: Bullet): JournalResult<Unit>

    /** Deletes the bullet with [id] and updates its entry's `updatedAt`. */
    suspend fun deleteBullet(id: String): JournalResult<Unit>
}
