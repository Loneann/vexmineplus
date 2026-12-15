package dev.lonean.vexmineplus.test

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.polyfrost.oneconfig.api.config.v1.ConfigManager
import dev.lonean.vexmineplus.VexminePlusConstants
import dev.lonean.vexmineplus.client.MainMenuChoice
import dev.lonean.vexmineplus.client.MainMenuFpsLimitMode
import dev.lonean.vexmineplus.client.VexminePlusCosmeticsConfig
import dev.lonean.vexmineplus.client.VexminePlusLobbyConfig
import dev.lonean.vexmineplus.client.VexminePlusMainMenuConfig
import dev.lonean.vexmineplus.client.lobby.LobbyTime
import dev.lonean.vexmineplus.client.pets.PetPlay
import java.nio.file.Files

class ConfigSplitMigrationTest {

    private companion object {
        val LEGACY_CONFIG = """
            {
                "useVanillaMainMenu": true,
                "hideMainMenuSocial": true,
                "hideMainMenuQuickplay": true,
                "mainMenuFpsLimitMode": {
                    "class": "dev.lonean.vexmineplus.client.MainMenuFpsLimitMode",
                    "value": "CUSTOM"
                },
                "lobbyTime": "not a time at all",
                "mainMenuFpsLimit": 120,
                "panoramaInAllMenus": false,
                "customPanorama": false,
                "hideHeadCosmeticsWithHelmet": true,
                "hideFeetCosmeticsWithBoots": false,
                "petInteractions": false,
                "showChatEmoji": false
            }
        """.trimIndent()

        @JvmStatic
        @BeforeAll
        fun migrate() {
            val folder = ConfigManager.active().folder
            Files.createDirectories(folder)
            Files.write(folder.resolve("${VexminePlusConstants.ID}.json"), LEGACY_CONFIG.toByteArray())
            Files.deleteIfExists(folder.resolve("${VexminePlusConstants.ID}-mainmenu.json"))
            Files.deleteIfExists(folder.resolve("${VexminePlusConstants.ID}-cosmetics.json"))
            Files.deleteIfExists(folder.resolve("${VexminePlusConstants.ID}-lobby.json"))

            VexminePlusMainMenuConfig.preload()
            VexminePlusCosmeticsConfig.preload()
        }
    }

    @Test
    fun `main menu options are carried over`() {
        assertEquals(MainMenuChoice.LOBBY, VexminePlusMainMenuConfig.mainMenu)
        assertTrue(VexminePlusMainMenuConfig.hideMainMenuSocial)
        assertTrue(VexminePlusMainMenuConfig.hideMainMenuQuickplay)
        assertEquals(MainMenuFpsLimitMode.CUSTOM, VexminePlusMainMenuConfig.mainMenuFpsLimitMode)
        assertEquals(120, VexminePlusMainMenuConfig.mainMenuFpsLimit)
        assertFalse(VexminePlusMainMenuConfig.panoramaInAllMenus)
        assertFalse(VexminePlusMainMenuConfig.customPanorama)
    }

    @Test
    fun `cosmetics options are carried over`() {
        assertTrue(VexminePlusCosmeticsConfig.hideHeadCosmeticsWithHelmet)
        assertFalse(VexminePlusCosmeticsConfig.hideFeetCosmeticsWithBoots)
    }

    @Test
    fun `a turned off pet play switch becomes off`() {
        assertEquals(PetPlay.OFF, VexminePlusCosmeticsConfig.petPlay)
        assertTrue(VexminePlusCosmeticsConfig.migratedPetPlay)
    }

    @Test
    fun `options missing from the legacy config keep their default`() {
        assertFalse(VexminePlusMainMenuConfig.hideMainMenuRealms)
        assertFalse(VexminePlusMainMenuConfig.hideMainMenuModButtons)
    }

    /** One value the split config cannot read must not cost the options copied after it. */
    @Test
    fun `an unreadable value does not abort the rest of the migration`() {
        assertEquals(LobbyTime.CAPTURED, VexminePlusLobbyConfig.lobbyTime)
        assertFalse(VexminePlusMainMenuConfig.panoramaInAllMenus)
    }

    @Test
    fun `the migration only runs once`() {
        assertTrue(VexminePlusMainMenuConfig.migratedFromLegacyConfig)
        assertTrue(VexminePlusCosmeticsConfig.migratedFromLegacyConfig)

        val folder = ConfigManager.active().folder
        assertTrue(Files.exists(folder.resolve("${VexminePlusConstants.ID}-mainmenu.json")))
        assertTrue(Files.exists(folder.resolve("${VexminePlusConstants.ID}-cosmetics.json")))
    }
}
