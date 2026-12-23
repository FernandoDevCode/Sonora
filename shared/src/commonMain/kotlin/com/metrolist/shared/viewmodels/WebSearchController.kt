package com.metrolist.shared.viewmodels

import com.metrolist.shared.api.WebSearchSession
import com.metrolist.shared.api.YouTubeWebSearchOperations
import com.metrolist.shared.model.SongItem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

data class WebResults(
    val songs: List<SongItem> = emptyList(),
    val loading: Boolean = false,
    val failed: Boolean = false,
    val hasMore: Boolean = false,
)

// Confined to the view-model scope. Continuations and visitor data never enter UI state.
internal class WebSearchController(
    private val scope: CoroutineScope,
    private val open: () -> WebSearchSession = ::YouTubeWebSearchOperations,
    private val publish: (WebResults) -> Unit,
) {
    private var session: WebSearchSession? = null
    private var job: Job? = null
    private var query = ""
    private var token: String? = null
    private val consumed = mutableSetOf<String>()
    private var results = WebResults()
    private var loaded = false

    fun reset() {
        job?.cancel()
        session?.close()
        session = null
        token = null
        consumed.clear()
        query = ""
        loaded = false
        update(WebResults())
    }

    fun refreshFilters() = publish(results)

    fun pause() {
        job?.cancel()
        update(results.copy(loading = false))
    }

    fun show(text: String) {
        if (query != text) reset()
        query = text
        if (!loaded && !results.failed) request()
    }

    fun request() {
        if (results.loading || query.isBlank() || (loaded && token == null)) return
        val next = token
        val text = query
        update(results.copy(loading = true, failed = false))
        job =
            scope.launch {
                try {
                    val client = session ?: open().also { session = it }
                    val page = withTimeoutOrNull(20_000) { client.search(text, next) } ?: error("Search timeout")
                    if (!isActive || session !== client) return@launch
                    next?.let(consumed::add)
                    token = page.continuation?.takeUnless(consumed::contains)
                    loaded = true
                    val songs = (results.songs + page.videos).distinctBy(SongItem::id)
                    update(WebResults(songs = songs, hasMore = token != null))
                } catch (e: CancellationException) {
                    if (isActive) update(results.copy(loading = false, failed = true)) else throw e
                } catch (_: Exception) {
                    if (isActive) update(results.copy(loading = false, failed = true))
                }
            }
    }

    private fun update(state: WebResults) {
        results = state
        publish(state)
    }
}
