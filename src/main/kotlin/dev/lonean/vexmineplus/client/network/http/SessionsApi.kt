package dev.lonean.vexmineplus.client.network.http

import dev.lonean.vexmineplus.libs.ktor.client.request.setBody
import dev.lonean.vexmineplus.libs.ktor.http.ContentType
import dev.lonean.vexmineplus.libs.ktor.http.contentType
import dev.lonean.vexmineplus.VexminePlusConstants
import dev.lonean.vexmineplus.client.VexminePlusClient
import dev.lonean.vexmineplus.client.VexminePlusConfig
import dev.lonean.vexmineplus.client.network.http.responses.CreateSessionRequest
import dev.lonean.vexmineplus.client.network.http.responses.SessionInvite
import dev.lonean.vexmineplus.client.network.http.responses.SessionResponse
import dev.lonean.vexmineplus.client.network.http.responses.UpdateSessionRequest
import dev.lonean.vexmineplus.client.utils.runSuspendCatching

object SessionsApi {
    suspend fun create(eosSessionId: String? = null): Result<SessionResponse> =
        VexminePlusClient.HTTP.postBodyAuthorized("${VexminePlusConfig.apiUrl}/sessions") {
            contentType(ContentType.Application.Json)
            setBody(CreateSessionRequest(eosSessionId, VexminePlusConstants.MINECRAFT_VERSION, VexminePlusConstants.LOADER))
        }

    suspend fun updateEosSessionId(sessionId: String, eosSessionId: String): Result<SessionResponse> =
        VexminePlusClient.HTTP.patchBodyAuthorized("${VexminePlusConfig.apiUrl}/sessions/$sessionId") {
            contentType(ContentType.Application.Json)
            setBody(UpdateSessionRequest(eosSessionId))
        }

    suspend fun close(sessionId: String): Result<Unit> = runSuspendCatching {
        VexminePlusClient.HTTP.deleteAuthorized("${VexminePlusConfig.apiUrl}/sessions/$sessionId")
        Unit
    }

    suspend fun invite(sessionId: String, player: String): Result<SessionInvite> =
        VexminePlusClient.HTTP.postBodyAuthorized("${VexminePlusConfig.apiUrl}/sessions/$sessionId/invites/$player")

    suspend fun incomingInvites(): Result<List<SessionInvite>> =
        VexminePlusClient.HTTP.getBodyAuthorized("${VexminePlusConfig.apiUrl}/sessions/invites/incoming")

    suspend fun acceptInvite(inviteId: Int): Result<Unit> = runSuspendCatching {
        VexminePlusClient.HTTP.postAuthorized("${VexminePlusConfig.apiUrl}/sessions/invites/$inviteId/accept")
        Unit
    }

    suspend fun declineInvite(inviteId: Int): Result<Unit> = runSuspendCatching {
        VexminePlusClient.HTTP.postAuthorized("${VexminePlusConfig.apiUrl}/sessions/invites/$inviteId/decline")
        Unit
    }
}
