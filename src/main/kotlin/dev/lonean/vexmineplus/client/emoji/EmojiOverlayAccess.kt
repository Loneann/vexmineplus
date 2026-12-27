package dev.lonean.vexmineplus.client.emoji

/**
 * Whether the chat screen shows emoji suggestions or the emoji picker, which cover the strip above the chat input.
 */
interface EmojiOverlayAccess {
    fun `vexmineplus$emojiOverlayOpen`(): Boolean = throw AssertionError("implemented by a mixin")
}
