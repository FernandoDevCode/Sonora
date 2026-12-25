package com.metrolist.shared.viewmodels

import com.metrolist.shared.api.WebPage
import com.metrolist.shared.api.WebSearchSession
import com.metrolist.shared.api.parseWebPage
import com.metrolist.shared.model.MUSIC_VIDEO_TYPE_VIDEO
import com.metrolist.shared.model.SongCatalog
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.canSwitchToAudioTrack
import com.metrolist.shared.model.isLive
import com.metrolist.shared.model.isVideoSong
import com.metrolist.shared.playback.MusicQueueSnapshot
import com.metrolist.shared.playback.StoredQueueSnapshotSerializer
import com.metrolist.shared.state.reconcileLikedSongsAfterRefresh
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SonoraCatalogTest {
    private val video =
        SongItem("vH0vDqEEBSY", "Mars", null, emptyList(), null, musicVideoType = MUSIC_VIDEO_TYPE_VIDEO, catalog = SongCatalog.YOUTUBE)
    private val music = video.copy(catalog = SongCatalog.YT_MUSIC)

    private fun firstPage(rows: String) =
        """{"contents":{"twoColumnSearchResultsRenderer":{"primaryContents":{"sectionListRenderer":{"contents":[
            {"itemSectionRenderer":{"contents":[$rows]}},
            {"continuationItemRenderer":{"continuationEndpoint":{"continuationCommand":{"token":"next"}}}}
        ]}}}}}"""

    @Test
    fun parsesOnlyPlayableVideosAndKeepsOptionalFieldsOptional() {
        val row =
            """{"videoRenderer":{"videoId":"vH0vDqEEBSY","title":{"runs":[{"text":"Mars"}]},
               "ownerText":{"runs":[{"text":"NASA"}]},"lengthText":{"simpleText":"51:19"}}}"""
        val ad = """{"adSlotRenderer":{}}"""
        val blocked = """{"videoRenderer":{"videoId":"hrjrRpFgRIg","isPlayable":false,"title":{"simpleText":"Unavailable"}}}"""
        val page = parseWebPage(firstPage("$ad,$row,$blocked,$row"), false)
        val song = page.videos.single()
        assertEquals(video.id, song.id)
        assertEquals("NASA", song.artists.single().name)
        assertEquals(3079L, song.duration)
        assertTrue(song.requiresExactVideo)
        assertEquals("next", page.continuation)
        val live =
            """{"onResponseReceivedCommands":[{"appendContinuationItemsAction":{"continuationItems":[
                {"videoRenderer":{"videoId":"hrjrRpFgRIg","title":{"simpleText":"Live"},
                "badges":[{"metadataBadgeRenderer":{"style":"BADGE_STYLE_TYPE_LIVE_NOW"}}]}}
            ]}}]}"""
        assertTrue(parseWebPage(live, true).videos.single().isLive)
    }

    @Test
    fun distinguishesEmptyFromUnknownResponse() {
        assertTrue(parseWebPage(firstPage("""{"messageRenderer":{}}"""), false).videos.isEmpty())
        assertFailsWith<IllegalArgumentException> { parseWebPage(firstPage("""{"newRenderer":{}}"""), false) }
        assertFailsWith<IllegalArgumentException> { parseWebPage("{}", true) }
    }

    @Test
    fun collisionsSurviveSerializationAndRemoteRefresh() {
        assertTrue(video.isVideoSong)
        assertFalse(video.canSwitchToAudioTrack)
        assertTrue(music.canSwitchToAudioTrack)
        val legacy = Json.encodeToString(video.copy(catalog = null))
        assertNull(Json.decodeFromString<SongItem>(legacy).catalog)
        val saved = Json.decodeFromString<List<SongItem>>(Json.encodeToString(listOf(video)))
        val remote = listOf(music.copy(catalog = null, title = "Updated"))
        for (ordered in listOf(true, false)) {
            assertEquals(saved, reconcileLikedSongsAfterRefresh(saved, saved, remote, ordered))
            assertEquals(SongCatalog.YT_MUSIC, reconcileLikedSongsAfterRefresh(saved, listOf(music), remote, ordered).single().catalog)
        }
        val songs = listOf(video, music, video)
        val queue = MusicQueueSnapshot(songs, songs, 1, false, listOf(0, 1, 2))
        val encoded = Json.encodeToString(StoredQueueSnapshotSerializer, queue)
        val restored = Json.decodeFromString(StoredQueueSnapshotSerializer, encoded)
        assertEquals(songs, restored.displayedItems)
        assertEquals(1, restored.currentIndex)
    }

    @Test
    fun timeoutAndChipSwitchLeaveWebSearchRetryable() =
        runTest {
            var state = WebResults()
            var attempts = 0
            val controller =
                WebSearchController(this, {
                    object : WebSearchSession {
                        override suspend fun search(
                            query: String,
                            token: String?,
                        ): WebPage {
                            if (++attempts < 3) awaitCancellation()
                            return WebPage(listOf(video, video), null, null)
                        }

                        override fun close() = Unit
                    }
                }) { state = it }
            controller.show("Mars")
            testScheduler.runCurrent()
            controller.pause()
            assertFalse(state.loading)
            assertFalse(state.failed)
            controller.show("Mars")
            testScheduler.advanceUntilIdle()
            assertTrue(state.failed)
            assertFalse(state.loading)
            controller.request()
            testScheduler.advanceUntilIdle()
            assertEquals(WebResults(songs = listOf(video)), state)
            controller.reset()
        }

    @Test
    fun staleCompletionCannotOverwriteNewQueryAndRetryStopsCycles() =
        runTest {
            val started = CompletableDeferred<Unit>()
            val late = CompletableDeferred<Unit>()
            var state = WebResults()
            var fail = true
            var closed = 0
            val controller =
                WebSearchController(this, {
                    object : WebSearchSession {
                        override suspend fun search(
                            query: String,
                            token: String?,
                        ): WebPage {
                            if (query == "old") {
                                started.complete(Unit)
                                withContext(NonCancellable) { late.await() }
                                return WebPage(listOf(music), null, null)
                            }
                            if (token != null && fail) {
                                fail = false
                                error("offline")
                            }
                            return WebPage(listOf(video), "repeat", null)
                        }

                        override fun close() {
                            closed++
                        }
                    }
                }) { state = it }
            controller.show("old")
            started.await()
            controller.show("new")
            late.complete(Unit)
            testScheduler.runCurrent()
            assertEquals(listOf(video), state.songs)
            assertTrue(state.hasMore)
            controller.request()
            testScheduler.runCurrent()
            assertTrue(state.failed)
            assertEquals(listOf(video), state.songs)
            controller.request()
            testScheduler.runCurrent()
            assertFalse(state.failed)
            assertFalse(state.hasMore)
            controller.reset()
            assertEquals(2, closed)
        }
}
