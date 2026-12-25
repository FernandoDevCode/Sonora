package com.metrolist.shared.network

import com.metrolist.shared.discord.DiscordDefaults
import com.metrolist.shared.listentogether.network.isAllowedListenTogetherServerUrl
import com.metrolist.shared.listentogether.parseListenTogetherInvitation
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.update.LATEST_RELEASE_URL
import com.metrolist.shared.utils.ShareUrls
import com.metrolist.shared.utils.isCrashReportingAvailable
import com.metrolist.shared.youtube.playback.MetrolistPlayerConfigRepository
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SonoraNetworkPolicyTest {
    @Test
    fun rejectsUpstreamDestinationsWithoutBlockingIndependentProviders() {
        for (host in listOf("METROLIST.CC.", "foo.metrolist.cc", "metroserverx.meowery.eu", "o1.ingest.de.sentry.io")) {
            assertTrue(isSonoraDestinationBlocked(host), host)
        }
        assertTrue(isSonoraDestinationBlocked("api.github.com", "/repos/MetrolistGroup/Metrolist/releases"))
        assertTrue(isSonoraDestinationBlocked("raw.githubusercontent.com", "/%4DetrolistGroup/faraday/main"))
        assertFalse(isSonoraDestinationBlocked("github.com", "/FernandoDevCode/Sonora"))
        assertFalse(isSonoraDestinationBlocked("music.youtube.com", "/MetrolistGroup"))
        assertFalse(isSonoraDestinationBlocked("notmetrolist.cc"))
    }

    @Test
    fun blocksRequestsAndRedirectsBeforeSending() =
        runTest {
            val sent = mutableListOf<String>()
            val engine =
                MockEngine { request ->
                    sent += request.url.host
                    respond("", HttpStatusCode.Found, headersOf(HttpHeaders.Location, "https://metrolist.cc/"))
                }
            val client = HttpClient(engine) { install(SonoraNetworkPolicy) }
            try {
                assertFailsWith<IOException> { client.get("https://api.github.com/repos/MetrolistGroup/Metrolist") }
                assertFailsWith<IOException> { client.get("https://example.org/") }
                assertEquals(listOf("example.org"), sent)
            } finally {
                client.close()
                engine.close()
            }
        }

    @Test
    fun invitationsStayLocalAndRestoredServersAreChecked() {
        assertEquals("", Settings.DEFAULT_LISTEN_TOGETHER_SERVER_URL)
        assertEquals("sonora://listen-together/ROOM1234", ShareUrls.party("ROOM1234"))
        assertEquals("ROOM1234", parseListenTogetherInvitation(ShareUrls.party("ROOM1234")))
        assertFalse(isAllowedListenTogetherServerUrl("wss://METROSERVERX.Meowery.eu.:443/ws"))
        assertFalse(isAllowedListenTogetherServerUrl("wss://example.org@metrolist.cc/ws"))
        assertTrue(isAllowedListenTogetherServerUrl("wss://example.org/ws"))
        assertTrue(isAllowedListenTogetherServerUrl("ws://127.0.0.1:8888/ws"))
    }

    @Test
    fun inheritedIntegrationsCannotBeReenabledByPreferences() {
        assertFalse(isCrashReportingAvailable())
        assertFalse(DiscordDefaults.available)
        assertTrue(LATEST_RELEASE_URL.isEmpty())
        with(MetrolistPlayerConfigRepository) {
            assertFalse(enabled)
            assertTrue(sourceUrl.isEmpty() && defaultSourceUrl.isEmpty())
            cachedJson = "obsolete"
            cachedEtag = "etag"
            cachedSourceUrl = "old"
            cachedAtMs = 123
            assertTrue(cachedJson.isEmpty() && cachedEtag.isEmpty() && cachedSourceUrl.isEmpty())
            assertEquals(0L, cachedAtMs)
        }
    }
}
