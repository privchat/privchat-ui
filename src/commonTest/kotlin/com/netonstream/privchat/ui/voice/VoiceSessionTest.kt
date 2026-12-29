package com.netonstream.privchat.ui.voice

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class VoiceSessionTest {
    @Test
    fun lateDownloadCannotReplaceNewPlaybackOrSurviveLogout() = runTest {
        val starts = mutableListOf<String>()
        val session = VoiceSession({ path, _, _ -> starts.add(path) }, {})
        for (logout in listOf(false, true)) {
            val file = CompletableDeferred<String>()
            val job = launch(start = CoroutineStart.UNDISPATCHED) {
                session.downloadAndPlay(1uL) { file.await() }
            }
            assertEquals(1uL, session.preparingMessageId.value)
            if (logout) session.stop() else session.toggle(2uL, "second")
            file.complete("late")
            job.join()
            assertNull(session.preparingMessageId.value)
            assertEquals(if (logout) null else 2uL, session.playingMessageId.value)
        }
        assertEquals(listOf("second"), starts)
    }

    @Test
    fun replayIgnoresCompletionAndErrorFromPreviousGeneration() {
        val ends = mutableListOf<() -> Unit>()
        val errors = mutableListOf<(String) -> Unit>()
        val session = VoiceSession({ _, end, error -> ends.add(end); errors.add(error) }, {})
        session.toggle(1uL, "a")
        session.toggle(1uL, "a")
        session.toggle(1uL, "a")
        ends.first()()
        errors.first()("late")
        assertEquals(1uL, session.playingMessageId.value)
        ends.last()()
        assertNull(session.playingMessageId.value)
    }

    @Test
    fun cancelledDownloadClearsPreparingFlag() = runTest {
        val session = VoiceSession({ _, _, _ -> error("unexpected playback") }, {})
        val job = launch(start = CoroutineStart.UNDISPATCHED) {
            session.downloadAndPlay(1uL) { CompletableDeferred<String>().await() }
        }
        job.cancel()
        job.join()
        assertNull(session.preparingMessageId.value)
    }
}
