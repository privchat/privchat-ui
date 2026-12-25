package com.netonstream.privchat.ui.pages

import androidx.compose.runtime.staticCompositionLocalOf

/** Window-local obstruction of a bottom-aligned editor. All values are logical units. */
fun interface ComposerAvoidance {
    suspend fun bottomPadding(rowHeight: Float, safeBottom: Float): Float
}

val LocalComposerAvoidance = staticCompositionLocalOf<ComposerAvoidance?> { null }
