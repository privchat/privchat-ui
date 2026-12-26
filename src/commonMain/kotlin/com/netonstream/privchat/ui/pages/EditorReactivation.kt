package com.netonstream.privchat.ui.pages

/** Window-local intent survives a blur callback, but never a modal or a new editor. */
internal class EditorReactivation {
    private var active = false
    private var pending = false

    fun transition(nowActive: Boolean, focused: Boolean, blocked: Boolean): Boolean {
        if (blocked) pending = false
        if (nowActive == active) return false
        active = nowActive
        if (!nowActive) {
            pending = focused && !blocked
            return false
        }
        val restore = pending
        pending = false
        return restore
    }
}
