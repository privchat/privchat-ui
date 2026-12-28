package com.netonstream.privchat.ui.pages

import com.gearui.components.timeline.TimelineDirection
import com.gearui.components.timeline.TimelinePaging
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
}
