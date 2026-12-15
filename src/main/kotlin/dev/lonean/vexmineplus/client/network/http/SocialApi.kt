package dev.lonean.vexmineplus.client.network.http

import dev.lonean.vexmineplus.client.VexminePlusClient
import dev.lonean.vexmineplus.client.VexminePlusConfig
import dev.lonean.vexmineplus.client.network.http.responses.BlockedPlayer
import dev.lonean.vexmineplus.client.network.http.responses.Friend
import dev.lonean.vexmineplus.client.network.http.responses.FriendRequest
import dev.lonean.vexmineplus.client.network.http.responses.RedeemReferralRequest
import dev.lonean.vexmineplus.client.network.http.responses.ReferralInfo
import dev.lonean.vexmineplus.client.network.http.responses.ReferralRedeemed
import dev.lonean.vexmineplus.client.utils.runSuspendCatching
import dev.lonean.vexmineplus.libs.ktor.client.request.setBody
import dev.lonean.vexmineplus.libs.ktor.http.ContentType
import dev.lonean.vexmineplus.libs.ktor.http.contentType

object SocialApi {
    suspend fun friendsPage(cursor: String?): Result<CursorPage<Friend>> =
        VexminePlusClient.HTTP.pageAuthorized("${VexminePlusConfig.apiUrl}/v1/social/friends", cursor)

    suspend fun removeFriend(player: String): Result<Unit> = runSuspendCatching {
        VexminePlusClient.HTTP.deleteAuthorized("${VexminePlusConfig.apiUrl}/social/friends/$player")
        Unit
    }

    suspend fun incomingRequestsPage(cursor: String?): Result<CursorPage<FriendRequest>> =
        VexminePlusClient.HTTP.pageAuthorized("${VexminePlusConfig.apiUrl}/v1/social/requests/incoming", cursor)

    suspend fun outgoingRequestsPage(cursor: String?): Result<CursorPage<FriendRequest>> =
        VexminePlusClient.HTTP.pageAuthorized("${VexminePlusConfig.apiUrl}/v1/social/requests/outgoing", cursor)

    suspend fun sendRequest(player: String): Result<FriendRequest?> =
        VexminePlusClient.HTTP.postBodyAuthorized("${VexminePlusConfig.apiUrl}/social/requests/$player")

    suspend fun acceptRequest(id: Int): Result<Unit> = runSuspendCatching {
        VexminePlusClient.HTTP.postAuthorized("${VexminePlusConfig.apiUrl}/social/requests/$id/accept")
        Unit
    }

    suspend fun declineRequest(id: Int): Result<Unit> = runSuspendCatching {
        VexminePlusClient.HTTP.postAuthorized("${VexminePlusConfig.apiUrl}/social/requests/$id/decline")
        Unit
    }

    suspend fun cancelRequest(id: Int): Result<Unit> = runSuspendCatching {
        VexminePlusClient.HTTP.deleteAuthorized("${VexminePlusConfig.apiUrl}/social/requests/$id")
        Unit
    }

    suspend fun blockedPage(cursor: String?): Result<CursorPage<BlockedPlayer>> =
        VexminePlusClient.HTTP.pageAuthorized("${VexminePlusConfig.apiUrl}/v1/social/blocked", cursor)

    suspend fun block(player: String): Result<Unit> = runSuspendCatching {
        VexminePlusClient.HTTP.postAuthorized("${VexminePlusConfig.apiUrl}/social/blocked/$player")
        Unit
    }

    suspend fun unblock(player: String): Result<Unit> = runSuspendCatching {
        VexminePlusClient.HTTP.deleteAuthorized("${VexminePlusConfig.apiUrl}/social/blocked/$player")
        Unit
    }

    suspend fun referral(): Result<ReferralInfo> =
        VexminePlusClient.HTTP.getBodyAuthorized("${VexminePlusConfig.apiUrl}/v1/social/referral")

    /** Befriends the code's owner. */
    suspend fun redeemReferral(code: String): Result<ReferralRedeemed> =
        VexminePlusClient.HTTP.postBodyAuthorized("${VexminePlusConfig.apiUrl}/v1/social/referral/redeem") {
            contentType(ContentType.Application.Json)
            setBody(RedeemReferralRequest(code))
        }
}
