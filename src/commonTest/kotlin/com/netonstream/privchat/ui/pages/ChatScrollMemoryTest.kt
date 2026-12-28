package com.netonstream.privchat.ui.pages

import kotlin.test.*

class ChatScrollMemoryTest {
    @Test fun sameChannelHasSeparateWindowAnchors() {
        val left = ChatScrollMemory()
        val right = ChatScrollMemory()
        left.remember(1u, 5030, 9, 5131)
        right.remember(1u, 32, 7, 133)
        val anchor = left.restore(1u)!!
        assertEquals(5130, anchor.resolve(10100) { it + 1L })
        assertEquals(9, anchor.offset)
        left.forget(1u)
        assertEquals(133L, right.restore(1u)?.key)
    }

    @Test fun deletedKeyClampsAndEmptyListWaits() {
        val anchor = ChatScrollMemory.Position(12, 3, 100)
        assertEquals(2, anchor.resolve(3) { it.toLong() })
        assertEquals(-1, anchor.resolve(0) { fail() })
    }

    @Test fun displayChangePreservesLogicalOffsetAndRejectsOldWrites() {
        val first = ChatScrollMemory()
        first.remember(1u, 120, 9, 221, 1f)
        val second = first.copyForRecreation()
        first.remember(1u, 0, 0, 1, 1f)
        val anchor = second.restore(1u)!!
        assertEquals(221L, anchor.key)
        assertEquals(14, anchor.offsetAt(1.5f))
        assertEquals(9, anchor.offsetAt(Float.NaN))
        assertEquals(9, ChatScrollMemory.Position(120, 14, 221, 1.5f).offsetAt(1f))
        second.clear()
        assertNull(second.copyForRecreation().restore(1u))
    }
}
