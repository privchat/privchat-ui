package com.netonstream.privchat.ui

import com.netonstream.privchat.ui.platform.draftPrefix
import kotlin.test.*

class DraftIsolationTest {
    @Test fun sameChannelAndLateEditorWritesAreIsolated() {
        try {
            PrivChat.updateCurrentUserId(null)
            PrivChat.saveDraft(42uL, "unsaved")
            assertEquals("unsaved", PrivChat.getDraft(42uL))
            PrivChat.updateCurrentUserId(1uL)
            assertNull(PrivChat.getDraft(42uL))
            val stale = PrivChat.draftSession
            PrivChat.saveDraft(42uL, "first", 7uL)
            assertEquals("first", PrivChat.getDraft(42uL))
            PrivChat.updateCurrentUserId(2uL)
            assertNull(PrivChat.getDraft(42uL))
            assertNull(PrivChat.getDraftReplyTo(42uL))
            PrivChat.saveDraft(42uL, "second")
            PrivChat.saveEditorDraft(stale, 42uL, "late")
            assertEquals("second", PrivChat.getDraft(42uL))
            PrivChat.updateCurrentUserId(null)
            PrivChat.updateCurrentUserId(1uL)
            PrivChat.saveDraft(42uL, "new")
            PrivChat.saveEditorDraft(stale, 42uL, null)
            assertEquals("new", PrivChat.getDraft(42uL))
            assertFalse(draftPrefix(10uL).startsWith(draftPrefix(1uL)))
        } finally {
            PrivChat.updateCurrentUserId(null)
        }
    }
}
