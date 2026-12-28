package com.netonstream.privchat.ui.emoji

import kotlin.test.Test
import kotlin.test.assertEquals

class EmojiPanelChangeTest {
    @Test fun longDraftOnlyReplacesReversedSelection() {
        val prefix = "文".repeat(32000)
        val change = emojiPanelChange(prefix + "abc!", 32003, 32000, "😀")
        assertEquals(EmojiPanelChange(32000, 32003, "😀"), change)
        assertEquals(32002, change.cursor)
    }

    @Test fun backspaceLeavesSuffixAndRemovesOneCluster() {
        for (emoji in listOf("👩🏽‍💻", "🇸🇬", "1️⃣")) {
            val end = 1 + emoji.length
            assertEquals(EmojiPanelChange(1, end, ""), emojiPanelChange("a" + emoji + "b", end, end, null))
        }
    }

    @Test fun malformedUtf16OffsetsDoNotSplitSurrogates() {
        assertEquals(EmojiPanelChange(1, 3, ""), emojiPanelChange("a😀b", 2, 1, null))
        assertEquals(EmojiPanelChange(3, 3, "x"), emojiPanelChange("a😀b", 2, 2, "x"))
        assertEquals(EmojiPanelChange(0, 0, ""), emojiPanelChange("a😀b", 0, 0, null))
    }
}
