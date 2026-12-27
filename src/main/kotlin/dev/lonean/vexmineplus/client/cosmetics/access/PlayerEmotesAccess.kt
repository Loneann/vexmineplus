package dev.lonean.vexmineplus.client.cosmetics.access

import dev.lonean.vexmineplus.client.emotes.playback.EmoteController

interface PlayerEmotesAccess {
    fun `vexmineplus$emoteController`(): EmoteController = throw AssertionError("implemented by a mixin")
}
