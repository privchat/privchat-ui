package com.netonstream.privchat.ui.platform

import platform.Foundation.NSUserDefaults

actual object DraftStore {

    private val defaults get() = NSUserDefaults.standardUserDefaults

    actual fun loadAll(): Map<ULong, PersistedDraft> =
        com.netonstream.privchat.ui.PrivChat.currentUserId.value?.let { loadFor(it) }.orEmpty()

    internal actual fun loadFor(owner: ULong): Map<ULong, PersistedDraft> {
        val dict = defaults.dictionaryRepresentation()
        val out = HashMap<ULong, PersistedDraft>()
        for ((rawKey, rawValue) in dict) {
            val key = rawKey as? String ?: continue
            if (!key.startsWith(draftPrefix(owner))) continue
            val id = key.removePrefix(draftPrefix(owner)).toULongOrNull() ?: continue
            val value = rawValue as? String ?: continue
            out[id] = decodeDraft(value)
        }
        return out
    }

    actual fun save(channelId: ULong, draft: PersistedDraft?) {
        val owner = com.netonstream.privchat.ui.PrivChat.currentUserId.value ?: return
        saveFor(owner, channelId, draft)
    }

    internal actual fun saveFor(owner: ULong, channelId: ULong, draft: PersistedDraft?) {
        val key = "${draftPrefix(owner)}$channelId"
        if (isEmpty(draft)) {
            defaults.removeObjectForKey(key)
        } else {
            defaults.setObject(encodeDraft(draft!!), forKey = key)
        }
    }
}
