package com.maxrave.simpmusic.utils

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Shared in-memory view of the persistent artist blacklist.
 * Names are stored one per line and compared case-insensitively.
 */
object SingerBlacklist {
    const val DATA_STORE_KEY = "singer_blacklist"

    private val _blockedArtists = MutableStateFlow<List<String>>(emptyList())
    val blockedArtists: StateFlow<List<String>> = _blockedArtists.asStateFlow()

    /** Parse artist names while preserving their casing and removing duplicates. */
    fun parse(raw: String?): List<String> {
        val result = mutableListOf<String>()
        raw.orEmpty().lineSequence().forEach { line ->
            val name = line.trim()
            if (name.isNotEmpty() && result.none { it.equals(name, ignoreCase = true) }) {
                result += name
            }
        }
        return result
    }

    fun serialize(raw: String?): String = parse(raw).joinToString("\n")

    fun update(raw: String?) {
        _blockedArtists.value = parse(raw)
    }

    fun isBlocked(
        artistNames: Iterable<String?>,
        blocked: Iterable<String> = _blockedArtists.value,
    ): Boolean =
        artistNames.any { artistName ->
            val name = artistName?.trim().orEmpty()
            name.isNotEmpty() && blocked.any { it.trim().equals(name, ignoreCase = true) }
        }
}
