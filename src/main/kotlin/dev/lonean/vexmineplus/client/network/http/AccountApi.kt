package dev.lonean.vexmineplus.client.network.http

import dev.lonean.vexmineplus.libs.ktor.client.plugins.ClientRequestException
import dev.lonean.vexmineplus.libs.ktor.client.plugins.ServerResponseException
import dev.lonean.vexmineplus.libs.ktor.client.request.setBody
import dev.lonean.vexmineplus.libs.ktor.client.statement.bodyAsText
import dev.lonean.vexmineplus.libs.ktor.http.ContentType
import dev.lonean.vexmineplus.libs.ktor.http.HttpMethod
import dev.lonean.vexmineplus.libs.ktor.http.HttpStatusCode
import dev.lonean.vexmineplus.libs.ktor.http.contentType
import dev.lonean.vexmineplus.libs.ktor.http.isSuccess
import dev.lonean.vexmineplus.client.VexminePlusClient
import dev.lonean.vexmineplus.client.VexminePlusConfig
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import dev.lonean.vexmineplus.client.network.http.responses.LinkedAccountInfo
import dev.lonean.vexmineplus.client.network.http.responses.PlayerStatus
import dev.lonean.vexmineplus.client.network.http.responses.PlayerStatusBody
import dev.lonean.vexmineplus.client.network.http.responses.StartLinkResponse
import dev.lonean.vexmineplus.client.utils.runSuspendCatching

@Serializable
private data class LinkPuidRequest(@SerialName("product_user_id") val productUserId: String)

object AccountApi {
    suspend fun linkPuid(productUserId: String): Result<Unit> = runSuspendCatching {
        VexminePlusClient.HTTP.postAuthorized("${VexminePlusConfig.apiUrl}/account/link-puid") {
            contentType(ContentType.Application.Json)
            setBody(LinkPuidRequest(productUserId))
        }
        Unit
    }

    suspend fun status(): Result<PlayerStatus> =
        VexminePlusClient.HTTP.getBodyAuthorized<PlayerStatusBody>("${VexminePlusConfig.apiUrl}/account/status").map { it.status }

    suspend fun setStatus(status: PlayerStatus): Result<Unit> = runSuspendCatching {
        val response = VexminePlusClient.HTTP.requestAuthorized("${VexminePlusConfig.apiUrl}/account/status", HttpMethod.Put) {
            contentType(ContentType.Application.Json)
            setBody(PlayerStatusBody(status))
        }
        check(response.status.isSuccess()) { "HTTP ${response.status.value}: ${response.bodyAsText()}" }
    }

    suspend fun links(): Result<List<LinkedAccountInfo>> =
        VexminePlusClient.HTTP.getBodyAuthorized<List<LinkedAccountInfo>>("${VexminePlusConfig.apiUrl}/account/links")

    suspend fun startDiscordLink(): Result<String> =
        VexminePlusClient.HTTP.postBodyAuthorized<StartLinkResponse>("${VexminePlusConfig.apiUrl}/account/links/discord").map { it.url }

    suspend fun unlink(provider: String): Result<Unit> = runSuspendCatching {
        val response = VexminePlusClient.HTTP.deleteAuthorized("${VexminePlusConfig.apiUrl}/account/links/$provider")
        if (!response.status.isSuccess() && response.status != HttpStatusCode.NotFound) {
            val text = response.bodyAsText()
            throw if (response.status.value >= 500) ServerResponseException(response, text) else ClientRequestException(response, text)
        }
    }
}
