package com.metrolist.android.playback

import com.metrolist.shared.model.SongCatalog
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.playback.MusicQueueEntry
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class SonoraMediaRatingTest {
    private val music = SongItem("same", "Track", null, emptyList(), null, catalog = SongCatalog.YT_MUSIC)
    private val video = music.copy(catalog = SongCatalog.YOUTUBE)
    private val entries = listOf(MusicQueueEntry(10L, music), MusicQueueEntry(22L, video))

    @Test
    fun queueRatingFollowsOccurrenceAcrossReordering() {
        val key = AutomotiveMediaIds.queueSong(22L, video.id)
        assertSame(video, mediaSessionRatingSong(key, entries, music))
        assertSame(video, mediaSessionRatingSong(key, entries.reversed(), music))
        assertNull(mediaSessionRatingSong(key, entries.take(1), music))
        assertNull(mediaSessionRatingSong(AutomotiveMediaIds.queueSong(10L, "different"), entries, music))
    }

    @Test
    fun bareIdUsesActiveCatalogOrRejectsAnAmbiguousRating() {
        for (key in listOf(video.id, AutomotiveMediaIds.song(video.id))) {
            assertSame(video, mediaSessionRatingSong(key, entries, video))
            assertNull(mediaSessionRatingSong(key, entries, null))
            assertSame(music, mediaSessionRatingSong(key, entries.take(1), null))
        }
    }
}
