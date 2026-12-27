package dev.lonean.vexmineplus.client.cosmetics.outfits

import dev.lonean.vexmineplus.libs.ktor.client.plugins.ClientRequestException
import dev.lonean.vexmineplus.libs.ktor.client.plugins.ServerResponseException
import dev.lonean.vexmineplus.libs.ktor.client.request.setBody
import dev.lonean.vexmineplus.libs.ktor.http.ContentType
import dev.lonean.vexmineplus.libs.ktor.http.HttpMethod
import dev.lonean.vexmineplus.libs.ktor.http.HttpStatusCode
import dev.lonean.vexmineplus.libs.ktor.http.contentType
import kotlinx.serialization.json.JsonObject
import dev.lonean.vexmineplus.client.VexminePlusClient
import dev.lonean.vexmineplus.client.VexminePlusConfig
import dev.lonean.vexmineplus.client.cosmetics.MojangSkinException
import dev.lonean.vexmineplus.client.network.http.requestBodyAuthorized
import dev.lonean.vexmineplus.client.privacy.OnlineServicesDisabledException
import dev.lonean.vexmineplus.privacy.PrivacyConsent

internal object OutfitApi {
    const val PRIVACY_MESSAGE =
        "Outfits need the Terms of Service and Privacy Policy. Accept them under Privacy in the VexminePlus settings."
    private const val OFFLINE_MESSAGE = "Couldn't reach the VexminePlus servers."

    fun url(path: String): String = "${VexminePlusConfig.apiUrl}$path"

    fun allowed(): Boolean = PrivacyConsent.allowsOnlineServices()

    fun <T> privacyFailure(): Result<T> = Result.failure(OutfitException(PRIVACY_MESSAGE))

    suspend inline fun <reified T> send(
        method: HttpMethod,
        path: String,
        body: JsonObject? = null,
    ): Result<T> = VexminePlusClient.HTTP.requestBodyAuthorized<T>(url(path), method) {
        if (body != null) {
            contentType(ContentType.Application.Json)
            setBody(body)
        }
    }

    fun failureMessage(error: Throwable, notFound: String, conflict: String, badRequest: String): String = when (error) {
        is OutfitException -> error.message ?: OFFLINE_MESSAGE

        is MojangSkinException -> error.message ?: OFFLINE_MESSAGE

        is OnlineServicesDisabledException -> PRIVACY_MESSAGE

        is ClientRequestException -> when (error.response.status) {
            HttpStatusCode.NotFound -> notFound

            HttpStatusCode.Conflict -> conflict

            HttpStatusCode.BadRequest -> backendText(error) ?: badRequest

            HttpStatusCode.Unauthorized, HttpStatusCode.Forbidden ->
                "Couldn't sign in to VexminePlus. Try again in a moment."

            HttpStatusCode.TooManyRequests -> "Too many changes at once. Try again in a moment."

            else -> backendText(error) ?: OFFLINE_MESSAGE
        }

        is ServerResponseException -> "The VexminePlus servers are having trouble. Try again later."

        else -> OFFLINE_MESSAGE
    }

    private fun backendText(error: ClientRequestException): String? =
        error.message.substringAfter("Text: \"", "").substringBeforeLast('"').trim().takeIf { it.isNotBlank() }
}
