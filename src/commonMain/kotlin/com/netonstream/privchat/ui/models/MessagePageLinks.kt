package com.netonstream.privchat.ui.models

import com.netonstream.privchat.sdk.dto.MessageEntry
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * A page link the server attached to a message (privchat-protocol `MessageLink`, found at
 * `metadata.links` in the message extra):
 * [text] is shown underlined where it appears in the message, and tapping it opens the page named by
 * [route] with [params]. Which pages exist is the host app's business; this layer only shows and reports.
 */
data class MessagePageLink(val text: String, val route: String, val params: Map<String, String>)

fun MessageEntry.pageLinks(): List<MessagePageLink> = messagePageLinks(extra)

fun messagePageLinks(extra: String?): List<MessagePageLink> {
    if (extra.isNullOrBlank() || !extra.contains("\"links\"")) return emptyList()
    val root = runCatching { Json.parseToJsonElement(extra) }.getOrNull() as? JsonObject ?: return emptyList()
    val links = (root["links"] ?: (root["metadata"] as? JsonObject)?.get("links")) as? JsonArray ?: return emptyList()
    return links.mapNotNull { element ->
        val link = element as? JsonObject ?: return@mapNotNull null
        fun string(value: Any?) = (value as? JsonPrimitive)?.takeIf { it.isString }?.content
        val text = string(link["text"])?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
        val route = string(link["route"])?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
        val params = (link["params"] as? JsonObject)?.mapNotNull { (key, value) -> string(value)?.let { key to it } }?.toMap()
        MessagePageLink(text, route, params ?: emptyMap())
    }
}

/** Where each link sits in [text]: its first occurrence not overlapping an earlier link, as UTF-16 [start, end). */
internal fun pageLinkRanges(text: String, links: List<MessagePageLink>): List<Pair<IntRange, MessagePageLink>> {
    val taken = mutableListOf<IntRange>()
    fun free(range: IntRange) = taken.none { it.first <= range.last && range.first <= it.last }
    return links.mapNotNull { link ->
        generateSequence(text.indexOf(link.text)) { text.indexOf(link.text, it + 1).takeIf { next -> next >= 0 } }
            .takeWhile { it >= 0 }
            .map { it until it + link.text.length }
            .firstOrNull(::free)
            ?.also { taken += it }
            ?.let { it to link }
    }.sortedBy { it.first.first }
}

/** The ordinary text body remains the only fallback, including for future report versions. */
internal data class TaskReport(val label: String, val space: String, val summary: String, val at: Long)

internal fun MessagePageLink.taskReport(): TaskReport? {
    if (route != "workspace.task" || params["subtype"] != "workspace.report.v1" ||
        text.isBlank() || text.length > 200) return null
    for (key in listOf("workspace_id","work_item_id","recipient_id")) {
        val id = params[key]?.toLongOrNull() ?: return null
        if (id <= 0 || id.toString() != params[key]) return null
    }
    val label = when (params["stage"]) {
        "blocked" -> "需要处理"
        "review" -> "评审通过 · 待验收"
        "done" -> "已完成"
        "result" -> "已结束"
        "progress" -> "任务进展"
        "proposal" -> "补充要求 · 待确认"
        else -> return null
    }
    val at = params["observed_at"]?.toLongOrNull()?.takeIf { it in 1..253402300799999L } ?: return null
    val space = params["space"]?.takeIf { it.isNotBlank() && it.length <= 100 } ?: return null
    val summary = params["summary"]?.takeIf { it.isNotBlank() && it.length <= 128 } ?: return null
    return TaskReport(label,space,summary,at)
}
