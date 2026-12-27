package dev.lonean.vexmineplus.client.gui.pausescreen

interface ClientTranslationsAccess {
    // what a key translates to without server or world resource packs, or null if only those packs translate it
    fun `vexmineplus$clientTranslation`(key: String): String? = throw AssertionError("implemented by a mixin")
}
