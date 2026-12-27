package dev.lonean.vexmineplus.client

import dev.lonean.vexmineplus.client.lobby.StartupSounds
import dev.lonean.vexmineplus.libs.ktor.client.HttpClient
import dev.lonean.vexmineplus.libs.ktor.client.engine.cio.CIO
import dev.lonean.vexmineplus.libs.ktor.client.plugins.ClientRequestException
import dev.lonean.vexmineplus.libs.ktor.client.plugins.HttpRequestRetry
import dev.lonean.vexmineplus.libs.ktor.client.plugins.HttpResponseValidator
import dev.lonean.vexmineplus.libs.ktor.client.plugins.HttpTimeout
import dev.lonean.vexmineplus.libs.ktor.client.plugins.ServerResponseException
import dev.lonean.vexmineplus.libs.ktor.client.plugins.contentnegotiation.ContentNegotiation
import dev.lonean.vexmineplus.libs.ktor.client.plugins.defaultRequest
import dev.lonean.vexmineplus.libs.ktor.client.plugins.websocket.WebSockets
import dev.lonean.vexmineplus.libs.ktor.client.statement.bodyAsText
import dev.lonean.vexmineplus.libs.ktor.client.statement.request
import dev.lonean.vexmineplus.libs.ktor.http.HttpMethod
import dev.lonean.vexmineplus.libs.ktor.http.HttpStatusCode
import dev.lonean.vexmineplus.libs.ktor.http.Url
import dev.lonean.vexmineplus.libs.ktor.http.userAgent
import dev.lonean.vexmineplus.libs.ktor.serialization.kotlinx.json.json
import net.minecraft.client.Minecraft
import org.apache.logging.log4j.LogManager
import dev.lonean.vexmineplus.VexminePlusConstants
import dev.lonean.vexmineplus.client.cosmetics.CapeResolver
import dev.lonean.vexmineplus.client.cosmetics.CosmeticAssetCache
import dev.lonean.vexmineplus.client.cosmetics.CosmeticCatalog
import dev.lonean.vexmineplus.client.cosmetics.CosmeticLoadProgress
import dev.lonean.vexmineplus.client.cosmetics.CosmeticService
import dev.lonean.vexmineplus.client.cosmetics.CosmeticSync
import dev.lonean.vexmineplus.client.cosmetics.moments.Moments
import dev.lonean.vexmineplus.client.cosmetics.sets.DiscoveredBonuses
import dev.lonean.vexmineplus.client.featured.FeaturedServers
import dev.lonean.vexmineplus.client.features.AdaptiveBlurDefaults
import dev.lonean.vexmineplus.client.features.AdvancedModCards
import dev.lonean.vexmineplus.client.features.BadMods
import dev.lonean.vexmineplus.client.features.DefaultModOrder
import dev.lonean.vexmineplus.client.features.PylonRawInput
import dev.lonean.vexmineplus.client.features.DefaultSettings
import dev.lonean.vexmineplus.client.features.GenericModNames
import dev.lonean.vexmineplus.client.features.AfkProfiler
import dev.lonean.vexmineplus.client.features.JvmAdvisor
import dev.lonean.vexmineplus.client.features.PerfTelemetry
import dev.lonean.vexmineplus.client.features.StartupTimeNotice
import dev.lonean.vexmineplus.client.features.ModpackDiff
import dev.lonean.vexmineplus.client.features.OnboardingFeatures
import dev.lonean.vexmineplus.client.gui.PauseMenuPanel
import dev.lonean.vexmineplus.client.gui.VanillaMenuButton
import dev.lonean.vexmineplus.client.gui.WheelOverlay
import dev.lonean.vexmineplus.client.ping.PingReplay
import dev.lonean.vexmineplus.client.gui.pausescreen.PauseMediaHold
import dev.lonean.vexmineplus.client.gui.preview.PlayerPreviewRenderer
import dev.lonean.vexmineplus.client.host.HostWorldManager
import dev.lonean.vexmineplus.client.launcher.SessionAccounts
import dev.lonean.vexmineplus.client.launcher.SessionRefresh
import dev.lonean.vexmineplus.client.legal.LegalDocuments
import dev.lonean.vexmineplus.client.network.http.MinecraftLoginGate
import dev.lonean.vexmineplus.client.network.http.PolyAuthorization
import dev.lonean.vexmineplus.client.network.http.isSignInBlocked
import dev.lonean.vexmineplus.client.network.p2p.P2PSessionManager
import dev.lonean.vexmineplus.client.network.websocket.PolyConnection
import dev.lonean.vexmineplus.client.network.websocket.ServerboundPacket
import dev.lonean.vexmineplus.client.pets.PetManager
import dev.lonean.vexmineplus.client.privacy.PrivacyEnforcement
import dev.lonean.vexmineplus.client.privacy.PrivacyGate
import dev.lonean.vexmineplus.client.privacy.RichTextPrivacy
import dev.lonean.vexmineplus.client.social.DiscordLink
import dev.lonean.vexmineplus.client.social.FriendsRepository
import dev.lonean.vexmineplus.client.social.GroupsRepository
import dev.lonean.vexmineplus.client.social.SessionsRepository
import dev.lonean.vexmineplus.client.party.Parties
import dev.lonean.vexmineplus.client.party.PartyRepository
import dev.lonean.vexmineplus.client.stats.PlaySessions
import dev.lonean.vexmineplus.client.status.StatusPage
import dev.lonean.vexmineplus.client.utils.ClientPlatform
import dev.lonean.vexmineplus.client.utils.runSuspendCatching
import dev.lonean.vexmineplus.privacy.PrivacyConsent
import dev.lonean.vexmineplus.server.ServerIntegration
import java.io.IOException
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import dev.lonean.vexmineplus.client.gui.VexminePlusOneConfigIntegration
import dev.lonean.vexmineplus.client.gui.registerVexminePlusPixelIcons
import dev.lonean.vexmineplus.client.gui.screens.settings.VexmineClientSettingsPages
import dev.lonean.vexmineplus.client.gui.screens.settings.ArgentumSettingsPages
import dev.lonean.vexmineplus.client.gui.screens.settings.SodiumSettingsPages
import dev.lonean.vexmineplus.client.gui.widgets.ShellWidgetRegistry
import dev.lonean.vexmineplus.compat.GenderModCompat
import dev.lonean.vexmineplus.compat.NewProfileDefaults

//? if wwaypoints
//import dev.lonean.vexmineplus.compat.WWaypointsCompat
//? if > 1.8.9
import dev.lonean.vexmineplus.compat.WaveyCapesCompat

//? if >= 1.21.11 {
import dev.lonean.vexmineplus.client.gui.panorama.CustomPanorama
//?}

//? if < 1.21.4 && > 1.8.9
/*import dev.lonean.vexmineplus.client.lobby.LobbyPipelines*/

object VexminePlusClient {
    private val LOGGER = LogManager.getLogger(VexminePlusConstants.NAME)
    private val cosmeticsRefreshInProgress = AtomicBoolean(false)
    private val cosmeticsRefreshQueued = AtomicBoolean(false)

    private val EXCEPTION_HANDLER = CoroutineExceptionHandler { _, throwable ->
        LOGGER.error("Uncaught exception in VexminePlus coroutine", throwable)
    }

    @JvmField val SCOPE = CoroutineScope(SupervisorJob() + Dispatchers.Default + EXCEPTION_HANDLER)

    @JvmField val JSON = Json {
        prettyPrint = true
        isLenient = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @JvmField val HTTP = HttpClient(CIO) {
        defaultRequest {
            userAgent("${VexminePlusConstants.NAME}/${VexminePlusConstants.VERSION}")
        }

        install(ContentNegotiation) {
            json(JSON)
        }

        install(HttpTimeout) {
            connectTimeoutMillis = 15_000
            socketTimeoutMillis = 30_000
        }

        install(HttpRequestRetry) {
            maxRetries = 2
            retryIf { _, _ -> false }
            retryOnExceptionIf { request, cause ->
                cause is IOException && (request.method == HttpMethod.Get || request.method == HttpMethod.Head)
            }
            constantDelay(millis = 250, randomizationMs = 250)
        }

        install(WebSockets) {
            pingIntervalMillis = 15_000
        }

        install(PrivacyGate)

        HttpResponseValidator {
            validateResponse { response ->
                val status = response.status
                // Only 4xx and 5xx are failures 1xx like the 101 WebSocket upgrade and 3xx are not
                if (status.value < HttpStatusCode.BadRequest.value) return@validateResponse
                if (status == HttpStatusCode.Unauthorized) return@validateResponse
                if (response.request.url.host != apiHost()) return@validateResponse

                val text = runSuspendCatching { response.bodyAsText() }.getOrDefault("")
                throw if (status.value >= 500) {
                    ServerResponseException(response, text)
                } else {
                    ClientRequestException(response, text)
                }
            }
        }
    }

    private fun apiHost(): String? =
        runCatching { Url(VexminePlusConfig.apiUrl.url).host }.getOrNull()

    private inline fun step(name: String, block: () -> Unit) {
        runCatching(block).onFailure { error ->
            LOGGER.error("VexminePlus init step '{}' failed; continuing without it", name, error)
        }
    }

    fun initialize() {
        step("sentry") { VexminePlusSentry.initialize() }
        step("crash outcome tracker") { CrashOutcomeTracker.installHeartbeat() }
        step("crash log upload") { SCOPE.launch(Dispatchers.IO) { VexminePlusCrashLogUploader.uploadPending() } }
        step("pause screen config preload") { VexminePlusPauseConfig.preload() }
        step("lobby config preload") { VexminePlusLobbyConfig.preload() }
        step("party config preload") { VexminePlusPartyConfig.preload() }
        step("config preload") { VexminePlusConfig.preload() }
        step("server integration") { ServerIntegration.initialize() }
        step("socials keybind migration") { VexminePlusConfig.migrateSocialsKeybind() }
        step("window title") { VexmineClientWindowTitle.refresh() }
        step("main menu config preload") { VexminePlusMainMenuConfig.preload() }
        step("screens config preload") { VexminePlusScreensConfig.preload() }
        step("startup sounds") { StartupSounds.prepare() }
        step("cosmetics config preload") { VexminePlusCosmeticsConfig.preload() }
        step("pylon raw input") { PylonRawInput.initialize() }
        step("controller actions") { VexminePlusControllers.initialize() }
        step("privacy enforcement") { PrivacyEnforcement.initialize() }
        step("legal documents") {
            if (PrivacyConsent.state() == PrivacyConsent.State.ACCEPTED && !PrivacyConsent.managedByLauncher) {
                SCOPE.launch(Dispatchers.IO) { LegalDocuments.load() }
            }
        }
        step("rich text privacy") { RichTextPrivacy.warmUp() }
        step("default settings") { DefaultSettings.initialize() }
        step("new profile defaults") { NewProfileDefaults.initialize() }
        step("pixel icons") { registerVexminePlusPixelIcons() }
        step("oneconfig ui") { VexminePlusOneConfigIntegration.register() }
        step("sodium settings") { SodiumSettingsPages.register() }
        step("argentum settings") { ArgentumSettingsPages.register() }
        step("vexmineclient settings") { VexmineClientSettingsPages.register() }
        step("widgets") { ShellWidgetRegistry.registerBuiltIns() }
        step("default mod order") { DefaultModOrder.initialize() }
        step("advanced mod cards") { AdvancedModCards.initialize() }
        step("mod order refresh") { DefaultModOrder.refresh() }
        step("generic mod names") { GenericModNames.initialize() }
        step("onboarding") { OnboardingFeatures.initialize() }
        //? if < 1.21.4 && > 1.8.9
        /*step("lobby shaders") { LobbyPipelines.register() }*/
        step("adaptive blur") { AdaptiveBlurDefaults.initialize() }
        step("jvm advisor") { JvmAdvisor.initialize() }
        step("performance telemetry") { PerfTelemetry.initialize() }
        step("afk profiler") { AfkProfiler.initialize() }
        step("startup time notice") { StartupTimeNotice.register() }
        step("modpack diff") { ModpackDiff.logAsync() }
        step("bad mods") { BadMods.checkAsync() }
        step("login gate") { MinecraftLoginGate.register() }
        step("session refresh") { SessionRefresh.register() }
        step("featured servers") { FeaturedServers.warmUp() }
        step("status page") { StatusPage.start() }
        step("moments") { Moments.initialize() }
        step("gender mod compat") { GenderModCompat.initialize() }
        //? if wwaypoints
        //step("wwaypoints compat") { WWaypointsCompat.initialize() }
        //? if > 1.8.9
        step("wavey capes compat") { WaveyCapesCompat.register() }

        //? if >= 1.21.1 || = 1.8.9
        step("early init CosmeticSync") { CosmeticSync.earlyInitialize() }
        step("early init FriendsRepository") { FriendsRepository.earlyInitialize() }
        step("early init GroupsRepository") { GroupsRepository.earlyInitialize() }
        // global chat is disabled for now
        // step("early init GlobalChatRepository") { GlobalChatRepository.earlyInitialize() }
        step("early init SessionsRepository") { SessionsRepository.earlyInitialize() }
        step("early init P2PSessionManager") { P2PSessionManager.earlyInitialize() }
        step("parties") { Parties.initialize() }
        step("wheel replay") { WheelOverlay.registerReplay() }
        step("ping replay") { PingReplay.register() }
        step("cape refresh") { CapeResolver.register() }

        //? if >= 1.21.1 || = 1.8.9
        step("pets") { PetManager.register() }
        //? if = 1.21.1 || >= 1.21.8
        step("player preview") { PlayerPreviewRenderer.initialize() }
        step("vanilla menu button") { VanillaMenuButton.register() }
        step("pause menu panel") { PauseMenuPanel.register() }
        step("pause media") { PauseMediaHold.initialize() }

        step("websocket") {
            PolyConnection.initialize {
                LOGGER.info("Connected to VexminePlus WebSocket server.")

                SCOPE.launch {
                    PolyConnection.sendPacket(ServerboundPacket.GetActiveCosmetics(ClientPlatform.localPlayerUuid().toString()))
                    CosmeticSync.syncPetPreferences()
                    //? if >= 1.21.1 || = 1.8.9
                    CosmeticSync.resubscribeVisiblePlayers()
                    if (Minecraft.getInstance().player != null) {
                        refreshCosmetics()
                    }

                    FriendsRepository.refreshAll()
                    GroupsRepository.refreshGroups()
                    // GlobalChatRepository.refreshHistory() // Global chat is disabled for now.
                    SessionsRepository.refreshIncoming()
                    PartyRepository.refresh()
                    DiscordLink.refresh()
                }
            }
        }

        step("session accounts") { SessionAccounts.capture() }
        step("play sessions") { PlaySessions.initialize() }

        step("cosmetics prefetch") { refreshCosmetics() }
        step("commands") { VexminePlusCommands.register() }
        step("host world") { HostWorldManager.registerLanPublishHook() }
        //? if >= 1.21.11
        step("panorama") { CustomPanorama.initialize() }
    }

    // Full reset of auth caches and API data
    fun refresh() {
        if (!PrivacyConsent.allowsOnlineServices()) return
        LOGGER.info("Refreshing VexminePlus Client...")

        SCOPE.launch {
            runSuspendCatching { PolyAuthorization.reset() }

            val _ = runCatching {
                CosmeticCatalog.reset()
                CosmeticAssetCache.reset()
            }
            val _ = runCatching { DiscoveredBonuses.syncAccount() }

            val _ = runCatching { PolyConnection.reconnect() }
            val _ = runCatching { P2PSessionManager.reconnect() }
            val _ = runCatching { FeaturedServers.refresh(force = true) }

            refreshCosmeticsInternal()
        }
    }

    // Refetches cosmetics without wiping auth or caches
    fun refreshCosmetics() {
        if (!PrivacyConsent.allowsOnlineServices()) return
        if (!cosmeticsRefreshInProgress.compareAndSet(false, true)) {
            cosmeticsRefreshQueued.set(true)
            return
        }

        SCOPE.launch {
            try {
                do refreshCosmeticsInternal() while (cosmeticsRefreshQueued.getAndSet(false))
            } finally {
                cosmeticsRefreshInProgress.set(false)
            }
            if (cosmeticsRefreshQueued.get()) refreshCosmetics()
        }
    }

    // Covers a command running before the join refresh finishes
    fun refreshCosmeticsIfNeeded() {
        if (!PrivacyConsent.allowsOnlineServices()) return
        if (CosmeticCatalog.ownedIds().isNotEmpty() || CosmeticCatalog.allDefinitions().isNotEmpty()) {
            CosmeticLoadProgress.markLoaded()
            return
        }
        refreshCosmetics()
    }

    private suspend fun refreshCosmeticsInternal() {
        LOGGER.info("Refreshing cosmetics catalog and player data...")
        CosmeticLoadProgress.beginRefresh()

        try {
            runSuspendCatching { CosmeticCatalog.refreshCatalog() }
                .onFailure { LOGGER.error("Cosmetic catalog refresh failed", it) }
            runSuspendCatching { CosmeticCatalog.refreshPlayer().getOrThrow() }
                .onFailure { if (!it.isSignInBlocked()) LOGGER.error("Player cosmetics refresh failed", it) }
            //? if >= 1.21.1 {
            runSuspendCatching { CosmeticService.syncLocalActive() }
                .onFailure { LOGGER.error("Local active cosmetics sync failed", it) }
            //?} else {
            /*CosmeticCatalog.applyRemoteEquipped(ClientPlatform.localPlayerUuid(), CosmeticCatalog.localEquipped().equipped)
            runCatching { CosmeticSync.applyLocalActiveFromCatalog() }
                .onFailure { LOGGER.error("Local active cosmetics apply failed", it) }
            CosmeticService.syncLocalPalettes()
            *///?}
        } finally {
            CosmeticLoadProgress.onMetadataComplete()
        }
    }
}
