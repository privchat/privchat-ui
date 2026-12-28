package com.netonstream.privchat.ui.pages

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.flow.MutableStateFlow

/** Committed text and UTF-16 offsets only. The IME owns marked text. */
data class ChatEdit(val text: String, val start: Int, val end: Int, val focused: Boolean)

class ChatEditorMemory {
    private val latest = MutableStateFlow<Pair<ULong, ChatEdit>?>(null)
    private val markedChannel = mutableStateOf<ULong?>(null)
    internal val nativeComposition = MutableStateFlow(false)

    fun setNativeComposition(active: Boolean) {
        nativeComposition.value = active
    }

    fun composing(id: ULong): Boolean = nativeComposition.value || markedChannel.value == id

    private var pending: Pair<ULong, ChatEdit>? = null

    fun clear() {
        pending = null
        markedChannel.value = null
        latest.value = null
    }

    fun prepare(id: ULong, edit: ChatEdit?) {
        markedChannel.value = null
        pending = edit?.let { id to it }
        latest.value = pending
    }

    internal fun consume(id: ULong): ChatEdit? =
        pending?.takeIf { it.first == id }?.second?.also { pending = null }

    internal fun publish(id: ULong, edit: ChatEdit?) {
        // A null snapshot means the native input method still owns the marked range.
        if (edit == null || nativeComposition.value) {
            markedChannel.value = id
            return
        }
        // Android can sort an unfocused EditText range on task activation.
        // Keep the direction only for that exact range and unchanged content.
        val previous = read(id)
        val normalized = !edit.focused && previous != null && previous.start > previous.end &&
            edit.start == previous.end && edit.end == previous.start && edit.text == previous.text
        latest.value = id to if (normalized) edit.copy(start = edit.end, end = edit.start) else edit
        markedChannel.value = null
    }

    fun read(id: ULong): ChatEdit? = latest.value?.takeIf { it.first == id }?.second
}

val LocalChatEditorMemory = staticCompositionLocalOf<ChatEditorMemory?> { null }
val LocalChatWindowActive = staticCompositionLocalOf { true }
