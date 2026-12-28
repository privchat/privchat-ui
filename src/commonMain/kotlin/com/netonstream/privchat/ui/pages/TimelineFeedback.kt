package com.netonstream.privchat.ui.pages

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.gearui.components.timeline.TimelinePaging

/** Owned by one chat window. An anchor replacement invalidates even a matching cursor. */
internal class TimelineFeedback {
    enum class Status { Idle, Pending, Slow, Failed }

    private var owner: TimelinePaging.Ticket<ULong>? = null
    var status by mutableStateOf(Status.Idle)
        private set
    var retryGeneration by mutableStateOf(0L)
        private set

    fun start(ticket: TimelinePaging.Ticket<ULong>) {
        owner = ticket
        status = Status.Pending
    }

    fun slow(ticket: TimelinePaging.Ticket<ULong>) {
        if (owner === ticket && status == Status.Pending) status = Status.Slow
    }

    fun fail(ticket: TimelinePaging.Ticket<ULong>) {
        if (owner === ticket) status = Status.Failed
    }

    fun end(ticket: TimelinePaging.Ticket<ULong>) {
        if (owner === ticket && status != Status.Failed) reset()
    }

    fun retry(cursor: ULong?) {
        if (status != Status.Failed || cursor == null || owner?.cursor != cursor) return
        reset()
        retryGeneration++
    }

    fun reset() {
        owner = null
        status = Status.Idle
    }
}
