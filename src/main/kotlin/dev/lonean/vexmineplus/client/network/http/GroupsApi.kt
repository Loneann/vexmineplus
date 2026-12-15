package dev.lonean.vexmineplus.client.network.http

import dev.lonean.vexmineplus.libs.ktor.client.request.parameter
import dev.lonean.vexmineplus.libs.ktor.client.request.setBody
import dev.lonean.vexmineplus.libs.ktor.http.ContentType
import dev.lonean.vexmineplus.libs.ktor.http.contentType
import dev.lonean.vexmineplus.client.VexminePlusClient
import dev.lonean.vexmineplus.client.VexminePlusConfig
import dev.lonean.vexmineplus.client.network.http.responses.CreateGroupRequest
import dev.lonean.vexmineplus.client.network.http.responses.EditGroupMessageRequest
import dev.lonean.vexmineplus.client.network.http.responses.GroupMessage
import dev.lonean.vexmineplus.client.network.http.responses.GroupSummary
import dev.lonean.vexmineplus.client.network.http.responses.SendGroupMessageRequest
import dev.lonean.vexmineplus.client.social.ChatIdentity.applyActAs
import dev.lonean.vexmineplus.client.utils.runSuspendCatching

object GroupsApi {
    suspend fun listPage(cursor: String?): Result<CursorPage<GroupSummary>> =
        VexminePlusClient.HTTP.pageAuthorized("${VexminePlusConfig.apiUrl}/v1/groups", cursor) { applyActAs() }

    suspend fun delegations(): Result<List<String>> =
        VexminePlusClient.HTTP.getBodyAuthorized("${VexminePlusConfig.apiUrl}/groups/delegations")

    suspend fun openDirectMessage(player: String): Result<GroupSummary> =
        VexminePlusClient.HTTP.postBodyAuthorized("${VexminePlusConfig.apiUrl}/groups/dm/$player")

    suspend fun createGroup(name: String, members: List<String>): Result<GroupSummary> =
        VexminePlusClient.HTTP.postBodyAuthorized("${VexminePlusConfig.apiUrl}/groups") {
            contentType(ContentType.Application.Json)
            setBody(CreateGroupRequest(name, members))
        }

    suspend fun addMember(groupId: Int, player: String): Result<Unit> = runSuspendCatching {
        VexminePlusClient.HTTP.postAuthorized("${VexminePlusConfig.apiUrl}/groups/$groupId/members/$player")
        Unit
    }

    suspend fun removeMember(groupId: Int, player: String): Result<Unit> = runSuspendCatching {
        VexminePlusClient.HTTP.deleteAuthorized("${VexminePlusConfig.apiUrl}/groups/$groupId/members/$player")
        Unit
    }

    suspend fun messages(groupId: Int, before: Long? = null, limit: Long? = null): Result<List<GroupMessage>> =
        VexminePlusClient.HTTP.getBodyAuthorized("${VexminePlusConfig.apiUrl}/groups/$groupId/messages") {
            applyActAs()
            if (before != null) parameter("before", before)
            if (limit != null) parameter("limit", limit)
        }

    suspend fun sendMessage(groupId: Int, content: String, idempotencyKey: String? = null): Result<GroupMessage> =
        VexminePlusClient.HTTP.postBodyAuthorized("${VexminePlusConfig.apiUrl}/groups/$groupId/messages") {
            applyActAs()
            contentType(ContentType.Application.Json)
            setBody(SendGroupMessageRequest(content, idempotencyKey))
        }

    suspend fun editMessage(groupId: Int, messageId: Long, content: String): Result<GroupMessage> =
        VexminePlusClient.HTTP.patchBodyAuthorized("${VexminePlusConfig.apiUrl}/groups/$groupId/messages/$messageId") {
            applyActAs()
            contentType(ContentType.Application.Json)
            setBody(EditGroupMessageRequest(content))
        }

    suspend fun deleteMessage(groupId: Int, messageId: Long): Result<Unit> = runSuspendCatching {
        VexminePlusClient.HTTP.deleteAuthorized("${VexminePlusConfig.apiUrl}/groups/$groupId/messages/$messageId") { applyActAs() }
        Unit
    }

    suspend fun markRead(groupId: Int, messageId: Long): Result<Unit> = runSuspendCatching {
        VexminePlusClient.HTTP.postAuthorized("${VexminePlusConfig.apiUrl}/groups/$groupId/read/$messageId") { applyActAs() }
        Unit
    }

    suspend fun claim(groupId: Int): Result<GroupSummary> =
        VexminePlusClient.HTTP.postBodyAuthorized("${VexminePlusConfig.apiUrl}/groups/$groupId/claim") { applyActAs() }
}
