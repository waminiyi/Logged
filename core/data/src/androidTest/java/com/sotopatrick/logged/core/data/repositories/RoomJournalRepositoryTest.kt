package com.sotopatrick.logged.core.data.repositories

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.sotopatrick.logged.core.data.sources.local.JournalDatabase
import com.sotopatrick.logged.core.model.Bullet
import com.sotopatrick.logged.core.model.Entry
import com.sotopatrick.logged.core.model.EntryWithBullets
import com.sotopatrick.logged.core.model.JournalError
import com.sotopatrick.logged.core.model.JournalResult
import com.sotopatrick.logged.core.model.JournalSection
import com.sotopatrick.logged.core.model.Mood
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomJournalRepositoryTest {
    private lateinit var database: JournalDatabase
    private val date = LocalDate.of(2026, 12, 11)
    private val time = Instant.parse("2026-12-11T12:00:00Z")
    private lateinit var repository: RoomJournalRepository

    @Before
    fun setUp() {
        database =
            Room.inMemoryDatabaseBuilder(
                InstrumentationRegistry.getInstrumentation().targetContext,
                JournalDatabase::class.java,
            ).build()
        repository = RoomJournalRepository(database, Clock.fixed(time, ZoneOffset.UTC))
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun givenMissingEntry_whenRead_thenReturnNull() = runBlocking {
        assertEquals(JournalResult.Success(null), repository.getEntry(date))
    }

    @Test
    fun givenEntry_whenSavedAgain_thenValuesChangeWithoutDeletingBullets() = runBlocking {
        val original = entry()
        val bullet = bullet("first", JournalSection.TODAY, 0)
        assertEquals(JournalResult.Success(original.copy(updatedAt = time)), repository.saveEntry(original))
        assertEquals(JournalResult.Success(Unit), repository.saveBullet(bullet))
        val changed = original.copy(mood = Mood.GOOD, bedtime = LocalTime.of(23, 30), waterMl = 250)
        assertEquals(JournalResult.Success(changed.copy(updatedAt = time.plusNanos(2))), repository.saveEntry(changed))
        assertEquals(
            JournalResult.Success(EntryWithBullets(changed.copy(updatedAt = time.plusNanos(2)), listOf(bullet))),
            repository.getEntry(date),
        )
    }

    @Test
    fun givenBulletsInSeveralSections_whenRead_thenEachSectionIsOrderedByPosition() = runBlocking {
        repository.saveEntry(entry())
        val later = bullet("later", JournalSection.TODAY, 5)
        val earlier = bullet("earlier", JournalSection.TODAY, 1)
        val tomorrow = bullet("tomorrow", JournalSection.TOMORROW, 2)
        repository.saveBullet(later)
        repository.saveBullet(tomorrow)
        repository.saveBullet(earlier)
        assertEquals(
            JournalResult.Success(
                EntryWithBullets(entry().copy(updatedAt = time.plusNanos(3)), listOf(earlier, later, tomorrow)),
            ),
            repository.getEntry(date),
        )
    }

    @Test
    fun givenExistingBullet_whenTextIsEdited_thenReadReturnsOneUpdatedBulletInOrder() = runBlocking {
        assertEquals(JournalResult.Success(entry().copy(updatedAt = time)), repository.saveEntry(entry()))
        val first = bullet("first", JournalSection.TODAY, 1)
        val original = bullet("edited", JournalSection.TODAY, 3)
        val last = bullet("last", JournalSection.TODAY, 5)
        assertEquals(JournalResult.Success(Unit), repository.saveBullet(last))
        assertEquals(JournalResult.Success(Unit), repository.saveBullet(original))
        assertEquals(JournalResult.Success(Unit), repository.saveBullet(first))
        val edited = original.copy(text = "Updated text")
        assertEquals(JournalResult.Success(Unit), repository.saveBullet(edited))
        assertEquals(
            JournalResult.Success(
                EntryWithBullets(entry().copy(updatedAt = time.plusNanos(4)), listOf(first, edited, last)),
            ),
            repository.getEntry(date),
        )
    }

    @Test
    fun givenBulletChanges_whenSavedAndDeleted_thenTimestampChangesWithoutRenumbering() = runBlocking {
        repository.saveEntry(entry())
        val first = bullet("first", JournalSection.TODAY, 2)
        val second = bullet("second", JournalSection.TODAY, 7)
        repository.saveBullet(first)
        val laterTime = time.plusSeconds(60)
        val laterRepository = RoomJournalRepository(database, Clock.fixed(laterTime, ZoneOffset.UTC))
        assertEquals(JournalResult.Success(Unit), laterRepository.saveBullet(second))
        assertEquals(laterTime, database.journalDao().getEntry(date)?.updatedAt)
        val deletionTime = time.plusSeconds(120)
        val deleteRepository = RoomJournalRepository(database, Clock.fixed(deletionTime, ZoneOffset.UTC))
        assertEquals(JournalResult.Success(Unit), deleteRepository.deleteBullet(first.id))
        assertEquals(
            JournalResult.Success(EntryWithBullets(entry().copy(updatedAt = deletionTime), listOf(second))),
            laterRepository.getEntry(date),
        )
    }

    @Test
    fun givenMissingEntryOrBullet_whenMutated_thenReturnWriteFailure() = runBlocking {
        val failure = JournalResult.Failure(JournalError.WriteFailure)
        assertEquals(failure, repository.saveBullet(bullet("missing", JournalSection.TODAY, 0)))
        assertEquals(failure, repository.deleteBullet("missing"))
        assertNull(database.journalDao().getBullet("missing"))
    }

    @Test
    fun givenBulletMovedBetweenEntries_whenSaved_thenBothEntriesAreUpdated() = runBlocking {
        val otherDate = date.minusDays(1)
        repository.saveEntry(entry())
        repository.saveEntry(entry().copy(date = otherDate))
        val bullet = bullet("move", JournalSection.TODAY, 0)
        repository.saveBullet(bullet)
        val laterTime = time.plusSeconds(60)
        val laterRepository = RoomJournalRepository(database, Clock.fixed(laterTime, ZoneOffset.UTC))
        assertEquals(JournalResult.Success(Unit), laterRepository.saveBullet(bullet.copy(entryDate = otherDate)))
        assertEquals(laterTime, database.journalDao().getEntry(date)?.updatedAt)
        assertEquals(laterTime, database.journalDao().getEntry(otherDate)?.updatedAt)
        assertEquals(otherDate, database.journalDao().getBullet(bullet.id)?.entryDate)
    }

    @Test
    fun givenTimestampUpdateFails_whenSavingBullet_thenBulletWriteRollsBack() = runBlocking {
        repository.saveEntry(entry())
        database.openHelper.writableDatabase.execSQL(
            "CREATE TRIGGER reject_entry_update BEFORE UPDATE ON entries " +
                "BEGIN SELECT RAISE(ABORT, 'rejected'); END",
        )
        val bullet = bullet("rollback", JournalSection.TODAY, 0)
        assertEquals(JournalResult.Failure(JournalError.WriteFailure), repository.saveBullet(bullet))
        assertNull(database.journalDao().getBullet(bullet.id))
        assertEquals(time, database.journalDao().getEntry(date)?.updatedAt)
    }

    @Test
    fun givenTimestampUpdateFails_whenDeletingBullet_thenDeleteRollsBack() = runBlocking {
        repository.saveEntry(entry())
        val bullet = bullet("rollback", JournalSection.TODAY, 0)
        repository.saveBullet(bullet)
        database.openHelper.writableDatabase.execSQL(
            "CREATE TRIGGER reject_entry_update BEFORE UPDATE ON entries " +
                "BEGIN SELECT RAISE(ABORT, 'rejected'); END",
        )
        assertEquals(JournalResult.Failure(JournalError.WriteFailure), repository.deleteBullet(bullet.id))
        assertEquals(bullet.id, database.journalDao().getBullet(bullet.id)?.id)
        assertEquals(time.plusNanos(1), database.journalDao().getEntry(date)?.updatedAt)
    }

    @Test
    fun givenClosedDatabase_whenReadingOrWriting_thenReturnTypedFailures() = runBlocking {
        database.close()
        assertEquals(JournalResult.Failure(JournalError.ReadFailure), repository.getEntry(date))
        assertEquals(JournalResult.Failure(JournalError.WriteFailure), repository.saveEntry(entry()))
    }

    @Test
    fun givenEqualAndBackwardsClocks_whenMutatingEntryAndBullet_thenTimestampsIncrease() = runBlocking {
        repository.saveEntry(entry())
        val backwards = RoomJournalRepository(database, Clock.fixed(time.minusSeconds(30), ZoneOffset.UTC))
        assertEquals(
            JournalResult.Success(entry().copy(updatedAt = time.plusNanos(1))),
            backwards.saveEntry(entry()),
        )
        val bullet = bullet("edit", JournalSection.TODAY, 0)
        assertEquals(JournalResult.Success(Unit), repository.saveBullet(bullet))
        assertEquals(time.plusNanos(2), database.journalDao().getEntry(date)?.updatedAt)
        assertEquals(JournalResult.Success(Unit), backwards.saveBullet(bullet.copy(text = "edited")))
        assertEquals(time.plusNanos(3), database.journalDao().getEntry(date)?.updatedAt)
        assertEquals(JournalResult.Success(Unit), backwards.deleteBullet(bullet.id))
        assertEquals(time.plusNanos(4), database.journalDao().getEntry(date)?.updatedAt)
    }

    @Test
    fun givenBackwardsClockAndDifferentTimestamps_whenMovingBullet_thenBothTimestampsIncrease() = runBlocking {
        val otherDate = date.minusDays(1)
        repository.saveEntry(entry())
        repository.saveEntry(entry().copy(date = otherDate))
        val bullet = bullet("move", JournalSection.TODAY, 0)
        repository.saveBullet(bullet)
        repository.saveBullet(bullet.copy(text = "edited"))
        val backwards = RoomJournalRepository(database, Clock.fixed(time.minusSeconds(30), ZoneOffset.UTC))
        assertEquals(JournalResult.Success(Unit), backwards.saveBullet(bullet.copy(entryDate = otherDate)))
        assertEquals(time.plusNanos(3), database.journalDao().getEntry(date)?.updatedAt)
        assertEquals(time.plusNanos(1), database.journalDao().getEntry(otherDate)?.updatedAt)
    }

    @Test
    fun givenTimestampCannotAdvance_whenSavingBullet_thenMutationRollsBack() = runBlocking {
        val maximumTime = RoomJournalRepository(database, Clock.fixed(Instant.MAX, ZoneOffset.UTC))
        assertEquals(JournalResult.Success(entry().copy(updatedAt = Instant.MAX)), maximumTime.saveEntry(entry()))
        val bullet = bullet("overflow", JournalSection.TODAY, 0)
        assertEquals(JournalResult.Failure(JournalError.WriteFailure), maximumTime.saveBullet(bullet))
        assertNull(database.journalDao().getBullet(bullet.id))
        assertEquals(Instant.MAX, database.journalDao().getEntry(date)?.updatedAt)
    }

    @Test
    fun givenFileDatabase_whenReopened_thenEntryAndOrderedBulletsPersist() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "journal-test-${UUID.randomUUID()}.db"
        var fileDatabase: JournalDatabase? = null
        try {
            fileDatabase = Room.databaseBuilder(context, JournalDatabase::class.java, name).build()
            val writer = RoomJournalRepository(fileDatabase, Clock.fixed(time, ZoneOffset.UTC))
            val populated =
                entry().copy(
                    mood = Mood.GOOD,
                    sleepQuality = 4,
                    bedtime = LocalTime.of(23, 30),
                    wakeTime = LocalTime.of(7, 15),
                    waterMl = 750,
                    sport = true,
                )
            val earlier = bullet("earlier", JournalSection.TODAY, 1)
            val later = bullet("later", JournalSection.TODAY, 4)
            val tomorrow = bullet("tomorrow", JournalSection.TOMORROW, 0)
            assertEquals(JournalResult.Success(populated.copy(updatedAt = time)), writer.saveEntry(populated))
            assertEquals(JournalResult.Success(Unit), writer.saveBullet(later))
            assertEquals(JournalResult.Success(Unit), writer.saveBullet(tomorrow))
            assertEquals(JournalResult.Success(Unit), writer.saveBullet(earlier))
            fileDatabase.close()
            fileDatabase = Room.databaseBuilder(context, JournalDatabase::class.java, name).build()
            val reader = RoomJournalRepository(fileDatabase, Clock.fixed(time, ZoneOffset.UTC))
            assertEquals(
                JournalResult.Success(
                    EntryWithBullets(populated.copy(updatedAt = time.plusNanos(3)), listOf(earlier, later, tomorrow)),
                ),
                reader.getEntry(date),
            )
        } finally {
            fileDatabase?.close()
            context.deleteDatabase(name)
        }
    }

    private fun entry() =
        Entry(
            date = date,
            mood = null,
            sleepQuality = null,
            bedtime = null,
            wakeTime = null,
            waterMl = 0,
            sport = null,
            updatedAt = Instant.EPOCH,
        )

    private fun bullet(id: String, section: JournalSection, position: Int) =
        Bullet(id = id, entryDate = date, section = section, position = position, text = id)
}
