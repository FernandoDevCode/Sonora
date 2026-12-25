package com.metrolist.android.playback

import com.metrolist.shared.api.musicvideo.MusicTrackResult
import com.metrolist.shared.model.MUSIC_VIDEO_TYPE_VIDEO
import com.metrolist.shared.model.SongCatalog
import com.metrolist.shared.model.SongItem
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class SonoraExactVideoTest {
    @Test
    fun shorterAudioClampsPositionAndFailedLookupsKeepOriginal() =
        runTest {
            val clip =
                SongItem("clip", "Clip", null, emptyList(), null, musicVideoType = MUSIC_VIDEO_TYPE_VIDEO, catalog = SongCatalog.YT_MUSIC)
            val track = clip.copy(id = "track", duration = 60L, catalog = null)
            val selected = resolveAndroidAudioTrackSelection(clip, 90000L, false) { MusicTrackResult.Found(track) }
            assertEquals("track", selected.song.id)
            assertEquals(SongCatalog.YT_MUSIC, selected.song.catalog)
            assertEquals(59999L, selected.positionMs)
            assertSame(clip, resolveAndroidAudioTrackSelection(clip, 90000L, false) { MusicTrackResult.NotFound }.song)
            val timeout = resolveAndroidAudioTrackSelection(clip, 90000L, false, lookupTimeoutMs = 20L) { awaitCancellation() }
            assertSame(clip, timeout.song)
            assertEquals(90000L, timeout.positionMs)
            assertSame(track, originalAudioForVideo("clip", "clip", track))
            assertNull(originalAudioForVideo("other", "clip", track))
        }

    @Test
    fun onlyLastOfTenVideoSwitchesCanCommitEvenWithRepeatedIds() {
        val attempts = (1L..10L).map { AndroidVideoModeController.PlaybackTarget("same", it, it) }
        val accepted = attempts.filterIndexed { i, target -> target.isCurrent(i + 1L, 10L, 10L, 10L, "same") }
        assertEquals(listOf(attempts.last()), accepted)
        assertTrue(!attempts.last().isCurrent(10L, 10L, 10L, 11L, "same"))
        assertTrue(!attempts.last().isCurrent(10L, 10L, 11L, 10L, "same"))
    }

    @Test
    fun exactVideoSkipsLookupEvenOnColdAudioStart() =
        runBlocking {
            val source =
                SongItem(
                    "vH0vDqEEBSY",
                    "Mars",
                    null,
                    emptyList(),
                    null,
                    musicVideoType = MUSIC_VIDEO_TYPE_VIDEO,
                    catalog = SongCatalog.YOUTUBE,
                )
            var calls = 0
            for (video in listOf(false, true, false)) {
                val selected =
                    resolveAndroidAudioTrackSelection(source, 1234L, video) {
                        calls++
                        MusicTrackResult.NotFound
                    }
                assertEquals(source, selected.song)
                assertEquals(1234L, selected.positionMs)
            }
            assertEquals(0, calls)
            resolveAndroidAudioTrackSelection(source.copy(catalog = SongCatalog.YT_MUSIC), 0L, false) {
                calls++
                MusicTrackResult.NotFound
            }
            assertEquals(1, calls)
        }
}
