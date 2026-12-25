package com.metrolist.shared.ui

import com.metrolist.shared.ui.components.lyrics.nextLyricsDeadlineDelay
import com.metrolist.shared.ui.player.QueueTrack
import com.metrolist.shared.ui.player.reconcileReorderedTracks
import com.metrolist.shared.ui.theme.artistNameSize
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SonoraScreensTest {
    private fun track(key: Long) =
        QueueTrack(
            id = "same-video",
            title = "Track",
            artist = "Artist",
            thumbnailUrl = null,
            duration = null,
            isExplicit = false,
            isLiked = false,
            isSaved = false,
            entryKey = key,
            uniqueKey = key.toString(),
        )

    @Test
    fun pendingReorderDistinguishesTwoOccurrencesOfTheSameVideo() {
        val original = listOf(track(8), track(15))
        val updated = listOf(original.first().copy(isLiked = true), original.last())
        val rows = reconcileReorderedTracks(original.reversed(), updated, hasPendingReorder = true)
        assertEquals(listOf(15L, 8L), rows.map { it.entryKey })
        assertEquals(listOf(0, 1), rows.map { it.queueIndex })
        assertEquals(listOf(false, true), rows.map { it.isLiked })
    }

    @Test
    fun replacingAnOccurrenceDiscardsTheOldDragOrder() {
        val fresh = listOf(track(15), track(24))
        assertEquals(fresh, reconcileReorderedTracks(listOf(track(8), track(15)), fresh, true))
    }

    @Test
    fun lyricsFollowPlaybackSpeedAndSeeks() {
        val times = listOf(500L, 1500L, 3000L)
        assertEquals(500L, nextLyricsDeadlineDelay(times, 500L, 2f))
        assertEquals(100L, nextLyricsDeadlineDelay(times, 400L, 1f))
        assertNull(nextLyricsDeadlineDelay(times, 3000L, 1f))
        assertNull(nextLyricsDeadlineDelay(times, 501L, 0f))
    }

    @Test
    fun artistNamesUseTheFourSizesFromTheReference() {
        assertEquals(listOf(56, 37, 37, 30, 30, 24), listOf(3, 4, 12, 13, 19, 20).map(::artistNameSize))
    }
}
