package com.netonstream.privchat.ui.pages

import com.netonstream.privchat.sdk.dto.AroundContextEntry
import com.netonstream.privchat.sdk.dto.MessageEntry
import com.netonstream.privchat.sdk.dto.MessageStatus
import com.netonstream.privchat.sdk.dto.MessagesAroundPage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ChatTimelineTest {
    private fun entry(id: ULong) = AroundContextEntry(id, 7uL, 2uL, "text", "text", 1uL, null, false)
    private fun row(id: ULong) = MessageEntry(
        id + 100uL, id, null, 7uL, 1, 2uL, "text", status = MessageStatus.Sent, timestamp = 1uL,
    )
    private val page = MessagesAroundPage(emptyList(), entry(8uL), listOf(entry(9uL), entry(4uL)), true, true)
    private val rows = listOf(row(8uL), row(9uL), row(4uL), row(1000uL))

    @Test fun cursorUsesDisplayOrderAndIgnoresDisconnectedLiveTail() {
        val result = requireNotNull(resolveChatWindow(7uL, 8uL, page, rows + row(30uL).copy(channelId = 2uL)))
        assertEquals(rows, result.rows)
        assertEquals(108uL, result.anchor.id)
        assertEquals(4uL, result.next)
        assertNull(requireNotNull(resolveChatWindow(7uL, 8uL, page.copy(hasMoreAfter = false), rows)).next)
    }

    @Test fun missingRevokedAndWrongChannelAnchorsCannotBeHighlighted() {
        assertNull(resolveChatWindow(7uL, 8uL, page, rows.drop(1)))
        assertNull(resolveChatWindow(7uL, 8uL, page, rows.map { it.copy(isRevoked = true) }))
        assertNull(resolveChatWindow(7uL, 8uL, page.copy(anchor = page.anchor.copy(revoked = true)), rows))
        assertNull(resolveChatWindow(7uL, 8uL, page.copy(anchor = page.anchor.copy(channelId = 3uL)), rows))
        assertNull(resolveChatWindow(7uL, 8uL, page, listOf(row(8uL), row(1000uL))))
    }
}
