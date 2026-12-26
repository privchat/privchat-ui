package com.netonstream.privchat.ui.pages

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class EditorReactivationTest {
    @Test
    fun firstActivationAndRepeatedWindowEventsDoNotStealFocus() {
        val editor = EditorReactivation()
        assertFalse(editor.transition(false, true, false))
        assertFalse(editor.transition(true, true, false))
        assertFalse(editor.transition(true, true, false))
        assertFalse(editor.transition(false, false, false))
        assertFalse(editor.transition(true, false, false))
    }

    @Test
    fun onlyThePreviousOwnerResumesOnceEvenAfterDelayedBlur() {
        val main = EditorReactivation()
        val peer = EditorReactivation()
        main.transition(true, true, false)
        peer.transition(true, false, false)
        repeat(100) {
            assertFalse(main.transition(false, true, false))
            assertFalse(main.transition(false, false, false))
            assertFalse(peer.transition(false, false, false))
            assertTrue(main.transition(true, false, false))
            assertFalse(main.transition(true, true, false))
            assertFalse(peer.transition(true, false, false))
        }
    }

    @Test
    fun modalOrCompositionCancelsResumeWithoutReplayingLater() {
        for (blockedAt in 0..2) {
            val editor = EditorReactivation()
            editor.transition(true, true, false)
            editor.transition(false, true, blockedAt == 0)
            editor.transition(false, false, blockedAt == 1)
            assertFalse(editor.transition(true, false, blockedAt == 2))
            assertFalse(editor.transition(true, false, false))
        }
    }
}
