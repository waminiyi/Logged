package com.sotopatrick.logged.core.model

/** Failure of a journal storage operation; it never carries journal content. */
sealed interface JournalError {
    /** The stored journal data could not be read. */
    data object ReadFailure : JournalError

    /** The journal data could not be written. */
    data object WriteFailure : JournalError
}
