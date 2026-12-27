package dev.lonean.vexmineplus.client.lobby

import net.minecraft.client.Minecraft
import org.polyfrost.oneconfig.internal.ui.sound.UiSounds
import dev.lonean.vexmineplus.client.VexminePlusLobbyConfig
import dev.lonean.vexmineplus.client.media.SystemMedia
import dev.lonean.vexmineplus.client.utils.ClientPlatform

object AmbienceQuiet {
    private const val CHECK_TICKS = 10

    private var ticks = 0
    private var watching = false

    @JvmStatic
    var quiet = false
        private set

    fun tick() {
        if (++ticks < CHECK_TICKS) return
        ticks = 0
        val watch = VexminePlusLobbyConfig.muteAmbienceDuringMedia && SystemMedia.supported() && menusOpen()
        if (watch != watching) {
            watching = watch
            if (watch) SystemMedia.acquire() else SystemMedia.release()
        }
        val now = VexminePlusLobbyConfig.lobbyMusicMuted || watching && SystemMedia.playing()
        if (now == quiet) return
        quiet = now
        val _ = runCatching { (UiSounds as Any as UiAmbienceAccess).`vexmineplus$setQuiet`(now) }
    }

    private fun menusOpen(): Boolean = Minecraft.getInstance().level == null || ClientPlatform.currentScreen() != null
}
