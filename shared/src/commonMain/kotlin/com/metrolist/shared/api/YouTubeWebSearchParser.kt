package com.metrolist.shared.api

import com.metrolist.shared.model.ArtistTiny
import com.metrolist.shared.model.MUSIC_VIDEO_TYPE_LIVE
import com.metrolist.shared.model.MUSIC_VIDEO_TYPE_VIDEO
import com.metrolist.shared.model.SongCatalog
import com.metrolist.shared.model.SongItem
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

private fun JsonElement?.at(vararg keys: String): JsonElement? =
    keys.fold(this) { node: JsonElement?, key -> (node as? JsonObject)?.get(key) }

private val JsonElement?.value: String? get() = (this as? JsonPrimitive)?.contentOrNull?.takeIf(String::isNotBlank)
private val JsonElement?.array: List<JsonElement> get() = (this as? JsonArray).orEmpty()

private fun JsonElement?.label(): String? =
    at("simpleText").value ?: at("runs")
        .array
        .joinToString("") { it.at("text").value.orEmpty() }
        .trim()
        .takeIf(String::isNotEmpty)

private val videoIdPattern = Regex("[a-zA-Z0-9_-]{11}")

private fun webVideo(node: JsonElement): SongItem? {
    val id = node.at("videoId").value?.takeIf(videoIdPattern::matches) ?: return null
    val title = node.at("title").label() ?: return null
    if (node.at("isPlayable").value == "false" || node.at("unplayableText") != null || node.at("upcomingEventData") != null) return null
    val owner = node.at("ownerText") ?: node.at("longBylineText") ?: node.at("shortBylineText")
    val channelId =
        owner
            .at("runs")
            .array
            .firstOrNull()
            .at("navigationEndpoint", "browseEndpoint", "browseId")
            .value
    val live =
        node.at("badges").array.any { it.at("metadataBadgeRenderer", "style").value == "BADGE_STYLE_TYPE_LIVE_NOW" } ||
            node.at("thumbnailOverlays").array.any { it.at("thumbnailOverlayTimeStatusRenderer", "style").value == "LIVE" }
    val duration = node.at("lengthText").label()?.let(::durationSeconds)
    return SongItem(
        duration = duration.takeUnless { live },
        id = id,
        title = title,
        artists = listOfNotNull(owner.label()?.let { ArtistTiny(channelId, it) }),
        album = null,
        thumbnail =
            node
                .at("thumbnail", "thumbnails")
                .array
                .lastOrNull()
                .at("url")
                .value ?: "https://i.ytimg.com/vi/$id/hqdefault.jpg",
        musicVideoType = if (live) MUSIC_VIDEO_TYPE_LIVE else MUSIC_VIDEO_TYPE_VIDEO,
        catalog = SongCatalog.YOUTUBE,
    )
}

private fun durationSeconds(text: String): Long? {
    val parts = text.split(':')
    if (parts.size !in 2..3) return null
    return parts.foldIndexed(0L) { index, sum, part ->
        val number = part.toIntOrNull() ?: return null
        if (number < 0 || (index > 0 && number > 59)) return null
        sum * 60 + number
    }
}

internal fun parseWebPage(
    body: String,
    continuation: Boolean,
): WebPage {
    val root = Json.parseToJsonElement(body)
    val items =
        if (continuation) {
            (root.at("onResponseReceivedCommands").array + root.at("onResponseReceivedActions").array)
                .firstNotNullOfOrNull { it.at("appendContinuationItemsAction", "continuationItems") }
        } else {
            root.at("contents", "twoColumnSearchResultsRenderer", "primaryContents", "sectionListRenderer", "contents")
        }
    require(items is JsonArray)
    val rows = items.flatMap { it.at("itemSectionRenderer", "contents").array + it }
    val renderers = rows.mapNotNull { it.at("videoRenderer") }
    val videos = renderers.mapNotNull(::webVideo).distinctBy(SongItem::id)
    val next = rows.firstNotNullOfOrNull { it.at("continuationItemRenderer", "continuationEndpoint", "continuationCommand", "token").value }
    require(
        items.isEmpty() || renderers.isNotEmpty() ||
            rows.any { it.at("messageRenderer") != null || it.at("backgroundPromoRenderer") != null },
    )
    require(
        renderers.isEmpty() || renderers.any { it.at("videoId").value?.matches(videoIdPattern) == true && it.at("title").label() != null },
    )
    return WebPage(videos, next, root.at("responseContext", "visitorData").value)
}
