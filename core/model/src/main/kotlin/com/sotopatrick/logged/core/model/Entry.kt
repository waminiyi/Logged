package com.sotopatrick.logged.core.model

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

/**
 * The journal entry of one day; [date] is its unique key.
 *
 * @property sleepQuality sleep quality from 1 to 5 stars, if recorded.
 * @property bedtime time the user went to bed, if recorded.
 * @property wakeTime time the user woke up, if recorded.
 * @property waterMl water drunk, in millilitres.
 * @property sport whether sport was done, if recorded.
 * @property updatedAt last time the entry or one of its bullets changed.
 */
data class Entry(
    val date: LocalDate,
    val mood: Mood?,
    val sleepQuality: Int?,
    val bedtime: LocalTime?,
    val wakeTime: LocalTime?,
    val waterMl: Int,
    val sport: Boolean?,
    val updatedAt: Instant,
)
