package dev.lonean.vexmineplus.client.gui

import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.TitleScreen
//? if > 1.8.9
import com.mojang.realmsclient.RealmsMainScreen
import dev.lonean.vexmineplus.client.MainMenuChoice
import dev.lonean.vexmineplus.client.VexminePlusConfig
import dev.lonean.vexmineplus.client.VexminePlusMainMenuConfig
import dev.lonean.vexmineplus.client.VexminePlusPauseConfig
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen
import dev.lonean.vexmineplus.client.gui.lobbyshell.LobbyPage
import dev.lonean.vexmineplus.client.gui.lobbyshell.onboardingPending
import dev.lonean.vexmineplus.client.gui.pausescreen.PauseScreenStyle
import dev.lonean.vexmineplus.client.gui.screens.servers.ServersShellScreen
import dev.lonean.vexmineplus.client.lobby.LOBBY_LOGGER
import dev.lonean.vexmineplus.client.lobby.LobbyScene
import dev.lonean.vexmineplus.client.utils.ClientPlatform

object MainMenuReplacement {
    private var playing = false
    private var lobbyFailed = false
    private var vanillaServerList = false

    internal fun choice(): MainMenuChoice {
        val chosen = VexminePlusMainMenuConfig.mainMenu
        return if (chosen == MainMenuChoice.LOBBY && lobbyFailed) MainMenuChoice.VANILLA else chosen
    }

    @JvmStatic
    fun lobbyUnavailable(): Boolean = lobbyFailed

    @JvmStatic
    fun enabled(): Boolean = choice() == MainMenuChoice.LOBBY

    @JvmStatic
    fun replacesTitleScreen(): Boolean = choice() != MainMenuChoice.VANILLA

    @JvmStatic
    fun isMenu(screen: Screen?): Boolean = screen is VexminePlusLobbyScreen || screen is VexminePlusMainMenuScreen

    @JvmStatic
    fun alreadyOpen(): Boolean = ClientPlatform.currentScreen().let { isMenu(it) || it is VexminePlusOnboardingScreen }

    @JvmStatic
    fun create(): Screen = when {
        choice() != MainMenuChoice.VEXMINEPLUS -> VexminePlusLobbyScreen()
        onboardingPending() -> VexminePlusOnboardingScreen()
        else -> VexminePlusMainMenuScreen()
    }

    @JvmStatic
    fun open() = ClientPlatform.setScreen(create())

    fun dismissVanillaOffer() {
        VexminePlusConfig.vanillaOfferDismissed = true
        VexminePlusConfig.save()
    }

    fun useVanillaOffer() {
        VexminePlusConfig.brandedStartup = false
        VexminePlusPauseConfig.pauseScreenStyle = PauseScreenStyle.VANILLA
        VexminePlusPauseConfig.save()
        dismissVanillaOffer()
        switchTo(MainMenuChoice.VEXMINEPLUS)
    }

    @JvmStatic
    fun switchToLobby() = switchTo(MainMenuChoice.LOBBY)

    @JvmStatic
    fun switchToVexminePlusMenu() = switchTo(MainMenuChoice.VEXMINEPLUS)

    @JvmStatic
    fun switchToVanilla() = switchTo(MainMenuChoice.VANILLA)

    private fun switchTo(choice: MainMenuChoice) {
        VexminePlusMainMenuConfig.mainMenu = choice
        VexminePlusMainMenuConfig.save()
        if (choice != MainMenuChoice.LOBBY) LobbyScene.stop()
        ClientPlatform.setScreen(if (replacesTitleScreen()) create() else TitleScreen())
    }

    fun fallBackToVanilla() {
        val (reason, cause) = runCatching { LobbyScene.failure() }.getOrElse { "unknown" to it }
        LOBBY_LOGGER.error("The lobby can't run because {}, using the vanilla title screen until the next launch", reason, cause)
        lobbyFailed = true
        LobbyScene.stop()
        ClientPlatform.setScreen(
            when {
                ClientPlatform.inWorld() -> null
                onboardingPending() -> VexminePlusOnboardingScreen()
                else -> TitleScreen()
            },
        )
    }

    fun openVanillaServerList(screen: JoinMultiplayerScreen) {
        vanillaServerList = true
        try {
            ClientPlatform.setScreen(screen)
        } finally {
            vanillaServerList = false
        }
    }

    private fun keepsVanillaServerList(): Boolean =
        vanillaServerList || ClientPlatform.currentScreen() is JoinMultiplayerScreen

    @JvmStatic
    fun replaceLists(screen: Screen?): Screen? {
        val inWorld = ClientPlatform.inWorld() && !LobbyScene.terrainActive()
        if (inWorld) playing = true
        val left = playing && !inWorld
        if (left && screen is TitleScreen) playing = false
        if (!enabled()) {
            if (inWorld || screen !is VexminePlusLobbyScreen) return screen
            playing = false
            LobbyScene.stop()
            return TitleScreen()
        }
        if (left && screen is VexminePlusLobbyScreen) {
            playing = false
            screen.showPage(LobbyPage.Home)
            return screen
        }
        if (inWorld) {
            if (screen?.javaClass != JoinMultiplayerScreen::class.java || keepsVanillaServerList()) return screen
            return ServersShellScreen(ClientPlatform.currentScreen())
        }
        //? if > 1.8.9 {
        if (left && screen is RealmsMainScreen) {
            playing = false
            return lobbyPage(LobbyPage.Home)
        }
        //?}
        when (screen?.javaClass) {
            JoinMultiplayerScreen::class.java -> {
                if (!left && keepsVanillaServerList()) return screen
                if (!left) return lobbyPage(LobbyPage.Multiplayer)
                playing = false
                return lobbyPage(LobbyPage.Home)
            }

            SelectWorldScreen::class.java -> return lobbyPage(LobbyPage.Singleplayer)
        }
        return screen
    }

    private fun lobbyPage(page: LobbyPage): Screen {
        val open = ClientPlatform.currentScreen() as? VexminePlusLobbyScreen ?: return VexminePlusLobbyScreen(page)
        open.showPage(page)
        return open
    }
}
