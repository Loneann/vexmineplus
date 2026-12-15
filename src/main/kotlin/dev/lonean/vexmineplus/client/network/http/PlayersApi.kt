package dev.lonean.vexmineplus.client.network.http

import dev.lonean.vexmineplus.libs.ktor.client.plugins.ClientRequestException
import dev.lonean.vexmineplus.libs.ktor.client.request.setBody
import dev.lonean.vexmineplus.libs.ktor.http.ContentType
import dev.lonean.vexmineplus.libs.ktor.http.HttpStatusCode
import dev.lonean.vexmineplus.libs.ktor.http.contentType
import dev.lonean.vexmineplus.client.VexminePlusClient
import dev.lonean.vexmineplus.client.VexminePlusConfig
import dev.lonean.vexmineplus.client.network.http.responses.PlayerLookupResponse
import dev.lonean.vexmineplus.client.network.http.responses.ResolvePlayersRequest
import dev.lonean.vexmineplus.client.network.http.responses.ResolvePlayersResponse

object PlayersApi {
    suspend fun resolve(ids: List<String>): Result<Map<String, String>> =
        VexminePlusClient.HTTP.postBodyAuthorized<ResolvePlayersResponse>("${VexminePlusConfig.apiUrl}/players/resolve") {
            contentType(ContentType.Application.Json)
            setBody(ResolvePlayersRequest(ids))
        }.map { response -> response.players.associate { it.id to it.username } }

    suspend fun lookupByUsername(username: String): Result<String?> =
        VexminePlusClient.HTTP.getBodyAuthorized<PlayerLookupResponse>("${VexminePlusConfig.apiUrl}/players/by-username/$username")
            .map<String?, PlayerLookupResponse> { it.id }
            .recoverCatching { error ->
                if (error is ClientRequestException && error.response.status == HttpStatusCode.NotFound) {
                    null
                } else {
                    throw error
                }
            }
}
