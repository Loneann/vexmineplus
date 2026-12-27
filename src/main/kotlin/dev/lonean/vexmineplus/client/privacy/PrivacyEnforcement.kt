package dev.lonean.vexmineplus.client.privacy

import org.apache.logging.log4j.LogManager
import org.polyfrost.oneconfig.api.config.v1.ConfigManager
import dev.lonean.vexmineplus.client.VexminePlusClient
import dev.lonean.vexmineplus.client.VexminePlusConfig
import dev.lonean.vexmineplus.client.VexminePlusSentry
import dev.lonean.vexmineplus.client.featured.FeaturedServers
import dev.lonean.vexmineplus.client.features.BadMods
import dev.lonean.vexmineplus.client.network.p2p.P2PSessionManager
import dev.lonean.vexmineplus.client.network.websocket.PolyConnection
import dev.lonean.vexmineplus.privacy.PrivacyConsent
import java.util.concurrent.atomic.AtomicBoolean

object PrivacyEnforcement {
    private val LOGGER = LogManager.getLogger("VexminePlus/Privacy")

    private val syncing = AtomicBoolean(false)

    private val bootstrapped = AtomicBoolean(false)

    fun initialize() {
        ConfigManager.addProfileChangeListener(ProfileSwitch)
        syncConfig()
    }

    // Consent belongs to the game directory, not to a OneConfig profile
    private object ProfileSwitch : ConfigManager.ProfileChangeListener {
        override fun onProfileChanged(newProfile: String) = Unit

        override fun onProfileOperationFinished() {
            syncConfig()
            FeaturedServers.applyConsent()
        }
    }

    fun apply() {
        val allowed = PrivacyConsent.allowsOnlineServices()
        LOGGER.info(
            "Applying privacy consent: state={}, launcherManaged={}, onlineServices={}",
            PrivacyConsent.state(),
            PrivacyConsent.managedByLauncher,
            if (allowed) "enabled" else "disabled",
        )
        applyCrashReports()
        PolyConnection.applyConsent()
        P2PSessionManager.applyConsent()
        FeaturedServers.applyConsent()

        if (allowed) {
            if (bootstrapped.compareAndSet(false, true)) {
                LOGGER.info("Consent granted; bootstrapping VexminePlus online services.")
                VexminePlusClient.refreshCosmetics()
            }
            BadMods.checkAsync()
        } else {
            bootstrapped.set(false)
        }
    }

    private fun applyCrashReports() {
        if (PrivacyConsent.allowsCrashReports()) VexminePlusSentry.initialize() else VexminePlusSentry.shutdown()
    }

    fun syncConfig() {
        syncing.set(true)
        try {
            VexminePlusConfig.acceptedLegalTerms = PrivacyConsent.allowsOnlineServices()
            VexminePlusConfig.crashReports = PrivacyConsent.crashReportsEnabled()
        } finally {
            syncing.set(false)
        }
    }

    fun onConfigChanged(accepted: Boolean) {
        if (syncing.get() || ConfigManager.isRebindingProfiles()) return
        if (accepted == PrivacyConsent.allowsOnlineServices()) return
        if (accepted) PrivacyConsent.accept() else PrivacyConsent.decline()
        apply()
    }

    fun onCrashReportsChanged(enabled: Boolean) {
        if (syncing.get() || ConfigManager.isRebindingProfiles()) return
        if (enabled == PrivacyConsent.crashReportsEnabled()) return
        PrivacyConsent.setCrashReportsEnabled(enabled)
        applyCrashReports()
    }

    fun acceptDocuments(terms: Int, privacy: Int) {
        PrivacyConsent.accept(terms, privacy)
        syncConfig()
        apply()
    }
}
