package dev.lonean.vexmineplus.client.privacy

import dev.lonean.vexmineplus.Endpoints
import dev.lonean.vexmineplus.libs.ktor.client.plugins.api.createClientPlugin
import dev.lonean.vexmineplus.libs.ktor.http.Url
import dev.lonean.vexmineplus.client.VexminePlusConfig
import dev.lonean.vexmineplus.privacy.PrivacyConsent

class OnlineServicesDisabledException(url: String) : IllegalStateException(
    "VexminePlus online features are disabled (Terms of Service / Privacy Policy not accepted): $url",
) {
    override fun fillInStackTrace(): Throwable = this
}

fun isGatedHost(host: String, backendHost: String?): Boolean {
    val normalized = host.lowercase().trimEnd('.')
    if (normalized == backendHost?.lowercase()?.trimEnd('.')) return true
    return Endpoints.GATED_DOMAINS.any { normalized == it || normalized.endsWith(".$it") }
}

private fun backendHost(): String? =
    runCatching { Url(VexminePlusConfig.apiUrl.url).host }.getOrNull()

val PrivacyGate = createClientPlugin("VexminePlusPrivacyGate") {
    onRequest { request, _ ->
        if (!isGatedHost(request.url.host, backendHost())) return@onRequest
        if (!PrivacyConsent.allowsOnlineServices()) {
            throw OnlineServicesDisabledException(request.url.buildString())
        }
    }
}
