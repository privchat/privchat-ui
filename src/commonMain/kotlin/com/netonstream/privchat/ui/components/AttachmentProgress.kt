package com.netonstream.privchat.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import com.gearui.components.loading.Loading
import com.gearui.components.loading.LoadingSize
import com.gearui.components.progress.CircularProgress
import com.netonstream.privchat.ui.media.MediaDownloadManager
import com.netonstream.privchat.ui.media.MediaDownloadState
import com.tencent.kuikly.compose.ui.graphics.Color
import com.tencent.kuikly.compose.ui.unit.dp

@Composable
fun rememberDownloadState(id: ULong): MediaDownloadState = key(id) {
    remember(id) { MediaDownloadManager.observe(id) }
        .collectAsState(initial = MediaDownloadManager.stateFor(id)).value
}

/** Paused transfers retain the last known fraction without a running animation. */
@Composable
fun AttachmentProgress(state: MediaDownloadState, compact: Boolean = false) {
    val fraction = when (state) {
        is MediaDownloadState.Downloading -> transferFraction(state.bytes, state.total)
        is MediaDownloadState.Paused -> transferFraction(state.bytes, state.total) ?: 0f
        else -> null
    }
    if (fraction == null) {
        Loading(size = if (compact) LoadingSize.SMALL else LoadingSize.LARGE, color = Color.White)
    } else {
        CircularProgress(
            progress = fraction,
            size = if (compact) 34.dp else 24.dp,
            strokeWidth = 2.dp,
            showLabel = false,
            animated = false,
            indicatorColor = Color.White,
            trackColor = Color.White.copy(alpha = 0.25f),
        )
    }
}

internal fun transferFraction(bytes: ULong, total: ULong?): Float? =
    total?.takeIf { it > 0uL }?.let { bytes.coerceAtMost(it).toFloat() / it.toFloat() }
