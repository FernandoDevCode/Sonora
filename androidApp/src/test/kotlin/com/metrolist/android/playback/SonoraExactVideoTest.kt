package com.metrolist.android.playback

import com.metrolist.shared.api.musicvideo.MusicTrackResult
import com.metrolist.shared.model.MUSIC_VIDEO_TYPE_VIDEO
import com.metrolist.shared.model.SongCatalog
import com.metrolist.shared.model.SongItem
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class SonoraExactVideoTest {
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
