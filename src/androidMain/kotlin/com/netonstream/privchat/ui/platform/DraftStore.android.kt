package com.netonstream.privchat.ui.platform

import android.content.Context
import android.content.SharedPreferences

actual object DraftStore {

    private const val PREFS_NAME = "privchat_drafts"
    private var appContext: Context? = null

    fun register(context: Context) {
        appContext = context.applicationContext
    }

    fun unregister() {
        appContext = null
    }

    private fun prefs(): SharedPreferences? =
        appContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    actual fun loadAll(): Map<ULong, PersistedDraft> =
        com.netonstream.privchat.ui.PrivChat.currentUserId.value?.let { loadFor(it) }.orEmpty()

    internal actual fun loadFor(owner: ULong): Map<ULong, PersistedDraft> {
        val sp = prefs() ?: return emptyMap()
        val out = HashMap<ULong, PersistedDraft>()
        for ((key, value) in sp.all) {
            if (!key.startsWith(draftPrefix(owner))) continue
            val id = key.removePrefix(draftPrefix(owner)).toULongOrNull() ?: continue
            val raw = value as? String ?: continue
            out[id] = decodeDraft(raw)
        }
        return out
    }

    actual fun save(channelId: ULong, draft: PersistedDraft?) {
        val owner = com.netonstream.privchat.ui.PrivChat.currentUserId.value ?: return
        saveFor(owner, channelId, draft)
    }

    internal actual fun saveFor(owner: ULong, channelId: ULong, draft: PersistedDraft?) {
        val sp = prefs() ?: return
        val key = "${draftPrefix(owner)}$channelId"
        sp.edit().apply {
            if (isEmpty(draft)) remove(key) else putString(key, encodeDraft(draft!!))
            apply()
        }
    }
}
