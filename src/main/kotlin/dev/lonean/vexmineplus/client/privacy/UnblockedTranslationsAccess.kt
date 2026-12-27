package dev.lonean.vexmineplus.client.privacy

interface UnblockedTranslationsAccess {
    // what a blocked key translates to without the blocked mods' own translations, or null if nothing else translates it
    fun `vexmineplus$unblockedTranslation`(key: String): String? = throw AssertionError("implemented by a mixin")
}
