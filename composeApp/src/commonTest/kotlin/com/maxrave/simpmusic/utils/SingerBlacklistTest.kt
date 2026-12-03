package com.maxrave.simpmusic.utils

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SingerBlacklistTest {
    @Test
    fun parsesOneArtistPerLineAndRemovesDuplicatesIgnoringCase() {
        assertEquals(
            listOf("Artist One", "artist two"),
            SingerBlacklist.parse(" Artist One \nartist two\nARTIST ONE\n\n"),
        )
    }

    @Test
    fun matchesArtistNamesIgnoringCaseAndWhitespace() {
        val blocked = setOf("artist one", "artist two")
        assertTrue(SingerBlacklist.isBlocked(listOf("Other", " ARTIST ONE "), blocked))
        assertFalse(SingerBlacklist.isBlocked(listOf("Other", "Artist Three"), blocked))
    }

    @Test
    fun matchesTurkishNamesUsingUnicodeCaseInsensitiveComparison() {
        val blocked = listOf("İbrahim", "Işık")
        assertTrue(SingerBlacklist.isBlocked(listOf("ibrahim"), blocked))
        assertTrue(SingerBlacklist.isBlocked(listOf("ışık"), blocked))
    }

    @Test
    fun serializesCleanNamesAsSeparateLines() {
        assertEquals(
            "Artist One\nArtist Two",
            SingerBlacklist.serialize("Artist One\n\n Artist Two \nartist one"),
        )
    }
}
