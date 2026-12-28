package com.netonstream.privchat.ui.pages

import com.netonstream.privchat.sdk.dto.MessageEntry
import com.netonstream.privchat.sdk.dto.MessagesAroundPage
import com.netonstream.privchat.ui.PrivChat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal data class ChatTimelineWindow(
    val rows: List<MessageEntry>,
    val anchor: MessageEntry,
    val next: ULong?,
)

// Around hydrates the local store. Never use the newest cached row as a continuation:
// a search hit and the live tail may have several missing pages between them.
internal suspend fun loadChatTimelineWindow(channel: ULong, type: Int, id: ULong): ChatTimelineWindow? {
    if (!PrivChat.isInitialized) return null
    val client = PrivChat.client
    val user = PrivChat.currentUserId.value
    val result = withContext(Dispatchers.Default) {
        val page = client.getMessagesAround(channel, type, id, 25u, 25u).getOrNull()
            ?: return@withContext null
        val local = client.getLocalMessagesAround(channel, type, id).getOrNull() ?: return@withContext null
        resolveChatWindow(channel, id, page, local)
    }
    return result.takeIf { PrivChat.isInitialized && PrivChat.client === client && PrivChat.currentUserId.value == user }
}

internal fun resolveChatWindow(
    channel: ULong,
    id: ULong,
    page: MessagesAroundPage,
    local: List<MessageEntry>,
): ChatTimelineWindow? {
    if (page.anchor.channelId != channel || page.anchor.messageId != id || page.anchor.revoked) return null
    val rows = local.filter { it.channelId == channel }
    val anchor = rows.firstOrNull { it.serverMessageId == id && !it.isRevoked } ?: return null
    val after = page.afterMessages.filter { it.channelId == channel && it.messageId != id }
        .map { it.messageId }.toSet()
    val next = if (page.hasMoreAfter) {
        rows.dropWhile { it.id != anchor.id }.lastOrNull { it.serverMessageId in after }?.serverMessageId
            ?: return null
    } else null
    return ChatTimelineWindow(rows, anchor, next)
}
