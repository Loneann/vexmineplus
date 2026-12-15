package dev.lonean.vexmineplus.client.network.http

import dev.lonean.vexmineplus.client.VexminePlusClient
import dev.lonean.vexmineplus.client.VexminePlusConfig
import dev.lonean.vexmineplus.client.network.http.responses.EventGrant
import dev.lonean.vexmineplus.client.network.http.responses.RedeemGiftCodeRequest
import dev.lonean.vexmineplus.libs.ktor.client.request.setBody
import dev.lonean.vexmineplus.libs.ktor.http.ContentType
import dev.lonean.vexmineplus.libs.ktor.http.contentType

object GiftCodesApi {
    suspend fun redeem(code: String): Result<List<EventGrant>> =
        VexminePlusClient.HTTP.postBodyAuthorized("${VexminePlusConfig.apiUrl}/v1/gift-codes/redeem") {
            contentType(ContentType.Application.Json)
            setBody(RedeemGiftCodeRequest(code))
        }
}
