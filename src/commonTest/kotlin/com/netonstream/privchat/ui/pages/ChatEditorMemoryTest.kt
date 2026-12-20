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
}
