package com.ibrahimutkusarican.muse.core.data

import com.ibrahimutkusarican.muse.core.domain.ArtworkList
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

internal const val PAGE_SIZE = 20

/** The museum refuses anything past this many results, whatever `totalPages` says. */
internal const val SEARCH_LIMIT = 1_000

internal val ARTWORK_CACHE_AGE = 24.hours
internal val SEARCH_CACHE_AGE = 1.hours

/** The `query` of this list in the database. Upper case and extra spaces do not make a new search. */
internal val ArtworkList.key: String
    get() = when (this) {
        ArtworkList.Discover -> ""
        is ArtworkList.Search -> words.trim().replace(whitespace, " ").lowercase()
    }

internal val ArtworkList.cacheAge: Duration
    get() = when (this) {
        ArtworkList.Discover -> ARTWORK_CACHE_AGE
        is ArtworkList.Search -> SEARCH_CACHE_AGE
    }

/** Blank words would share the key of Discover. */
internal val ArtworkList.findsNothing: Boolean
    get() = this is ArtworkList.Search && words.isBlank()

/** A time in the future is not fresh: the clock of the device was changed. */
internal fun Instant.isFresh(now: Instant, age: Duration): Boolean = now - this in Duration.ZERO..<age

private val whitespace = Regex("\\s+")
