package com.metrolist.android.backup

import com.metrolist.shared.backup.ForeignArtist
import com.metrolist.shared.backup.ForeignLibrary
import com.metrolist.shared.backup.ForeignLibraryFamily
import com.metrolist.shared.backup.ForeignPlaylist
import com.metrolist.shared.backup.ForeignSong
import com.metrolist.shared.model.SongCatalog
import com.metrolist.shared.network.sharedOkHttpClient
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.Request
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.util.concurrent.TimeUnit
import java.util.zip.GZIPInputStream
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import kotlin.io.encoding.Base64

// N-Stop v252, PrivateSyncCrypto v1. The repository ID is stable across renames.
// Only this public GET leaves the phone. Neither a linking code nor a GitHub token is sent.
internal object SonoraLibrary {
    private const val URL = "https://api.github.com/repositories/1420013032/contents/library.enc?ref=sonora-sync"
    private const val DOMAIN = "sonora-library-v1|fernandodevcode/n-stop|sonora-sync"
    private const val LIMIT = 8 * 1024 * 1024
    private val json = Json { ignoreUnknownKeys = true }

    fun receive(
        code: String,
        fetch: () -> ByteArray = ::download,
    ): SonoraImport {
        val key = parseKey(code)
        try {
            val bytes = fetch()
            require(bytes.size in 32..LIMIT && bytes.take(4) == listOf<Byte>(83, 78, 82, 1))
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(128, bytes.copyOfRange(4, 16)))
            cipher.updateAAD(DOMAIN.encodeToByteArray())
            val compressed = cipher.doFinal(bytes, 16, bytes.size - 16)
            val plain = GZIPInputStream(ByteArrayInputStream(compressed)).use { it.bounded(32 * 1024 * 1024) }
            return json.decodeFromString<Snapshot>(plain.decodeToString(throwOnInvalidSequence = true)).plan()
        } finally {
            key.fill(0)
        }
    }

    private fun parseKey(code: String): ByteArray {
        val trimmed = code.trim()
        require(Regex("""SONORA1\.[A-Za-z0-9_-]{43}=?""").matches(trimmed))
        val encoded = trimmed.substringAfter('.').trimEnd('=')
        val codec = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT)
        return codec.decode(encoded).also { require(it.size == 32 && codec.encode(it) == encoded) }
    }

    private fun download(): ByteArray {
        val request =
            Request
                .Builder()
                .url(URL)
                .header("Accept", "application/vnd.github.raw+json")
                .header("Cache-Control", "no-cache")
                .build()
        val client =
            sharedOkHttpClient
                .newBuilder()
                .followRedirects(false)
                .followSslRedirects(false)
                .callTimeout(60, TimeUnit.SECONDS)
                .build()
        return client.newCall(request).execute().use { response ->
            if (response.code != 200) throw IOException("Sonora library unavailable")
            require(response.body.contentLength() <= LIMIT)
            response.body.byteStream().use { it.bounded(LIMIT) }
        }
    }

    private fun InputStream.bounded(limit: Int): ByteArray {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(8192)
        while (true) {
            val n = read(buf)
            if (n < 0) return out.toByteArray()
            require(n <= limit - out.size())
            out.write(buf, 0, n)
        }
    }
}

internal class SonoraImport(
    val library: ForeignLibrary,
    val skipped: Int,
)

@Serializable
private class Track(
    val id: Long,
    val title: String,
    val artist: String,
    val durationMs: Long = 0,
    val youtubeId: String? = null,
    val likedAt: Long? = null,
    val artUrl: String? = null,
    val explicit: Boolean? = null,
)

@Serializable
private class Playlist(
    val sourceId: String,
    val name: String,
    val type: String,
    val members: List<Member>,
)

@Serializable
private class Member(
    val track: Long,
    val positions: List<Int>,
    val addedAt: Long = 0,
)

@Serializable
private class Snapshot(
    val version: Int = 1,
    val tracks: List<Track>,
    val playlists: List<Playlist>,
    val omitted: Int = 0,
) {
    fun plan(): SonoraImport {
        require(version == 1 && tracks.size <= 100_000 && playlists.size <= 10_000 && omitted in 0..Int.MAX_VALUE - tracks.size)
        val byId = tracks.associateBy { it.id }
        require(byId.size == tracks.size && playlists.distinctBy { it.sourceId }.size == playlists.size)
        val likes = mutableMapOf<Long, Long>()
        val ids = hashSetOf<String>()
        val videoId = Regex("[A-Za-z0-9_-]{11}")
        tracks.forEach { track ->
            require(track.id > 0 && track.title.isNotBlank() && track.title.length <= 4096 && track.artist.length <= 4096)
            track.youtubeId?.let { require(videoId.matches(it) && ids.add(it)) }
            track.likedAt?.let {
                require(it >= 0)
                likes[track.id] = it
            }
        }
        var count = 0
        val lists =
            playlists.mapNotNull { playlist ->
                require(playlist.type in setOf("CUSTOM", "LIKED_SONGS"))
                require(playlist.sourceId.isNotBlank() && playlist.sourceId.length <= 512 && playlist.name.length <= 4096)
                val entries = sortedMapOf<Int, String?>()
                for (member in playlist.members) {
                    val track = byId.getValue(member.track)
                    require(member.positions.isNotEmpty() && member.addedAt >= 0)
                    for (position in member.positions) {
                        require(++count <= 300_000 && position in 0..1_000_000 && position !in entries)
                        entries[position] = track.youtubeId
                    }
                    if (playlist.type == "LIKED_SONGS") likes.putIfAbsent(track.id, member.addedAt)
                }
                if (playlist.type == "LIKED_SONGS") return@mapNotNull null
                val members = entries.values.filterNotNull()
                if (members.isEmpty() && entries.isNotEmpty()) return@mapNotNull null
                ForeignPlaylist(
                    name = playlist.name.ifBlank { playlist.sourceId },
                    browseId = null,
                    songIds = members,
                    localCopy = true,
                    sourceLocalId = playlist.sourceId,
                )
            }
        val wanted = lists.flatMapTo(hashSetOf()) { it.songIds }
        val songs =
            tracks.mapNotNull { t ->
                val id = t.youtubeId ?: return@mapNotNull null
                if (t.id !in likes && id !in wanted) return@mapNotNull null
                ForeignSong(
                    id = id,
                    title = t.title,
                    artists = listOfNotNull(t.artist.takeIf(String::isNotBlank)?.let { ForeignArtist(null, it) }),
                    durationSeconds = (t.durationMs / 1000).takeIf { it in 1..Int.MAX_VALUE.toLong() }?.toInt(),
                    thumbnailUrl =
                        t.artUrl?.takeIf { it.startsWith("https://i.ytimg.com/") || it.startsWith("https://lh3.googleusercontent.com/") }
                            ?: "https://i.ytimg.com/vi/$id/hqdefault.jpg",
                    explicit = t.explicit == true,
                    liked = t.id in likes,
                    likedAt = likes[t.id],
                    catalog = SongCatalog.YOUTUBE,
                )
            }
        return SonoraImport(
            ForeignLibrary(
                ForeignLibraryFamily.SONORA,
                songs,
                lists,
                emptyList(),
                emptyList(),
                emptyList(),
                profileId = "1420013032/sonora-sync",
            ),
            omitted + tracks.count { it.youtubeId == null },
        )
    }
}
