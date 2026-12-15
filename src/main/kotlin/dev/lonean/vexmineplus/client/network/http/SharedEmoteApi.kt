package dev.lonean.vexmineplus.client.network.http

import dev.lonean.vexmineplus.libs.ktor.client.request.setBody
import dev.lonean.vexmineplus.libs.ktor.client.statement.bodyAsText
import dev.lonean.vexmineplus.libs.ktor.http.ContentType
import dev.lonean.vexmineplus.libs.ktor.http.HttpMethod
import dev.lonean.vexmineplus.libs.ktor.http.contentType
import dev.lonean.vexmineplus.libs.ktor.http.isSuccess
import dev.lonean.vexmineplus.client.VexminePlusClient
import dev.lonean.vexmineplus.client.VexminePlusConfig
import dev.lonean.vexmineplus.client.network.http.responses.SharedEmotePrivacy
import dev.lonean.vexmineplus.client.network.http.responses.SharedEmotePrivacyBody
import dev.lonean.vexmineplus.client.utils.runSuspendCatching

object SharedEmoteApi {
    suspend fun privacy(): Result<SharedEmotePrivacy> =
        VexminePlusClient.HTTP.getBodyAuthorized<SharedEmotePrivacyBody>("${VexminePlusConfig.apiUrl}/account/shared-emote-privacy").map { it.privacy }

    suspend fun setPrivacy(privacy: SharedEmotePrivacy): Result<Unit> = runSuspendCatching {
        require(privacy != SharedEmotePrivacy.Unknown) { "Pick everyone, friends or nobody" }
        val response = VexminePlusClient.HTTP.requestAuthorized("${VexminePlusConfig.apiUrl}/account/shared-emote-privacy", HttpMethod.Put) {
            contentType(ContentType.Application.Json)
            setBody(SharedEmotePrivacyBody(privacy))
        }
        check(response.status.isSuccess()) { "HTTP ${response.status.value}: ${response.bodyAsText()}" }
    }
}
