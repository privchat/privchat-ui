package com.netonstream.privchat.ui.media

import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DownloadObservationTest {
    @Test
    fun unrelatedProgressIsSilentAndSessionResetReturnsToIdle() = runTest {
        val active = MediaDownloadState.Downloading(8uL, 32uL)
        val other = MediaDownloadState.Downloading(1uL, null)
        val paused = MediaDownloadState.Paused(8uL, 32uL)
        val done = MediaDownloadState.Done("local")
        val events = flowOf<Map<ULong, MediaDownloadState>>(
            emptyMap(),
            mapOf(2uL to other),
            mapOf(1uL to active, 2uL to other),
            mapOf(1uL to active.copy(), 2uL to other.copy(bytes = 4uL)),
            mapOf(1uL to paused),
            mapOf(1uL to active),
            mapOf(1uL to done),
            emptyMap(),
        )
        assertEquals(
            listOf(MediaDownloadState.Idle, active, paused, active, done, MediaDownloadState.Idle),
            events.forMessage(1uL).toList(),
        )
    }
}
