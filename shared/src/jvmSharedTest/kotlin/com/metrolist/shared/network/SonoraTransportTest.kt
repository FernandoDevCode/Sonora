package com.metrolist.shared.network

import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class SonoraTransportTest {
    @Test
    fun sharedClientStopsBlockedRequestsBeforeTransport() {
        val sent = mutableListOf<String>()
        val client =
            sharedOkHttpClient
                .newBuilder()
                .addInterceptor { chain ->
                    val request = chain.request()
                    sent += request.url.host
                    Response
                        .Builder()
                        .request(request)
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body("".toResponseBody())
                        .build()
                }.build()

        fun request(url: String) = client.newCall(Request.Builder().url(url).build()).execute().use { it.code }
        assertFailsWith<IOException> { request("https://metroserverx.meowery.eu/ws") }
        assertFailsWith<IOException> { request("https://github.com/MetrolistGroup/faraday/releases/download/tag/config.json") }
        assertEquals(200, request("https://music.youtube.com/"))
        assertEquals(listOf("music.youtube.com"), sent)
    }
}
