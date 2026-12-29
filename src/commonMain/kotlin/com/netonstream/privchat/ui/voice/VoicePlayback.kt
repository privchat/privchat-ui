package com.netonstream.privchat.ui.voice

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** One intent owns both the download and the native playback it starts. */
internal class VoiceSession(
    private val playNative: (String, () -> Unit, (String) -> Unit) -> Unit,
    private val stopNative: () -> Unit,
) {
    private var generation = 0L
    private val active = MutableStateFlow<ULong?>(null)
    val playingMessageId = active.asStateFlow()
    private val pending = MutableStateFlow<ULong?>(null)
    val preparingMessageId = pending.asStateFlow()

    fun stop() {
        generation++
        pending.value = null
        if (active.value != null) {
            active.value = null
            stopNative()
        }
    }

    fun toggle(id: ULong, source: String?) {
        if (active.value == id) return stop()
        if (source.isNullOrBlank()) return
        stop()
        start(id, source, generation)
    }

    suspend fun downloadAndPlay(id: ULong, download: suspend () -> String?) {
        if (pending.value == id) return
        stop()
        val token = generation
        pending.value = id
        try {
            val path = download()
            if (token == generation && !path.isNullOrBlank()) start(id, path, token)
        } finally {
            if (token == generation) pending.value = null
        }
    }

    private fun start(id: ULong, source: String, token: Long) {
        active.value = id
        fun finish() {
            if (token == generation) active.value = null
        }
        playNative(source, ::finish) { finish() }
    }
}

object VoicePlayback {
    private val session = VoiceSession(VoicePlayerController::play, VoicePlayerController::stop)
    val playingMessageId: StateFlow<ULong?> = session.playingMessageId
    internal val preparingMessageId = session.preparingMessageId

    fun toggle(messageId: ULong, source: String?) = session.toggle(messageId, source)
    internal suspend fun downloadAndPlay(messageId: ULong, download: suspend () -> String?) =
        session.downloadAndPlay(messageId, download)
    fun stop() = session.stop()
}
