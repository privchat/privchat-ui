package com.netonstream.privchat.ui.voice

import com.tencent.kuikly.core.manager.PagerManager
import com.tencent.kuikly.core.module.Module

class VoicePlayerModule : Module() {
    override fun moduleName(): String = NAME

    fun play(path: String, callback: (Any?) -> Unit) {
        asyncToNativeMethod("play", arrayOf<Any>(path), callback)
    }

    fun stopPlayback() {
        asyncToNativeMethod("stop", arrayOf<Any>("")) { }
    }

    companion object {
        const val NAME = "PCVoicePlayer"
    }
}

actual object VoicePlayerController {
    private var owner: VoicePlayerModule? = null
    private var generation = 0L

    actual fun play(source: String, onComplete: () -> Unit, onError: (String) -> Unit) {
        stop()
        val path = source.removePrefix("file://")
        if (!path.startsWith('/')) {
            onError("Download voice messages before playback")
            return
        }
        val token = generation
        try {
            val module = PagerManager.getCurrentPager().acquireModule<VoicePlayerModule>(VoicePlayerModule.NAME)
            owner = module
            module.play(path) { result ->
                if (generation == token && owner === module) {
                    owner = null
                    if (result == "completed") onComplete() else onError("Voice playback failed")
                }
            }
        } catch (_: Exception) {
            owner = null
            onError("Voice playback unavailable")
        }
    }

    actual fun stop() {
        generation++
        val previous = owner
        owner = null
        // Always route stop to the page that started playback, even after a window switch.
        runCatching { previous?.stopPlayback() }
    }
}
