package dev.lonean.vexmineplus.client.gui.screens

//? if > 1.8.9 {
import net.minecraft.client.gui.screens.Screen
//?} else {
/*import net.minecraft.client.gui.screen.Screen
*///?}
import dev.lonean.vexmineplus.client.VexminePlusScreensConfig
import dev.lonean.vexmineplus.client.MainMenuChoice
import dev.lonean.vexmineplus.client.gui.MainMenuReplacement
import dev.lonean.vexmineplus.client.gui.VexminePlusLobbyScreen
import dev.lonean.vexmineplus.client.gui.VexminePlusMainMenuScreen
import dev.lonean.vexmineplus.client.gui.pausescreen.VexmineClientPauseScreen
import dev.lonean.vexmineplus.client.gui.screens.connection.ConnectionRoutes
import dev.lonean.vexmineplus.client.gui.screens.packs.PackRoutes
import dev.lonean.vexmineplus.client.gui.screens.realms.RealmsRoutes
import dev.lonean.vexmineplus.client.gui.screens.settings.SettingsRoutes
import dev.lonean.vexmineplus.client.gui.screens.world.WorldRoutes
import dev.lonean.vexmineplus.client.gui.screens.worldoptions.WorldOptionsRoutes
import dev.lonean.vexmineplus.client.lobby.LobbyScene
import dev.lonean.vexmineplus.client.utils.ClientPlatform

enum class ScreenShell { Lobby, Menu, InGame }

class Routed(val screen: Screen?, val consumed: Boolean) {
    companion object {
        fun show(screen: Screen?) = Routed(screen, false)
        val Consumed = Routed(null, true)
    }
}

object ScreenRouter {
    @JvmStatic
    fun route(screen: Screen?): Routed {
        if (screen == null) WorldRoutes.forget()
        if (screen == null || screen is ShellScreen) return Routed.show(screen)
        WorldRoutes.wrapperOf(screen)?.let { return it }
        RealmsRoutes.wrapperOf(screen)?.let { return it }
        val current = ClientPlatform.currentScreen()
        val origin = originOf(current)
        val inLobby = origin == ScreenShell.Lobby
        val config = VexminePlusScreensConfig
        return (if (config.customSettings) SettingsRoutes.route(screen, origin) else null)
            ?: (if (config.customWorlds || inLobby) WorldRoutes.route(screen, origin) else null)
            ?: (if (config.customConnecting) ConnectionRoutes.route(screen, origin) else null)
            ?: (if (config.customSettings) PackRoutes.route(screen, origin) else null)
            ?: (if (config.customSettings) WorldOptionsRoutes.route(screen, origin) else null)
            ?: (if (config.customRealms) RealmsRoutes.route(screen, origin) else null)
            ?: Routed.show(screen)
    }

    fun originOf(current: Screen?): ScreenShell? = when (current) {
        is VexminePlusLobbyScreen -> ScreenShell.Lobby
        is VexminePlusMainMenuScreen -> ScreenShell.Menu
        is VexmineClientPauseScreen -> ScreenShell.InGame
        is ShellScreen -> current.shell
        else -> null
    }

    fun contextShell(): ScreenShell =
        if (!inGame() && MainMenuReplacement.choice() == MainMenuChoice.LOBBY) ScreenShell.Lobby else fallbackShell()

    fun fallbackShell(): ScreenShell = if (inGame()) ScreenShell.InGame else ScreenShell.Menu

    private fun inGame(): Boolean = ClientPlatform.inWorld() && !LobbyScene.terrainActive()

    fun lobby(): VexminePlusLobbyScreen? = ClientPlatform.currentScreen() as? VexminePlusLobbyScreen
}
