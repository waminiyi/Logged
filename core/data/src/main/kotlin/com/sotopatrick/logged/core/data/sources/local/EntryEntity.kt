package com.sotopatrick.logged.core.data.sources.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.sotopatrick.logged.core.model.Mood
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

/** Room representation of a journal entry, keyed by its unique date. */
@Entity(tableName = "entries")
data class EntryEntity(
    @PrimaryKey val date: LocalDate,
    val mood: Mood?,
    val sleepQuality: Int?,
    val bedtime: LocalTime?,
    val wakeTime: LocalTime?,
    val waterMl: Int,
    val sport: Boolean?,
    val updatedAt: Instant,
)
