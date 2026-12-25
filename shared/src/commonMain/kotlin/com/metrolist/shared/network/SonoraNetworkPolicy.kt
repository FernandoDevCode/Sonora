package com.metrolist.shared.network

import io.ktor.client.plugins.api.SendingRequest
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.http.decodeURLPart
import io.ktor.http.encodedPath
import kotlinx.io.IOException

// Match DNS labels, not substrings in unrelated hosts, media titles or query parameters.
private val blockedDomains = listOf("metrolist.cc", "meowery.eu", "sentry.io", "metrolistgroup.github.io")
private val githubDomains = listOf("github.com", "githubusercontent.com", "github.io", "jsdelivr.net")

fun isSonoraDestinationBlocked(
    host: String,
    path: String = "",
): Boolean {
    val name = host.lowercase().trimEnd('.')

    fun matches(domain: String) = name == domain || name.endsWith(".$domain")
    if (blockedDomains.any(::matches)) return true
    if (!githubDomains.any(::matches)) return false
    val segments = runCatching { path.decodeURLPart() }.getOrElse { return true }.split('/', '\\')
    return segments.any { it.equals("MetrolistGroup", ignoreCase = true) }
}

// Includes Ktor retries and redirects, and transports that do not use OkHttp (CIO and Darwin).
val SonoraNetworkPolicy =
    createClientPlugin("SonoraNetworkPolicy") {
        on(SendingRequest) { request, _ ->
            val target = request.url
            if (isSonoraDestinationBlocked(target.host, target.encodedPath)) {
                throw IOException("Destination disabled in Sonora")
            }
        }
    }
