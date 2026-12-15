package dev.lonean.vexmineplus.client.network.http

import dev.lonean.vexmineplus.client.VexminePlusClient
import dev.lonean.vexmineplus.client.VexminePlusConfig
import dev.lonean.vexmineplus.client.network.http.responses.EventGrant
import dev.lonean.vexmineplus.client.network.http.responses.PlayerEvent
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object EventsApi {
    suspend fun active(): Result<List<PlayerEvent>> =
        VexminePlusClient.HTTP.getBodyAuthorized("${VexminePlusConfig.apiUrl}/v1/events")

    suspend fun claim(eventId: Int, slot: String): Result<EventGrant> =
        VexminePlusClient.HTTP.postBodyAuthorized("${VexminePlusConfig.apiUrl}/v1/events/$eventId/claim/${URLEncoder.encode(slot, StandardCharsets.UTF_8.name()).replace("+", "%20")}")
}
