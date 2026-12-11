package com.sotopatrick.logged.core.model

/** Outcome of a journal operation: either a [Success] value or a [Failure] with a [JournalError]. */
sealed interface JournalResult<out T> {
    /** The operation succeeded with [value]. */
    data class Success<out T>(val value: T) : JournalResult<T>

    /** The operation failed with [error]. */
    data class Failure(val error: JournalError) : JournalResult<Nothing>
}
