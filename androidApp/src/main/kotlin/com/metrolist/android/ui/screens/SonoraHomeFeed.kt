package com.metrolist.android.ui.screens

import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.ArtistItem
import com.metrolist.shared.model.Chip
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.YTItem
import com.metrolist.shared.model.isPodcast
import com.metrolist.shared.model.isPodcastChip
import com.metrolist.shared.model.isVideoShelf
import com.metrolist.shared.ui.screens.HomeShelf
import com.metrolist.shared.ui.screens.HomeShelfStyle

// Some Home responses supply only filter params, without a podcast browse ID.
internal fun Chip.matchesPodcastTab(label: String): Boolean = isPodcastChip || title.trim().equals(label, ignoreCase = true)

internal data class HomeFeature(
    val label: String,
    val item: YTItem,
)

internal data class SonoraHomeFeed(
    val features: List<HomeFeature>,
    val rails: List<HomeShelf>,
    val mixes: List<PlaylistItem>,
    val artists: List<ArtistItem>,
    val remaining: List<HomeShelf>,
)

private val featuredKeys = listOf("new_releases", "keep_listening", "forgotten_favorites", "quick_picks")

// Only consume shelves already filtered by HomeShelfCache. Keep the original items, including their playback source.
internal fun buildSonoraHomeFeed(
    shelves: List<HomeShelf>,
    enabled: (YTItem) -> Boolean,
): SonoraHomeFeed {
    val rails =
        featuredKeys.mapNotNull { key ->
            shelves.firstOrNull {
                it.key == key && it.items.isNotEmpty() && !it.items.isVideoShelf() &&
                    it.items.all { item -> item is AlbumItem || item is SongItem }
            }
        }
    val candidates =
        (rails + shelves)
            .distinctBy { it.key }
            .filter { it.style != HomeShelfStyle.MOOD_AND_GENRES && !it.items.isVideoShelf() }
    val seen = mutableSetOf<String>()
    val features =
        buildList {
            for (shelf in candidates) {
                val item =
                    shelf.items.firstOrNull {
                        (it is AlbumItem || it is SongItem || it is PlaylistItem) &&
                            it.id.isNotBlank() && it.title.isNotBlank() && !it.thumbnail.isNullOrBlank() &&
                            !it.isPodcast && !it.isUnavailable && enabled(it) && it.id !in seen
                    } ?: continue
                seen += item.id
                add(HomeFeature(shelf.title, item))
                if (size == 3) break
            }
        }

    fun eligible(item: YTItem) = item.id.isNotBlank() && !item.isUnavailable && !item.isPodcast && enabled(item)

    val items =
        candidates
            .asSequence()
            .flatMap { it.items.asSequence() }
    val mixes =
        items
            .filterIsInstance<PlaylistItem>()
            .filter { it.id.removePrefix("VL").startsWith("RD") || it.radioEndpointParams != null }
            .filter(::eligible)
            .distinctBy { it.id.removePrefix("VL") }
            .take(8)
            .toList()
    val artists = linkedMapOf<String, ArtistItem>()
    val blocked = mutableSetOf<String>()
    for (artist in items.filterIsInstance<ArtistItem>()) {
        if (!eligible(artist)) continue
        if (artist.isBlocked) {
            blocked += artist.id
        } else if (!artist.thumbnail.isNullOrBlank()) {
            artists[artist.id] = artist
        }
    }
    val artwork = artists.values.mapTo(mutableSetOf()) { it.thumbnail }
    for (item in items) {
        if (artists.size >= 12) break
        val credits =
            when (item) {
                is SongItem -> item.artists
                is AlbumItem -> item.artists
                else -> continue
            }
        if (credits.isEmpty() || !eligible(item)) continue
        for (credit in credits) {
            if (artists.size >= 12) break
            val id = credit.id?.takeIf(String::isNotBlank) ?: continue
            val cover = credit.thumbnail ?: item.thumbnail ?: continue
            if (credit.name.isNotBlank() && id !in artists && id !in blocked && artwork.add(cover)) {
                artists[id] = ArtistItem(id, credit.name, cover)
            }
        }
    }
    val used = rails.mapTo(mutableSetOf()) { it.key }
    return SonoraHomeFeed(features, rails, mixes, artists.values.take(12), shelves.filterNot { it.key in used })
}
