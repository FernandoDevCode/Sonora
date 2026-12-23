package com.metrolist.shared.api

import com.metrolist.innertubex.InnerTube
import com.metrolist.innertubex.models.YouTubeClient
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.network.createHttpClient
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal data class WebPage(
    val videos: List<SongItem>,
    val continuation: String?,
    val visitor: String?,
)

internal interface WebSearchSession {
    suspend fun search(
        query: String,
        token: String?,
    ): WebPage

    fun close()
}

internal class YouTubeWebSearchOperations : WebSearchSession {
    private val http = createHttpClient()
    private val tube = InnerTube(http)

    override suspend fun search(
        query: String,
        token: String?,
    ): WebPage =
        withContext(Dispatchers.Default) {
            val response =
                tube.search(
                    YouTubeClient.WEB,
                    query = query.takeIf { token == null },
                    params = "EgIQAQ%3D%3D".takeIf { token == null },
                    continuation = token,
                    setLogin = false,
                )
            check(response.status.value in 200..299)
            val page = parseWebPage(response.bodyAsText(), token != null)
            page.visitor?.let { tube.visitorData = it }
            page
        }

    override fun close() {
        tube.close()
        http.close()
    }
}
