package dev.lonean.vexmineplus.client.network.eos

import dev.lonean.vexmineplus.Endpoints
import dev.lonean.vexmineplus.VexminePlusConstants
import dev.lonean.vexmineplus.client.VexminePlusConfig
import java.util.Properties

object EosConstants {
    const val PRODUCT_NAME: String = "VexminePlus"
    const val PRODUCT_VERSION: String = "1.0"
}

/**
 * An Epic Online Services app. The credentials are not in the source: the build writes them
 * into `vexmineplus-secrets.properties` from the Gradle properties / environment variables
 * `vexmineplus.eos.<mode>.productId` (`VEXMINEPLUS_EOS_<MODE>_PRODUCT_ID`) and the same for
 * `sandboxId`, `deploymentId`, `clientId` and `clientSecret`, where mode is `production` or
 * `testing`. A build without them has no EOS app, so world hosting, P2P and party voice are off.
 */
data class EosMode(
    val name: String,
    val productId: String,
    val sandboxId: String,
    val deploymentId: String,
    val clientId: String,
    val clientSecret: String,
) {
    override fun toString(): String = name

    companion object {
        private val BUILD: Properties = Properties().apply {
            EosMode::class.java.getResourceAsStream("/vexmineplus-secrets.properties")?.use(::load)
        }

        private fun load(mode: String): EosMode? {
            fun key(field: String) = BUILD.getProperty("eos.$mode.$field")?.trim()?.takeIf { it.isNotEmpty() }
            return EosMode(
                name = mode.uppercase(),
                productId = key("productId") ?: return null,
                sandboxId = key("sandboxId") ?: return null,
                deploymentId = key("deploymentId") ?: return null,
                clientId = key("clientId") ?: return null,
                clientSecret = key("clientSecret") ?: return null,
            )
        }

        val PRODUCTION: EosMode? = load("production")
        val TESTING: EosMode? = load("testing")

        /** The app to use, or null when this build has no EOS credentials */
        val current: EosMode?
            get() = when (System.getProperty("vexmineplus.eosMode")?.trim()?.lowercase()) {
                "production" -> PRODUCTION

                "testing" -> TESTING

                else -> {
                    val testing = VexminePlusConstants.IS_TESTER || VexminePlusConfig.apiUrl.url == Endpoints.PLUS_BACKEND_STAGING
                    if (testing) TESTING ?: PRODUCTION else PRODUCTION
                }
            }
    }
}
