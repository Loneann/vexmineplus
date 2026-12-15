package dev.lonean.vexmineplus.client.network.http

import dev.lonean.vexmineplus.libs.ktor.client.request.parameter
import dev.lonean.vexmineplus.libs.ktor.client.request.setBody
import dev.lonean.vexmineplus.libs.ktor.http.ContentType
import dev.lonean.vexmineplus.libs.ktor.http.contentType
import dev.lonean.vexmineplus.client.VexminePlusClient
import dev.lonean.vexmineplus.client.VexminePlusConfig
import dev.lonean.vexmineplus.client.network.http.responses.GlobalChatMessage
import dev.lonean.vexmineplus.client.network.http.responses.SendGlobalChatMessageRequest

object GlobalChatApi {
    suspend fun history(before: Long? = null, limit: Long? = null): Result<List<GlobalChatMessage>> =
        VexminePlusClient.HTTP.getBodyAuthorized("${VexminePlusConfig.apiUrl}/chat/global") {
            if (before != null) parameter("before", before)
            if (limit != null) parameter("limit", limit)
        }

    suspend fun send(content: String): Result<GlobalChatMessage> =
        VexminePlusClient.HTTP.postBodyAuthorized("${VexminePlusConfig.apiUrl}/chat/global") {
            contentType(ContentType.Application.Json)
            setBody(SendGlobalChatMessageRequest(content))
        }
}
