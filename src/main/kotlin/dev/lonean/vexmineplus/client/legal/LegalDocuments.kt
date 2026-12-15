package dev.lonean.vexmineplus.client.legal

import dev.lonean.vexmineplus.Endpoints
import dev.lonean.vexmineplus.libs.ktor.client.HttpClient
import dev.lonean.vexmineplus.libs.ktor.client.engine.cio.CIO
import dev.lonean.vexmineplus.libs.ktor.client.plugins.HttpTimeout
import dev.lonean.vexmineplus.libs.ktor.client.plugins.defaultRequest
import dev.lonean.vexmineplus.libs.ktor.client.request.get
import dev.lonean.vexmineplus.libs.ktor.client.statement.bodyAsText
import dev.lonean.vexmineplus.libs.ktor.http.userAgent
import net.fabricmc.loader.api.FabricLoader
import org.apache.logging.log4j.LogManager
import dev.lonean.vexmineplus.VexminePlusConstants
import dev.lonean.vexmineplus.client.VexminePlusClient
import java.io.File
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import dev.lonean.vexmineplus.client.utils.runSuspendCatching
import dev.lonean.vexmineplus.privacy.PrivacyConsent

@Serializable
data class LegalDocument(
    val version: Int = 1,
    @SerialName("privacy_version") val privacyVersion: Int? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    val terms: String = "",
    val privacy: String? = null,
    @SerialName("terms_url") val termsUrl: String? = null,
    @SerialName("privacy_url") val privacyUrl: String? = null,
) {
    val resolvedPrivacyVersion: Int get() = privacyVersion ?: version
    val resolvedTermsUrl: String get() = termsUrl?.takeIf { it.isNotBlank() } ?: LegalDocuments.TERMS_URL
    val resolvedPrivacyUrl: String get() = privacyUrl?.takeIf { it.isNotBlank() } ?: LegalDocuments.PRIVACY_URL
    val privacyBody: String? get() = privacy?.takeIf { it.isNotBlank() }
}

object LegalDocuments {
    const val TERMS_URL = Endpoints.TERMS
    const val PRIVACY_URL = Endpoints.PRIVACY

    private const val DOCUMENT_URL = Endpoints.DATA + Endpoints.DATA_DIR + "/tos.json"

    private val LOGGER = LogManager.getLogger("VexminePlus/Legal")

    private val client by lazy {
        HttpClient(CIO) {
            defaultRequest { userAgent("${VexminePlusConstants.NAME}/${VexminePlusConstants.VERSION}") }
            install(HttpTimeout) {
                connectTimeoutMillis = 10_000
                socketTimeoutMillis = 20_000
            }
        }
    }

    private val cacheFile: File
        get() = File(FabricLoader.getInstance().gameDir.toFile(), "vexmineplus/terms.json")

    suspend fun load(): Result<LegalDocument> {
        val remote = runSuspendCatching {
            val body = client.get(DOCUMENT_URL).bodyAsText()
            val document = VexminePlusClient.JSON.decodeFromString(LegalDocument.serializer(), body)
            require(document.terms.isNotBlank()) { "Terms document has no body" }
            cache(body)
            document
        }
        remote.onFailure { LOGGER.warn("Could not fetch the Terms of Service document; trying the cache", it) }
        return remote.recoverCatching { error ->
            cached() ?: throw error
        }.onSuccess { PrivacyConsent.publishedVersions(it.version, it.resolvedPrivacyVersion) }
    }

    private fun cache(body: String) {
        runCatching {
            val target = cacheFile
            target.parentFile?.mkdirs()
            target.writeText(body)
        }.onFailure { LOGGER.warn("Could not cache the Terms of Service document", it) }
    }

    private fun cached(): LegalDocument? = runCatching {
        cacheFile.takeIf { it.isFile }?.readText()?.let {
            VexminePlusClient.JSON.decodeFromString(LegalDocument.serializer(), it)
        }
    }.getOrNull()
}
