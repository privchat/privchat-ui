package com.netonstream.privchat.ui.pages

import androidx.compose.runtime.staticCompositionLocalOf

/** Window-local obstruction of a bottom-aligned editor. All values are logical units. */
fun interface ComposerAvoidance {
    suspend fun bottomPadding(rowHeight: Float, safeBottom: Float): Float

    suspend fun placement(rowHeight: Float, safeBottom: Float): ComposerPlacement =
        ComposerPlacement(bottomPadding(rowHeight, safeBottom))
}

val LocalComposerAvoidance = staticCompositionLocalOf<ComposerAvoidance?> { null }

/** A null height leaves the editor's normal eight-line limit in control. */
data class ComposerPlacement(val padding: Float = 0f, val maxEditorHeight: Float? = null)

/** Keep dragging responsive, then back off when the window geometry stops changing. */
internal class ComposerCadence {
    private var last: ComposerPlacement? = null
    private var unchanged = 0

    fun delayMillis(value: ComposerPlacement): Long {
        unchanged = if (value == last) minOf(unchanged + 1, 12) else 0
        last = value
        return when {
            unchanged < 6 -> 180L
            unchanged < 12 -> 300L
            value.padding > 0f -> 420L
            else -> 960L
        }
    }
}
