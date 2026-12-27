@file:OptIn(ExperimentalOneConfigUiApi::class, ExperimentalDesignUiApi::class)

package dev.lonean.vexmineplus.client.gui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import net.minecraft.client.gui.screens.TitleScreen
import org.polyfrost.oneconfig.api.ui.v1.ChangelogSources
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.design.ui.ExperimentalDesignUiApi
import org.polyfrost.oneconfig.api.ui.v1.ModCardIcons
import org.polyfrost.oneconfig.api.ui.v1.ModSortModes
import org.polyfrost.oneconfig.api.ui.v1.OneConfigUI
import org.polyfrost.design.ui.components.ProvidePopupSounds
import org.polyfrost.oneconfig.api.ui.v1.page.OneConfigPage
import org.polyfrost.oneconfig.api.ui.v1.page.OneConfigPages
import org.polyfrost.oneconfig.api.ui.v1.page.PageGroup
import org.polyfrost.oneconfig.api.ui.v1.page.PageText
import org.polyfrost.design.ui.theme.PolyTheme
import org.polyfrost.oneconfig.internal.ui.screens.ModConfig
import dev.lonean.vexmineplus.VexminePlusConstants
import dev.lonean.vexmineplus.client.VexminePlusConfig
import dev.lonean.vexmineplus.client.features.DefaultModOrder
import dev.lonean.vexmineplus.client.gui.lobbyshell.LobbyPage
import dev.lonean.vexmineplus.client.gui.screens.settings.SettingsMemory
import dev.lonean.vexmineplus.client.utils.ClientPlatform

object VexminePlusOneConfigIntegration {
    private const val MODS_PAGE = "oneconfig:mods"
    private const val BRAND_LOGO = "assets/vexmineplus/brand/vexmineclient.svg"
    private const val BRAND_ICON = "/assets/vexmineplus/mainmenu/logo.svg"
    private const val MOD_ICONS = "assets/vexmineplus/modicons/"
    private const val VEXMINECLIENT_GROUP_ORDER = 150

    private val modIcons = setOf(
        "betterhurtcam", "betternightvision", "betterscreens", "blur", "confirmdisconnect", "countdown", "crosshairtweaks",
        "custom-block-highlight", "droppeditemtweaks", "fastquit", "fovchanger", "freelook", "gammautils", "hotwire",
        "itemphysiclite", "lambdynlights", "lootbeams", "mountopacity", "numericalenchantments", "overlaytweaks", "polydium",
        "rendertweaks", "sciophobia", "scrolltweaks", "shaketweaks", "shieldstatus", "simplenickhider", "smoothskies", "tipper",
        "tooltipscroll", "waveycapes", "zoomify",
    )

    private val wardrobePage = object : OneConfigPage(
        "vexmineplus:wardrobe",
        PageText.translatable("vexmineplus.page.wardrobe", "Wardrobe"),
        "assets/vexmineplus/ico/stars.svg",
        PageGroup.PERSONALIZATION,
    ) {
        override val order: Int get() = 150

        @Composable
        override fun Content() = ProvidePopupSounds(false) { VexminePlusCosmeticsScreen() }
    }

    private val vexmineClientGroup = PageGroup.create(
        "vexmineplus:vexmineclient",
        PageText.translatable("vexmineplus.pagegroup.vexmineclient", "Vexmine Client"),
        VEXMINECLIENT_GROUP_ORDER,
    )

    private val sectionShown by lazy { mutableStateOf(VexminePlusConfig.oneConfigSection) }

    fun showSection(shown: Boolean) {
        sectionShown.value = shown
    }

    private class VexmineClientPageSpec(val slug: String, val file: String, val title: String, val icon: String)

    private class VexmineClientConfigPage(spec: VexmineClientPageSpec, override val order: Int, group: PageGroup) : OneConfigPage(
        "vexmineplus:vexmineclient/${spec.slug}",
        PageText.translatable("vexmineplus.page.vexmineclient.${spec.slug}", spec.title),
        spec.icon,
        group,
    ) {
        private val configId = "${VexminePlusConstants.ID}${spec.file}.json"

        override val showInSidebar: Boolean get() = sectionShown.value

        @Composable
        override fun Content() = ModConfig(configId)
    }

    private val vexmineClientPages: List<OneConfigPage> = listOf(
        VexmineClientPageSpec("general", "", "General", "settings"),
        VexmineClientPageSpec("cosmetics", "-cosmetics", "Cosmetics", "assets/vexmineplus/ico/stars.svg"),
        VexmineClientPageSpec("lobby", "-lobby", "Lobby", SOCIAL_ASSETS + "minecraft-block.svg"),
        VexmineClientPageSpec("mainmenu", "-mainmenu", "Main menu", "layers"),
        VexmineClientPageSpec("party", "-party", "Party", SOCIAL_ASSETS + "users-01.svg"),
        VexmineClientPageSpec("pause", "-pause", "Pause screen", SOCIAL_ASSETS + "pause-circle.svg"),
        VexmineClientPageSpec("screens", "-screens", "Screens", "cog"),
    ).mapIndexed { index, spec -> VexmineClientConfigPage(spec, index, vexmineClientGroup) }

    private val generalPage = vexmineClientPages.first()
    private val screensPage = vexmineClientPages.last()

    fun register() {
        if (OneConfigPages.byId(wardrobePage.id) == null) OneConfigPages.register(wardrobePage)
        vexmineClientPages.forEach { OneConfigPages.registerIfAbsent(it) }
        ModCardIcons.register { modId, defaultIcon -> modCardIcon(modId, defaultIcon) }
        ModSortModes.register(DefaultModOrder.recommendedMode)
        ChangelogSources.register(ModpackChangelog)
        PolyTheme.overrideLogo(BRAND_LOGO)
        // Newer than the OneConfig we compile against; it brands the HUD editor's centre mark
        val _ = runCatching {
            PolyTheme::class.java.getMethod("overrideBrandIcon", String::class.java).invoke(null, BRAND_ICON)
        }
    }

    @JvmStatic
    fun openCosmetics() = OneConfigUI.open(wardrobePage)

    fun openCosmeticsFromKeybind() {
        val screen = ClientPlatform.currentScreen()
        if (screen is VexminePlusLobbyScreen) {
            screen.showPage(LobbyPage.Wardrobe)
        } else if (screen == null || screen is TitleScreen || MainMenuReplacement.isMenu(screen)) {
            openCosmetics()
        }
    }

    @JvmStatic
    fun openMods() = OneConfigUI.open(MODS_PAGE)

    @JvmStatic
    fun openSettings() = OneConfigUI.open()

    @JvmStatic
    fun openVexmineClientSettings() = openReturning { OneConfigUI.open(generalPage) }

    @JvmStatic
    fun openScreensSettings() = openReturning { OneConfigUI.open(screensPage) }

    fun openSettingsReturning() = openReturning { OneConfigUI.open() }

    private fun openReturning(open: () -> Unit) {
        val host = ClientPlatform.currentScreen()?.takeUnless { OneConfigUI.isOneConfigScreen(it) }
        SettingsMemory.openReturningTo(host, open)
    }

    private fun modCardIcon(modId: String, defaultIcon: String?): String? {
        val id = when (val base = modId.replaceFirst(Regex("(v\\d+)?\\.(json|toml)$"), "")) {
            "fullbright", "polyfullbright" -> "gammautils"
            "legacy_waveycapes" -> "waveycapes"
            "tntcountdown" -> "countdown"
            "itemphysicliteconfig.mixins", "oitemphysic" -> "itemphysiclite"
            "hypixelautotip" -> "tipper"
            "lootbeams-oneconfig" -> "lootbeams"
            else -> base
        }
        if (id.startsWith("vexmineplus")) return MOD_ICONS + "vexmineplus.svg"
        return if (id in modIcons) "$MOD_ICONS$id.svg" else defaultIcon
    }
}
