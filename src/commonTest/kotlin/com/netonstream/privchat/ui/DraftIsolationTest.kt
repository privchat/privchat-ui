package com.netonstream.privchat.ui

import com.netonstream.privchat.ui.platform.draftPrefix
import kotlin.test.*

class DraftIsolationTest {
    @Test fun sameChannelAndLateEditorWritesAreIsolated() {
        // The simulator persists draft storage across test launches.
        val channel = kotlin.random.Random.nextLong(1, Long.MAX_VALUE).toULong()
        try {
            PrivChat.updateCurrentUserId(null)
            PrivChat.saveDraft(channel, "unsaved")
            assertEquals("unsaved", PrivChat.getDraft(channel))
            PrivChat.updateCurrentUserId(1uL)
            assertNull(PrivChat.getDraft(channel))
            val stale = PrivChat.draftSession
            PrivChat.saveDraft(channel, "first", 7uL)
            assertEquals("first", PrivChat.getDraft(channel))
            PrivChat.updateCurrentUserId(2uL)
            assertNull(PrivChat.getDraft(channel))
            assertNull(PrivChat.getDraftReplyTo(channel))
            PrivChat.saveDraft(channel, "second")
            PrivChat.saveEditorDraft(stale, channel, "late")
            assertEquals("second", PrivChat.getDraft(channel))
            PrivChat.updateCurrentUserId(null)
            PrivChat.updateCurrentUserId(1uL)
            PrivChat.saveDraft(channel, "new")
            PrivChat.saveEditorDraft(stale, channel, null)
            assertEquals("new", PrivChat.getDraft(channel))
            assertFalse(draftPrefix(10uL).startsWith(draftPrefix(1uL)))
        } finally {
            for (owner in listOf(1uL, 2uL)) {
                PrivChat.updateCurrentUserId(owner)
                PrivChat.saveDraft(channel, null)
            }
            PrivChat.updateCurrentUserId(null)
        }
    }
}
