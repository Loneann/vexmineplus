package dev.lonean.vexmineplus.client.cosmetics

import dev.lonean.vexmineplus.libs.ktor.client.plugins.ClientRequestException
import dev.lonean.vexmineplus.libs.ktor.client.request.setBody
import dev.lonean.vexmineplus.libs.ktor.http.ContentType
import dev.lonean.vexmineplus.libs.ktor.http.HttpStatusCode
import dev.lonean.vexmineplus.libs.ktor.http.contentType
import org.apache.logging.log4j.LogManager
import dev.lonean.vexmineplus.client.VexminePlusClient
import dev.lonean.vexmineplus.client.VexminePlusConfig
import dev.lonean.vexmineplus.client.network.http.getBodyAuthorized
import dev.lonean.vexmineplus.client.network.http.postBodyAuthorized
import dev.lonean.vexmineplus.client.network.http.responses.CreateCheckoutRequest
import dev.lonean.vexmineplus.client.network.http.responses.CreateCheckoutResponse
import dev.lonean.vexmineplus.client.network.http.responses.TransactionInfo
import dev.lonean.vexmineplus.client.network.http.responses.TransactionsResponse
import dev.lonean.vexmineplus.client.utils.ClientPlatform

object BillingService {
    private val LOGGER = LogManager.getLogger()

    class AlreadyOwnedException(message: String) : Exception(message)

    enum class CheckoutOutcome { Opened, Completed }

    suspend fun createCheckout(productIds: List<String>): Result<CreateCheckoutResponse> {
        val products = productIds.filter { it.isNotBlank() }
        if (products.isEmpty()) {
            return Result.failure(IllegalArgumentException("Nothing to check out"))
        }
        val player = ClientPlatform.localPlayerUuid().toString()
        val result = VexminePlusClient.HTTP.postBodyAuthorized<CreateCheckoutResponse>(
            "${VexminePlusConfig.apiUrl}/v1/checkout/create",
        ) {
            contentType(ContentType.Application.Json)
            setBody(CreateCheckoutRequest(player = player, products = products))
        }

        val error = result.exceptionOrNull() ?: return result
        alreadyOwned(error)?.let { message ->
            LOGGER.info("Checkout refused by the backend: {}", message)
            return Result.failure(AlreadyOwnedException(message))
        }
        LOGGER.error("Failed to create checkout", error)
        return result
    }

    private fun alreadyOwned(error: Throwable): String? {
        val conflict = error as? ClientRequestException ?: return null
        if (conflict.response.status != HttpStatusCode.Conflict) return null
        return conflict.message.substringAfter("Text: \"", "").substringBeforeLast('"')
            .takeIf { it.isNotBlank() }
            ?: "You already own this item."
    }

    suspend fun checkoutAndOpen(productIds: List<String>): Result<CheckoutOutcome> =
        createCheckout(productIds).map { response ->
            if (response.completed) {
                VexminePlusClient.refreshCosmetics()
                CheckoutOutcome.Completed
            } else {
                ClientPlatform.openUri(response.url)
                CheckoutOutcome.Opened
            }
        }

    suspend fun fetchTransactions(): Result<List<TransactionInfo>> =
        VexminePlusClient.HTTP
            .getBodyAuthorized<TransactionsResponse>("${VexminePlusConfig.apiUrl}/transactions/player")
            .map { it.transactions.sortedByDescending { tx -> tx.id } }
            .onFailure { LOGGER.error("Failed to fetch transactions", it) }
}
