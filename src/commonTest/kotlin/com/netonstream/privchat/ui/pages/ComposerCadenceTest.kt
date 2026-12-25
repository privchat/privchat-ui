package com.netonstream.privchat.ui.pages

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ComposerCadenceTest {
    @Test
    fun stableWindowUsesFewerSamplesAndResetsOnChange() {
        val cadence = ComposerCadence()
        val idle = ComposerPlacement()
        val covered = ComposerPlacement(140f, 60f)
        repeat(12) { cadence.delayMillis(idle) }
        assertEquals(960L, cadence.delayMillis(idle))
        assertEquals(180L, cadence.delayMillis(covered))
        repeat(12) { cadence.delayMillis(covered) }
        assertEquals(420L, cadence.delayMillis(covered))
        assertEquals(180L, cadence.delayMillis(covered.copy(maxEditorHeight = 75f)))
        assertEquals(180L, cadence.delayMillis(idle))
    }

    @Test
    fun halfHourScheduleHasBoundedWakeupsPerWindow() {
        fun samples(value: ComposerPlacement): Int {
            val cadence = ComposerCadence()
            var elapsed = 0L
            var count = 0
            while (elapsed < 1_800_000L) {
                elapsed += cadence.delayMillis(value)
                count++
            }
            return count
        }
        assertTrue(samples(ComposerPlacement()) < 1900)
        assertTrue(samples(ComposerPlacement(120f)) < 4300)
    }
}
