package com.netonstream.privchat.ui.pages

import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.flow.MutableStateFlow

/** Committed text and UTF-16 offsets only. The IME owns marked text. */
data class ChatEdit(val text: String, val start: Int, val end: Int, val focused: Boolean)

class ChatEditorMemory {
    private val latest = MutableStateFlow<Pair<ULong, ChatEdit>?>(null)
    private var pending: Pair<ULong, ChatEdit>? = null

    fun clear() {
        pending = null
        latest.value = null
    }

    fun prepare(id: ULong, edit: ChatEdit?) {
        pending = edit?.let { id to it }
        latest.value = pending
    }

    internal fun consume(id: ULong): ChatEdit? =
        pending?.takeIf { it.first == id }?.second?.also { pending = null }

    internal fun publish(id: ULong, edit: ChatEdit) {
        latest.value = id to edit
    }

    fun read(id: ULong): ChatEdit? = latest.value?.takeIf { it.first == id }?.second
}

val LocalChatEditorMemory = staticCompositionLocalOf<ChatEditorMemory?> { null }
val LocalChatWindowActive = staticCompositionLocalOf { true }
