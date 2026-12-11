package com.sotopatrick.logged.core.data.sources.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.sotopatrick.logged.core.model.JournalSection
import java.time.LocalDate

/** Room representation of a journal bullet attached to an entry date. */
@Entity(
    tableName = "bullets",
    foreignKeys = [
        ForeignKey(
            entity = EntryEntity::class,
            parentColumns = ["date"],
            childColumns = ["entryDate"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["entryDate"])],
)
data class BulletEntity(
    @PrimaryKey val id: String,
    val entryDate: LocalDate,
    val section: JournalSection,
    val position: Int,
    val text: String,
)
