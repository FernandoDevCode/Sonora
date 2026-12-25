package com.metrolist.android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.artists
import com.metrolist.shared.generated.resources.home_audiobooks
import com.metrolist.shared.generated.resources.home_music
import com.metrolist.shared.generated.resources.home_quick_mixes
import com.metrolist.shared.generated.resources.more_options
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.generated.resources.podcasts
import com.metrolist.shared.generated.resources.see_all
import com.metrolist.shared.generated.resources.shuffle
import com.metrolist.shared.generated.resources.view_album
import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.ArtistItem
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.YTItem
import com.metrolist.shared.settings.displayNames
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.screens.HomeShelf
import com.metrolist.shared.ui.screens.HomeShelfHeaderAction
import org.jetbrains.compose.resources.stringResource

// Android presentation based on N-Stop db8df335, SonoraPresentation and SonoraWeeklyDiscoveryUi.
private val gutter = 20.dp
private val railInsets = PaddingValues(horizontal = gutter)
private val cardShape = RoundedCornerShape(8.dp)
private val secondaryInk = Color(0xFFD4D8E0)

@Composable
internal fun Modifier.sonoraHomeBackground(): Modifier {
    val ground = MaterialTheme.colorScheme.background
    if (ground == Color.Black || ground.luminance() >= 0.5f) return background(ground)
    return background(ground).drawWithCache {
        val wash =
            Brush.radialGradient(
                listOf(Color(0x0DD4D8E0), Color.Transparent),
                center = Offset(size.width * 0.75f, 0f),
                radius = (size.width * 1.2f).coerceAtLeast(1f),
            )
        onDrawBehind { drawRect(wash) }
    }
}

@Composable
internal fun SonoraMediaTabs(
    podcastsSelected: Boolean,
    hidePodcasts: Boolean,
    onMusic: () -> Unit,
    onPodcasts: () -> Unit,
    onSearch: (String) -> Unit,
) {
    val books = stringResource(Res.string.home_audiobooks)
    val tabs =
        buildList {
            add(MediaTab(stringResource(Res.string.home_music), MetrolistIcons.Outlined.MusicNote, !podcastsSelected, onMusic))
            if (!hidePodcasts) {
                add(
                    MediaTab(stringResource(Res.string.podcasts), MetrolistIcons.Outlined.Podcasts, podcastsSelected, onPodcasts),
                )
            }
            add(MediaTab(books, MetrolistIcons.Outlined.Headphones, false) { onSearch(books) })
        }
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = gutter)) {
        val scale = LocalDensity.current.fontScale
        val icons = maxWidth >= 310.dp && scale <= 1.12f
        val cell = maxWidth / tabs.size
        if (scale > 1.25f || cell < 88.dp) {
            LazyRow(Modifier.selectableGroup()) {
                items(tabs) { tab -> MediaOption(tab, false, Modifier.padding(horizontal = 8.dp)) }
            }
        } else {
            Row(Modifier.fillMaxWidth().selectableGroup()) {
                tabs.forEach { tab -> MediaOption(tab, icons, Modifier.weight(1f)) }
            }
        }
    }
}

private data class MediaTab(
    val title: String,
    val icon: ImageVector,
    val active: Boolean,
    val select: () -> Unit,
)

@Composable
private fun MediaOption(
    tab: MediaTab,
    icons: Boolean,
    modifier: Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val ink = if (tab.active) scheme.onBackground else scheme.onSurfaceVariant
    Row(
        modifier
            .drawBehind {
                if (tab.active) {
                    val start = Offset(8.dp.toPx(), size.height - 3.dp.toPx())
                    val end = Offset(size.width - start.x, start.y)
                    drawLine(ink.copy(alpha = 0.09f), start, end, 10.dp.toPx(), StrokeCap.Round)
                    drawLine(ink.copy(alpha = 0.22f), start, end, 5.dp.toPx(), StrokeCap.Round)
                    drawLine(ink, start, end, 2.dp.toPx(), StrokeCap.Round)
                }
            }.selectable(tab.active, role = Role.Tab, onClick = tab.select)
            .heightIn(min = 48.dp)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icons) Icon(tab.icon, null, Modifier.size(17.dp), tint = ink)
        Text(
            tab.title,
            color = ink,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (tab.active) FontWeight.SemiBold else FontWeight.Normal,
            letterSpacing = 0.sp,
            textAlign = TextAlign.Center,
        )
    }
}

private fun YTItem.byline() =
    when (this) {
        is AlbumItem -> artists.displayNames()
        is SongItem -> artists.displayNames()
        is PlaylistItem -> author ?: subtitle.orEmpty()
        else -> ""
    }

@Composable
internal fun SonoraSpotlight(
    pages: List<HomeFeature>,
    open: (YTItem) -> Unit,
    menu: (YTItem) -> Unit,
) {
    val pager = rememberPagerState { pages.size }
    val scheme = MaterialTheme.colorScheme
    Column(Modifier.padding(top = 10.dp)) {
        HorizontalPager(state = pager, contentPadding = railInsets, pageSpacing = 12.dp, key = { pages[it].item.id }) { index ->
            val (label, item) = pages[index]
            Box(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 256.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(Color(0xFF191D23))
                    .combinedClickable(
                        role = Role.Button,
                        onLongClickLabel = stringResource(Res.string.more_options),
                        onClick = { open(item) },
                        onLongClick = { menu(item) },
                    ),
                contentAlignment = Alignment.BottomStart,
            ) {
                AsyncImage(url = item.thumbnail, modifier = Modifier.matchParentSize())
                Box(
                    Modifier.matchParentSize().background(
                        Brush.verticalGradient(
                            listOf(Color(0x10101115), Color(0x99101115), Color(0xF5101115)),
                        ),
                    ),
                )
                Column(Modifier.fillMaxWidth().padding(18.dp)) {
                    Text(label.uppercase(), color = secondaryInk, style = MaterialTheme.typography.bodySmall, letterSpacing = 1.sp)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        item.title,
                        color = Color.White,
                        style = MaterialTheme.typography.bodyLarge,
                        fontSize = 27.sp,
                        lineHeight = 32.sp,
                        letterSpacing = (-0.8).sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val artist = item.byline()
                    if (artist.isNotBlank()) {
                        Text(
                            artist,
                            Modifier.padding(top = 4.dp),
                            color = secondaryInk,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    val action =
                        when (item) {
                            is AlbumItem -> Res.string.view_album
                            is SongItem -> Res.string.play
                            else -> Res.string.see_all
                        }
                    Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(action), color = Color.White, style = MaterialTheme.typography.bodyMedium)
                        Icon(MetrolistIcons.Outlined.ChevronRight, null, Modifier.size(18.dp), tint = Color.White)
                    }
                }
            }
        }
        if (pages.size > 1) {
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.Center) {
                repeat(pages.size) {
                    val alpha = if (pager.currentPage == it) 1f else 0.3f
                    Spacer(Modifier.padding(horizontal = 4.dp).size(6.dp).background(scheme.onBackground.copy(alpha = alpha), CircleShape))
                }
            }
        }
    }
}

@Composable
private fun Heading(
    title: String,
    actions: @Composable () -> Unit = {},
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = gutter).padding(top = 16.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title,
            Modifier.weight(1f).semantics { heading() },
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.bodyLarge,
            fontSize = 21.sp,
            lineHeight = 27.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.45).sp,
        )
        actions()
    }
}

@Composable
private fun CardTitle(
    title: String,
    modifier: Modifier,
) {
    Text(
        title,
        modifier,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.1).sp,
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
internal fun SonoraRail(
    shelf: HomeShelf,
    open: (YTItem) -> Unit,
    menu: (YTItem) -> Unit,
    enabled: (YTItem) -> Boolean,
    openShelf: (HomeShelf) -> Unit,
    play: (List<SongItem>) -> Unit,
    shuffle: (List<SongItem>) -> Unit,
    playAlbum: (AlbumItem) -> Unit,
) {
    Column {
        Heading(shelf.title) {
            val random = shelf.headerAction == HomeShelfHeaderAction.SHUFFLE
            if (random || shelf.headerAction == HomeShelfHeaderAction.PLAY_ALL) {
                val songs =
                    remember(shelf.items, enabled) {
                        shelf.items.filterIsInstance<SongItem>().filter { !it.isUnavailable && enabled(it) }
                    }
                if (songs.isNotEmpty()) {
                    IconButton(onClick = { if (random) shuffle(songs) else play(songs) }) {
                        Icon(
                            if (random) MetrolistIcons.Outlined.Shuffle else MetrolistIcons.Filled.PlayArrow,
                            stringResource(if (random) Res.string.shuffle else Res.string.play),
                        )
                    }
                }
            }
            TextButton(onClick = { openShelf(shelf) }) {
                Text(
                    stringResource(Res.string.see_all),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        LazyRow(contentPadding = railInsets, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            items(count = minOf(12, shelf.items.size)) { index ->
                val card = shelf.items[index]
                val available = enabled(card) && !card.isUnavailable
                Column(
                    Modifier
                        .width(142.dp)
                        .alpha(if (available) 1f else 0.45f)
                        .combinedClickable(
                            enabled = available,
                            role = Role.Button,
                            onLongClickLabel = stringResource(Res.string.more_options),
                            onClick = { open(card) },
                            onLongClick = { menu(card) },
                        ),
                ) {
                    Box(Modifier.size(142.dp).clip(cardShape).background(MaterialTheme.colorScheme.surface)) {
                        AsyncImage(url = card.thumbnail, modifier = Modifier.matchParentSize())
                        if (card is AlbumItem) {
                            IconButton(
                                onClick = { playAlbum(card) },
                                modifier = Modifier.align(Alignment.BottomEnd),
                                enabled = available,
                            ) {
                                Icon(
                                    MetrolistIcons.Filled.PlayArrow,
                                    stringResource(Res.string.play),
                                    Modifier.background(Color.Black.copy(alpha = 0.6f), CircleShape).padding(6.dp),
                                    tint = Color.White,
                                )
                            }
                        }
                    }
                    CardTitle(card.title, Modifier.padding(top = 8.dp))
                    val subtitle = card.byline()
                    if (subtitle.isNotBlank()) {
                        Text(
                            subtitle,
                            Modifier.padding(top = 3.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SonoraMixes(
    mixes: List<PlaylistItem>,
    open: (YTItem) -> Unit,
    menu: (YTItem) -> Unit,
) {
    Column {
        Heading(stringResource(Res.string.home_quick_mixes))
        LazyRow(contentPadding = railInsets, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(mixes, key = { it.id }) { mix ->
                val shape = RoundedCornerShape(14.dp)
                Row(
                    Modifier
                        .width(185.dp)
                        .clip(shape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant, shape)
                        .combinedClickable(
                            role = Role.Button,
                            onLongClickLabel = stringResource(Res.string.more_options),
                            onClick = { open(mix) },
                            onLongClick = { menu(mix) },
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AsyncImage(url = mix.thumbnail, modifier = Modifier.size(74.dp))
                    CardTitle(mix.title, Modifier.padding(horizontal = 11.dp))
                }
            }
        }
    }
}

@Composable
internal fun SonoraArtists(
    artists: List<ArtistItem>,
    open: (String) -> Unit,
) {
    Column {
        Heading(stringResource(Res.string.artists))
        LazyRow(contentPadding = railInsets, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(artists, key = { it.id }) { artist ->
                Column(
                    Modifier.width(92.dp).combinedClickable(role = Role.Button, onClick = { open(artist.id) }),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    AsyncImage(url = artist.thumbnail, modifier = Modifier.size(88.dp), shape = CircleShape)
                    Text(
                        artist.title,
                        Modifier.padding(top = 8.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
