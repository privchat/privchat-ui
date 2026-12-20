package com.netonstream.privchat.ui.models

import com.netonstream.privchat.sdk.dto.MessageContent
import com.netonstream.privchat.sdk.dto.MessageContentKind
import com.netonstream.privchat.sdk.dto.MessageEntry
import com.netonstream.privchat.sdk.dto.MessageStatus
import kotlin.test.Test
import kotlin.test.assertEquals

class DisplayMessageTypeTest {
    @Test
    fun rowAndContentUseTheSameKindEvenWhenRevoked() {
        val expected = mapOf(
            MessageContentKind.Text to MessageType.TEXT,
            MessageContentKind.Image to MessageType.IMAGE,
            MessageContentKind.Video to MessageType.VIDEO,
            MessageContentKind.Voice to MessageType.VOICE,
            MessageContentKind.File to MessageType.FILE,
            MessageContentKind.Sticker to MessageType.STICKER,
            MessageContentKind.Location to MessageType.LOCATION,
            MessageContentKind.Link to MessageType.LINK,
            MessageContentKind.Contact to MessageType.CONTACT,
            MessageContentKind.RedPacket to MessageType.RED_PACKET,
            MessageContentKind.MoneyTransfer to MessageType.MONEY_TRANSFER,
            MessageContentKind.System to MessageType.SYSTEM,
        )
        for (kind in MessageContentKind.entries) {
            val entry = MessageEntry(
                1uL, 1uL, null, 10uL, 1, 20uL, "preview",
                body = MessageContent(kind, "body"), status = MessageStatus.Sent,
                timestamp = 1uL, isRevoked = true,
            )
            assertEquals(expected[kind] ?: MessageType.UNKNOWN, entry.displayMessageType)
            assertEquals(entry.displayMessageType, entry.parsedContent.type)
        }
    }
}
