package com.sotopatrick.logged.core.model

/** An [entry] together with its [bullets]. */
data class EntryWithBullets(
    val entry: Entry,
    val bullets: List<Bullet>,
)
