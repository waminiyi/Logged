package com.sotopatrick.logged.core.data.sources.local

import androidx.room.TypeConverter
import com.sotopatrick.logged.core.model.JournalSection
import com.sotopatrick.logged.core.model.Mood
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

/** Converts Java time values and journal enums for Room storage. */
object JournalTypeConverters {
    @TypeConverter
    @JvmStatic
    fun localDateToString(value: LocalDate?): String? = value?.toString()

    @TypeConverter
    @JvmStatic
    fun stringToLocalDate(value: String?): LocalDate? = value?.let { LocalDate.parse(it) }

    @TypeConverter
    @JvmStatic
    fun localTimeToString(value: LocalTime?): String? = value?.toString()

    @TypeConverter
    @JvmStatic
    fun stringToLocalTime(value: String?): LocalTime? = value?.let { LocalTime.parse(it) }

    @TypeConverter
    @JvmStatic
    fun instantToString(value: Instant?): String? = value?.toString()

    @TypeConverter
    @JvmStatic
    fun stringToInstant(value: String?): Instant? = value?.let { Instant.parse(it) }

    @TypeConverter
    @JvmStatic
    fun moodToString(value: Mood?): String? = value?.name

    @TypeConverter
    @JvmStatic
    fun stringToMood(value: String?): Mood? = value?.let { Mood.valueOf(it) }

    @TypeConverter
    @JvmStatic
    fun journalSectionToString(value: JournalSection?): String? = value?.name

    @TypeConverter
    @JvmStatic
    fun stringToJournalSection(value: String?): JournalSection? = value?.let { JournalSection.valueOf(it) }
}
