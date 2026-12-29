package com.netonstream.privchat.ui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AttachmentProgressTest {
    @Test
    fun unknownSizeIsDistinctFromZeroProgress() {
        assertNull(transferFraction(1uL, null))
        assertNull(transferFraction(1uL, 0uL))
        assertEquals(0f, transferFraction(0uL, 400uL))
    }

    @Test
    fun clampsWithoutOverflowingByteCounters() {
        assertEquals(0.25f, transferFraction(2uL, 8uL))
        assertEquals(1f, transferFraction(ULong.MAX_VALUE, 8uL))
        assertEquals(1f, transferFraction(ULong.MAX_VALUE, ULong.MAX_VALUE))
    }
}
