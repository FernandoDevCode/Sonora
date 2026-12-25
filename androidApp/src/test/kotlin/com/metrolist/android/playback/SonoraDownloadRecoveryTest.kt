package com.metrolist.android.playback

import com.metrolist.shared.model.SongCatalog
import com.metrolist.shared.model.SongItem
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.IOException

class SonoraDownloadRecoveryTest {
    private val clip = SongItem("clip", "Speech", null, emptyList(), null, catalog = SongCatalog.YOUTUBE)

    @Test
    fun lowSpaceStopsBeforeUsingReserveAndAllowsRetry() {
        var available = 111L
        val budget = DownloadSpaceBudget(100L) { available }
        budget.beforeWrite(10)
        available = 101L
        val error = assertThrows(InsufficientAudioStorageException::class.java) { budget.beforeWrite(1) }
        assertEquals(DownloadFailureCode.STORAGE_FULL, downloadFailureCode(IOException(error)))
        available = 110L
        budget.beforeWrite(9)
    }

    @Test
    fun retryAndResumeKeepCatalogAndOwnersWithoutStaleProgress() {
        val failed =
            DownloadRequest(
                song = clip,
                enqueuedAt = 1L,
                state = DownloadQueueState.FAILED,
                downloadedBytes = 123,
                totalBytes = 456,
                lastError = "NETWORK",
                playlistIds = setOf("playlist"),
            )
        val other = failed.copy(song = clip.copy(id = "other"))
        val retried = retryDownloadQueue(listOf(failed, other), clip.id)
        assertEquals(other, retried.last())
        val paused = changeDownloadQueueState(retried, clip.id, DownloadQueueState.PAUSED)
        assertFalse(paused.first().state.isRunnable)
        val resumed = changeDownloadQueueState(paused, clip.id, DownloadQueueState.QUEUED).first()
        assertEquals(clip, resumed.song)
        assertEquals(failed.playlistIds, resumed.playlistIds)
        assertEquals(0L, resumed.downloadedBytes)
        assertNull(resumed.totalBytes)
        assertNull(resumed.lastError)
    }

    @Test
    fun transferFailureRefreshesResourceAndCancellationStopsRetries() =
        runTest {
            val attempts = mutableListOf<Boolean>()
            downloadWithResourceRefresh(resolve = {
                attempts.add(it)
                it
            }) { refreshed ->
                if (!refreshed) throw DownloadTransferException(IOException("interrupted"))
            }
            assertEquals(listOf(false, true), attempts)
            var calls = 0
            val failed =
                runCatching {
                    downloadWithResourceRefresh(resolve = { ++calls }, isCancelled = { true }) {
                        throw DownloadTransferException(IOException("stopped"))
                    }
                }.exceptionOrNull()
            assertEquals(DownloadTransferException::class, failed!!::class)
            assertEquals(1, calls)
        }
}
