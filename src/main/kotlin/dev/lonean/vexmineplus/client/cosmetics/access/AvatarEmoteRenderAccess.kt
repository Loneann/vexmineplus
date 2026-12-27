package dev.lonean.vexmineplus.client.cosmetics.access

//? if > 1.8.9 {
import dev.lonean.vexmineplus.client.emotes.playback.EmoteController

interface AvatarEmoteRenderAccess {
    fun `vexmineplus$boundEmoteController`(): EmoteController = throw AssertionError("implemented by a mixin")

    fun `vexmineplus$bindEmoteController`(controller: EmoteController): Unit = throw AssertionError("implemented by a mixin")
}
//?}
