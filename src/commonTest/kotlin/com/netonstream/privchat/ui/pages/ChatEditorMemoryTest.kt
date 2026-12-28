package com.netonstream.privchat.ui.pages

import kotlin.test.*

class ChatEditorMemoryTest {
    @Test fun sameChannelInTwoWindowsRestoresOncePerWindow() {
        val a = ChatEditorMemory()
        val b = ChatEditorMemory()
        val first = ChatEdit("a😀b", 3, 1, true)
        val second = ChatEdit("B", 0, 0, false)
        a.prepare(42u, first)
        b.prepare(42u, second)
        assertNull(a.consume(43u))
        assertEquals(first, a.consume(42u))
        assertNull(a.consume(42u))
        assertEquals(second, b.consume(42u))
        a.publish(42u, first.copy(text = "", start = 0, end = 0))
        assertEquals("", a.read(42u)?.text)
        assertEquals(second, b.read(42u))
        assertNull(a.read(43u))
    }

    @Test fun markedRangeDoesNotReplaceCommittedDraft() {
        val editor = ChatEditorMemory()
        val old = ChatEdit("已提交😀", 5, 3, true)
        editor.publish(42u, old)
        editor.publish(42u, null)
        assertTrue(editor.composing(42u))
        assertFalse(editor.composing(43u))
        assertEquals(old, editor.read(42u))
        val next = ChatEdit("已提交中", 4, 4, true)
        editor.publish(42u, next)
        assertFalse(editor.composing(42u))
        assertEquals(next, editor.read(42u))
        editor.publish(42u, null)
        editor.clear()
        assertFalse(editor.composing(42u))
        assertNull(editor.read(42u))
    }

    @Test fun nativeSortingOnReactivationDoesNotReverseTheSavedSelection() {
        val memory = ChatEditorMemory()
        val reverse = ChatEdit("跨窗Draft".repeat(5000), 35000, 34998, false)
        val sorted = reverse.copy(start = 34998, end = 35000)
        memory.prepare(42u, reverse)
        memory.publish(42u, sorted)
        assertEquals(reverse, memory.read(42u))
        memory.publish(42u, sorted.copy(focused = true))
        assertEquals(sorted.copy(focused = true), memory.read(42u))
        memory.prepare(42u, reverse)
        memory.publish(42u, sorted.copy(text = reverse.text + "!"))
        assertEquals(34998, memory.read(42u)?.start)
    }

    @Test fun nativeMarkProtectsCommittedTextWhenComposeOmitsTheRange() {
        val editor = ChatEditorMemory()
        val peer = ChatEditorMemory()
        val original = ChatEdit("draft", 5, 3, true)
        editor.prepare(42u, original)
        editor.setNativeComposition(true)
        editor.publish(42u, ChatEdit("dra组词", 5, 5, true))
        assertTrue(editor.composing(42u))
        assertFalse(peer.composing(42u))
        assertEquals(original, editor.read(42u))
        editor.setNativeComposition(false)
        editor.publish(42u, original)
        assertFalse(editor.composing(42u))
        assertEquals(original, editor.read(42u))
    }
}
