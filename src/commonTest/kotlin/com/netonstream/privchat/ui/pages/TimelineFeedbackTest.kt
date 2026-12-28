package com.netonstream.privchat.ui.pages

import com.gearui.components.timeline.TimelineDirection
import com.gearui.components.timeline.TimelinePaging
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.delay
import kotlin.test.Test
import kotlin.test.assertEquals

class TimelineFeedbackTest {
    private val feedback = TimelineFeedback()
    private val paging = TimelinePaging<ULong>()
    private fun begin() = checkNotNull(paging.begin(TimelineDirection.Newer, 7uL)).also(feedback::start)

    @Test fun onlyOneManualRetryForCurrentFailedCursor() {
        val ticket = begin()
        feedback.retry(7uL)
        feedback.slow(ticket)
        assertEquals(TimelineFeedback.Status.Slow, feedback.status)
        feedback.fail(ticket)
        feedback.end(ticket)
        paging.cancel(ticket)
        feedback.retry(8uL)
        assertEquals(TimelineFeedback.Status.Failed, feedback.status)
        assertEquals(0L, feedback.retryGeneration)
        repeat(3) { feedback.retry(7uL) }
        assertEquals(1L, feedback.retryGeneration)
        assertEquals(TimelineFeedback.Status.Idle, feedback.status)
        val retry = begin()
        feedback.end(retry)
        feedback.slow(retry)
        assertEquals(TimelineFeedback.Status.Idle, feedback.status)
    }

    @Test fun replacedTicketCannotChangeSameCursorAfterJump() {
        val old = begin()
        feedback.reset()
        paging.reset()
        val current = begin()
        feedback.slow(old)
        feedback.fail(old)
        feedback.end(old)
        assertEquals(TimelineFeedback.Status.Pending, feedback.status)
        feedback.slow(current)
        feedback.end(current)
        assertEquals(TimelineFeedback.Status.Idle, feedback.status)
    }

    @Test fun automaticRetryClearsFailureAndDoesNotAffectAnotherWindow() {
        val ticket = begin()
        feedback.fail(ticket)
        paging.cancel(ticket)
        val other = TimelineFeedback()
        other.retry(7uL)
        assertEquals(0L, other.retryGeneration)
        assertEquals(TimelineFeedback.Status.Failed, feedback.status)
        begin()
        assertEquals(TimelineFeedback.Status.Pending, feedback.status)
        assertEquals(0L, feedback.retryGeneration)
    }

    @Test fun historyTimeoutAndRetryDoNotClearNewerFailure() {
        val newer = begin()
        val history = TimelineFeedback()
        val older = checkNotNull(paging.begin(TimelineDirection.Older, 3uL))
        history.start(older)
        history.slow(older)
        assertEquals(true, history.visible)
        feedback.fail(newer)
        history.fail(older)
        history.end(older)
        paging.cancel(older)
        history.retry(7uL)
        assertEquals(true, history.visible)
        repeat(2) { history.retry(3uL) }
        assertEquals(1L, history.retryGeneration)
        assertEquals(false, history.visible)
        assertEquals(TimelineFeedback.Status.Failed, feedback.status)
        val retry = checkNotNull(paging.begin(TimelineDirection.Older, 3uL))
        history.start(retry)
        history.fail(older)
        assertEquals(true, paging.finish(retry, false))
        history.end(retry)
        assertEquals(TimelineFeedback.Status.Idle, history.status)
    }

    @Test fun bothEdgesDelayHintsAndDiscardOldTimersAfterRetry() = runTest {
        for (direction in listOf(TimelineDirection.Older, TimelineDirection.Newer)) {
            val edge = TimelineFeedback()
            val first = checkNotNull(paging.begin(direction, 8uL))
            edge.start(first)
            launch { edge.showIfSlow(first) }
            delay(1499)
            assertEquals(false, edge.visible)
            delay(2)
            assertEquals(TimelineFeedback.Status.Slow, edge.status)
            delay(28500)
            edge.fail(first)
            edge.end(first)
            paging.cancel(first)
            assertEquals(TimelineFeedback.Status.Failed, edge.status)
            edge.retry(8uL)
            val retry = checkNotNull(paging.begin(direction, 8uL))
            edge.start(retry)
            launch { edge.showIfSlow(retry) }
            delay(100)
            edge.end(retry)
            paging.finish(retry, true)
            delay(1500)
            assertEquals(TimelineFeedback.Status.Idle, edge.status)
        }
    }
}
