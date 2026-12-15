package dev.lonean.vexmineplus.client.network.http

import dev.lonean.vexmineplus.libs.ktor.client.request.setBody
import dev.lonean.vexmineplus.libs.ktor.http.ContentType
import dev.lonean.vexmineplus.libs.ktor.http.contentType
import dev.lonean.vexmineplus.client.VexminePlusClient
import dev.lonean.vexmineplus.client.VexminePlusConfig
import dev.lonean.vexmineplus.client.network.http.responses.BonusPreviewRequest
import dev.lonean.vexmineplus.client.network.http.responses.BonusPreviewResponse
import dev.lonean.vexmineplus.client.network.http.responses.BonusRef
import dev.lonean.vexmineplus.client.network.http.responses.DiscoveredBonus

object BonusApi {
    const val MAX_PREVIEW_ITEMS = 32

    suspend fun preview(cosmeticIds: Collection<Int>): Result<List<BonusRef>> {
        val ids = cosmeticIds.distinct()
        if (ids.isEmpty()) return Result.success(emptyList())
        if (ids.size > MAX_PREVIEW_ITEMS) {
            return Result.failure(IllegalArgumentException("At most $MAX_PREVIEW_ITEMS cosmetics can be previewed at once"))
        }
        return VexminePlusClient.HTTP.postBodyAuthorized<BonusPreviewResponse>("${VexminePlusConfig.apiUrl}/bonuses/preview") {
            contentType(ContentType.Application.Json)
            setBody(BonusPreviewRequest(ids))
        }.map { it.bonuses }
    }

    suspend fun discovered(): Result<List<DiscoveredBonus>> =
        VexminePlusClient.HTTP.getBodyAuthorized<List<DiscoveredBonus>>("${VexminePlusConfig.apiUrl}/bonuses/discovered")
}
