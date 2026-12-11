package com.sotopatrick.logged.core.data.repositories

import android.database.sqlite.SQLiteException
import androidx.room.withTransaction
import com.sotopatrick.logged.core.data.sources.local.BulletEntity
import com.sotopatrick.logged.core.data.sources.local.EntryEntity
import com.sotopatrick.logged.core.data.sources.local.JournalDatabase
import com.sotopatrick.logged.core.model.Bullet
import com.sotopatrick.logged.core.model.Entry
import com.sotopatrick.logged.core.model.EntryWithBullets
import com.sotopatrick.logged.core.model.JournalError
import com.sotopatrick.logged.core.model.JournalResult
import java.time.Clock
import java.time.DateTimeException
import java.time.Instant
import java.time.LocalDate

/** Room-backed journal storage using [clock] to timestamp changes. */
class RoomJournalRepository(
    private val database: JournalDatabase,
    private val clock: Clock,
) : JournalRepository {
    private val dao = database.journalDao()

    override suspend fun getEntry(date: LocalDate): JournalResult<EntryWithBullets?> =
        storageOperation(JournalError.ReadFailure) {
            database.withTransaction {
                dao.getEntry(date)?.let { entry ->
                    EntryWithBullets(entry.toModel(), dao.getBullets(date).map { it.toModel() })
                }
            }
        }

    override suspend fun saveEntry(entry: Entry): JournalResult<Entry> =
        storageOperation(JournalError.WriteFailure) {
            database.withTransaction {
                val previous = dao.getEntry(entry.date)
                val stored = entry.copy(updatedAt = nextTimestamp(previous?.updatedAt, clock.instant()))
                dao.upsertEntry(stored.toEntity())
                stored
            }
        }

    override suspend fun saveBullet(bullet: Bullet): JournalResult<Unit> =
        storageOperation(JournalError.WriteFailure) {
            database.withTransaction {
                val target = requireNotNull(dao.getEntry(bullet.entryDate))
                val previous = dao.getBullet(bullet.id)
                val now = clock.instant()
                dao.upsertBullet(bullet.toEntity())
                dao.upsertEntry(target.copy(updatedAt = nextTimestamp(target.updatedAt, now)))
                if (previous != null && previous.entryDate != bullet.entryDate) {
                    val previousEntry = requireNotNull(dao.getEntry(previous.entryDate))
                    dao.upsertEntry(previousEntry.copy(updatedAt = nextTimestamp(previousEntry.updatedAt, now)))
                }
            }
        }

    override suspend fun deleteBullet(id: String): JournalResult<Unit> =
        storageOperation(JournalError.WriteFailure) {
            database.withTransaction {
                val bullet = requireNotNull(dao.getBullet(id))
                val entry = requireNotNull(dao.getEntry(bullet.entryDate))
                check(dao.deleteBullet(bullet) == 1)
                dao.upsertEntry(entry.copy(updatedAt = nextTimestamp(entry.updatedAt, clock.instant())))
            }
        }

    private fun nextTimestamp(previous: Instant?, now: Instant): Instant =
        if (previous == null || now > previous) now else previous.plusNanos(1)

    private suspend fun <T> storageOperation(
        error: JournalError,
        operation: suspend () -> T,
    ): JournalResult<T> =
        try {
            JournalResult.Success(operation())
        } catch (_: SQLiteException) {
            JournalResult.Failure(error)
        } catch (_: IllegalStateException) {
            JournalResult.Failure(error)
        } catch (_: IllegalArgumentException) {
            JournalResult.Failure(error)
        } catch (_: DateTimeException) {
            JournalResult.Failure(error)
        }
}

private fun Entry.toEntity() =
    EntryEntity(date, mood, sleepQuality, bedtime, wakeTime, waterMl, sport, updatedAt)

private fun EntryEntity.toModel() =
    Entry(date, mood, sleepQuality, bedtime, wakeTime, waterMl, sport, updatedAt)

private fun Bullet.toEntity() = BulletEntity(id, entryDate, section, position, text)

private fun BulletEntity.toModel() = Bullet(id, entryDate, section, position, text)
