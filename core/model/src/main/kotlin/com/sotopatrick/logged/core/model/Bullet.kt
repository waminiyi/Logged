package com.sotopatrick.logged.core.model

import java.time.LocalDate

/**
 * A text bullet attached to the entry of [entryDate].
 *
 * @property id unique identifier of the bullet.
 * @property section section the bullet belongs to.
 * @property position zero-based order of the bullet within its [section].
 */
data class Bullet(
    val id: String,
    val entryDate: LocalDate,
    val section: JournalSection,
    val position: Int,
    val text: String,
)
