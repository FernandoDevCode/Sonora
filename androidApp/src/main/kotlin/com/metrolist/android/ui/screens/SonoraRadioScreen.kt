package com.metrolist.android.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metrolist.android.LocalMiniPlayerBottomInset
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.radio
import com.metrolist.shared.generated.resources.radio_choose_seed
import com.metrolist.shared.generated.resources.radio_seed_empty
import com.metrolist.shared.generated.resources.search
import com.metrolist.shared.generated.resources.start_radio
import com.metrolist.shared.model.previewThumbnailUrl
import com.metrolist.shared.settings.BlockedContent
import com.metrolist.shared.settings.displayNames
import com.metrolist.shared.state.SongLikeState
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.icons.MetrolistIcons
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SonoraRadioScreen(onSearch: () -> Unit) {
    val player = LocalPlayerConnection.current
    val current = player?.currentSong?.collectAsState()?.value
    val likes by SongLikeState.likedSongsFlow.collectAsState()
    val seeds =
        BlockedContent
            .filterSongs(listOfNotNull(current) + likes)
            .filterNot { it.isUnavailable }
            .distinctBy { it.id }
    val action = stringResource(Res.string.start_radio)
    LazyColumn(
        modifier = Modifier.statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 18.dp, bottom = LocalMiniPlayerBottomInset.current + 16.dp),
    ) {
        item {
            Text(stringResource(Res.string.radio), style = MaterialTheme.typography.headlineLarge)
            Text(
                stringResource(if (seeds.isEmpty()) Res.string.radio_seed_empty else Res.string.radio_choose_seed),
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (seeds.isEmpty()) {
            item { TextButton(onClick = onSearch) { Text(stringResource(Res.string.search)) } }
        }
        items(seeds, key = { it.id }) { song ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable(enabled = player != null, onClickLabel = action) { player?.startRadio(song) }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AsyncImage(url = song.previewThumbnailUrl, modifier = Modifier.size(52.dp), shape = RoundedCornerShape(8.dp))
                Column(Modifier.weight(1f)) {
                    Text(song.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        song.artists.displayNames(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(MetrolistIcons.Outlined.Radio, contentDescription = null)
            }
        }
    }
}
