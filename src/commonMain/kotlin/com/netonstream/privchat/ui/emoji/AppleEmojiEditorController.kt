package com.netonstream.privchat.ui.emoji

import androidx.compose.runtime.*
import com.tencent.kuikly.compose.foundation.text.input.TextFieldState
import com.tencent.kuikly.compose.foundation.text.input.rememberTextFieldState
import com.tencent.kuikly.compose.ui.text.TextRange

/** Shared by the native multiline input and picker; source Unicode is never post-processed here. */
class AppleEmojiEditorController internal constructor(
    val state: TextFieldState,
    initialValue: String,
    onValueChange: (String) -> Unit,
) {
    internal var onValueChange = onValueChange
    private var lastPublished = initialValue

    internal fun synchronize(value: String) {
        if (value == lastPublished) return
        lastPublished = value
        if (state.text != value) state.edit { replace(0, length, value) }
    }

    internal fun publishNative(value: String) {
        if (value == lastPublished) return
        lastPublished = value
        onValueChange(value)
    }

    /** Marked text belongs to the IME. Do not cancel it or queue a delayed panel edit. */
    fun insert(unicode: String): Boolean = edit(unicode)

    fun deleteBackward(): Boolean = edit(null)

    private fun edit(insertion: String?): Boolean {
        if (state.composition != null) return false
        val change = emojiPanelChange(state.text, state.selection.start, state.selection.end, insertion)
        if (change.start == change.end && change.replacement.isEmpty()) return true
        state.edit {
            replace(change.start, change.end, change.replacement)
            selection = TextRange(change.cursor)
        }
        publishNative(state.text.toString())
        return true
    }
}

internal data class EmojiPanelChange(val start: Int, val end: Int, val replacement: String) {
    val cursor get() = start + replacement.length
}

/** Null means backspace. Keep the native edit local even for a long draft. */
internal fun emojiPanelChange(text: String, start: Int, end: Int, insertion: String?): EmojiPanelChange {
    val (a, b) = emojiPanelSelection(text, start, end)
    val from = if (insertion == null && a == b && a > 0) {
        text.substring(0, a).dropLastEmojiCluster().length
    } else a
    return EmojiPanelChange(from, b, insertion.orEmpty())
}

// Native selections normally lie on grapheme boundaries; never split a surrogate pair even for
// a programmatic selection. Emoji-aware backspace is delegated to the shared boundary helper.
private fun emojiPanelSelection(text: String, start: Int, end: Int): Pair<Int, Int> {
    var a = minOf(start, end).coerceIn(0, text.length)
    var b = maxOf(start, end).coerceIn(0, text.length)
    fun insidePair(i: Int) = i > 0 && i < text.length && text[i - 1].isHighSurrogate() && text[i].isLowSurrogate()
    if (insidePair(a)) a += if (a == b) 1 else -1
    if (insidePair(b)) b++
    return a to b
}

@Composable
fun rememberAppleEmojiEditorController(value: String, onValueChange: (String) -> Unit): AppleEmojiEditorController {
    val state = rememberTextFieldState(value)
    val controller = remember(state) { AppleEmojiEditorController(state, value, onValueChange) }
    SideEffect { controller.onValueChange = onValueChange; controller.synchronize(value) }
    return controller
}
