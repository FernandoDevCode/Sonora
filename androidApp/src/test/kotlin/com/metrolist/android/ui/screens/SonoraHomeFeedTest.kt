package com.metrolist.android.ui.screens

import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.ArtistItem
import com.metrolist.shared.model.ArtistTiny
import com.metrolist.shared.model.Chip
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.YTItem
import com.metrolist.shared.ui.screens.HomeShelf
import com.metrolist.shared.ui.screens.HomeShelfStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class SonoraHomeFeedTest {
    private val artist = ArtistTiny("a", "Artist")
    private val song = SongItem("s", "Track", "thumb", listOf(artist), null)
    private val release = AlbumItem("r", "Release", "cover", listOf(artist))

    private fun shelf(
        key: String,
        vararg items: YTItem,
    ) = HomeShelf(key, key, items.toList(), HomeShelfStyle.CAROUSEL)

    @Test
    fun largeShelfSkipsUnneededAvailabilityChecks() {
        val songs =
            Array(1000) { index ->
                song.copy(id = "s$index", thumbnail = "cover$index", artists = listOf(artist.copy(id = "a$index")))
            }
        var checks = 0
        val feed =
            buildSonoraHomeFeed(listOf(shelf("new_releases", *songs))) {
                checks++
                true
            }
        assertEquals((0 until 12).map { "a$it" }, feed.artists.map { it.id })
        assertTrue("Performed $checks checks", checks <= 13)
    }

    @Test
    fun recognizesPodcastFiltersWithOrWithoutBrowseId() {
        assertTrue(Chip("Podcasts", params = "filter").matchesPodcastTab("Podcasts"))
        assertTrue(Chip("Shows", browseId = "FEmusic_podcasts").matchesPodcastTab("Podcasts"))
        assertTrue(!Chip("Party").matchesPodcastTab("Podcasts"))
    }

    @Test
    fun prefersArtistPortraitsAndUsesSharedCoverOnce() {
        val album = release.copy(artists = listOf(artist, ArtistTiny("b", "Other"), ArtistTiny("c", "Guest")))
        val portrait = ArtistItem("a", "Artist", "portrait")
        val shelves = listOf(shelf("new_releases", album), shelf("artists", portrait))
        val feed = buildSonoraHomeFeed(shelves) { true }
        assertEquals(listOf("portrait", "cover"), feed.artists.map { it.thumbnail })
        assertSame(portrait, feed.artists.first())
    }

    @Test
    fun emptyFeedAddsNoRecommendations() {
        val feed = buildSonoraHomeFeed(emptyList()) { true }
        assertTrue(feed.features.isEmpty())
        assertTrue(feed.rails.isEmpty())
        assertTrue(feed.mixes.isEmpty())
        assertTrue(feed.artists.isEmpty())
    }

    @Test
    fun discoveryWorksWithoutAnyLibraryShelf() {
        val releases = shelf("new_releases", release)
        val feed = buildSonoraHomeFeed(listOf(releases)) { true }
        assertSame(release, feed.features.single().item)
        assertSame(releases, feed.rails.single())
        assertTrue(feed.remaining.isEmpty())
    }

    @Test
    fun skipsUnavailableAndDisabledHighlightsAndKeepsOriginalSelection() {
        val unavailable = song.copy(id = "removed", isUnavailable = true)
        val offline = song.copy(id = "online")
        val picks = shelf("quick_picks", unavailable, offline, song)
        val feed = buildSonoraHomeFeed(listOf(picks)) { it.id != offline.id }
        assertSame(song, feed.features.single().item)
    }

    @Test
    fun respectsVisibleShelvesAndKeepsNativeSections() {
        val native = shelf("speed_dial", song)
        val releases = shelf("new_releases", release)
        val visible = buildSonoraHomeFeed(listOf(native, releases)) { true }
        assertEquals(listOf(releases), visible.rails)
        assertSame(native, visible.remaining.single())
        assertEquals(listOf("a"), visible.artists.map { it.id })
        val hidden = buildSonoraHomeFeed(listOf(native)) { true }
        assertTrue(hidden.rails.isEmpty())
        assertSame(song, hidden.features.single().item)
    }

    @Test
    fun deduplicatesHighlightsAndRadioPlaylists() {
        val mix = PlaylistItem("RD1", "Radio", "thumb")
        val shelves =
            listOf(
                shelf("keep_listening", song),
                shelf("quick_picks", song),
                shelf("more", mix, mix.copy(id = "VLRD1"), mix.copy(id = "PL1")),
            )
        val feed = buildSonoraHomeFeed(shelves) { true }
        assertEquals(listOf(song, mix), feed.features.map { it.item })
        assertSame(mix, feed.mixes.single())
    }
}
