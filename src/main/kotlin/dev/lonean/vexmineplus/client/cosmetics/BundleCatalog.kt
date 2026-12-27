package dev.lonean.vexmineplus.client.cosmetics

import dev.lonean.vexmineplus.libs.ktor.client.call.body
import dev.lonean.vexmineplus.libs.ktor.client.request.get
import dev.lonean.vexmineplus.libs.ktor.client.request.parameter
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import org.apache.logging.log4j.LogManager
import dev.lonean.vexmineplus.client.VexminePlusClient
import dev.lonean.vexmineplus.client.VexminePlusConfig
import dev.lonean.vexmineplus.client.network.http.responses.BundleInfo
import dev.lonean.vexmineplus.client.network.http.responses.BundleSearchResponse
import dev.lonean.vexmineplus.client.network.http.responses.BundleViewResponse
import dev.lonean.vexmineplus.client.utils.runSuspendCatching

class FeaturedBundle(val info: BundleInfo, val cosmetics: List<Int>, val emotes: List<Int>)

object BundleCatalog {
    private val LOGGER = LogManager.getLogger()

    const val MAX_PAGE_SIZE = 100

    suspend fun search(
        page: Int = 1,
        perPage: Int = 50,
        text: String? = null,
    ): Result<BundleSearchResponse> = runSuspendCatching {
        VexminePlusClient.HTTP.get("${VexminePlusConfig.apiUrl}/bundles/search") {
            parameter("page", page.coerceAtLeast(1))
            parameter("nb", perPage.coerceIn(1, MAX_PAGE_SIZE))
            if (!text.isNullOrBlank()) parameter("text", text)
        }.body<BundleSearchResponse>()
    }.onFailure { LOGGER.error("Failed to search bundles", it) }

    suspend fun view(id: Int): Result<BundleViewResponse> = runSuspendCatching {
        VexminePlusClient.HTTP.get("${VexminePlusConfig.apiUrl}/bundles/view/$id").body<BundleViewResponse>()
    }.onFailure { LOGGER.error("Failed to view bundle {}", id, it) }

    suspend fun featured(): FeaturedBundle? {
        val info = search(perPage = MAX_PAGE_SIZE).getOrNull()?.bundles?.firstOrNull { it.purchasable } ?: return null
        return contents(info)
    }

    suspend fun purchasable(limit: Int): List<FeaturedBundle> = coroutineScope {
        search(perPage = MAX_PAGE_SIZE).getOrNull()?.bundles.orEmpty()
            .filter { it.purchasable }
            .take(limit)
            .map { async { contents(it) } }
            .awaitAll()
            .filterNotNull()
    }

    private suspend fun contents(info: BundleInfo): FeaturedBundle? =
        view(info.id).getOrNull()?.let { FeaturedBundle(info, it.cosmetics, it.emotes) }
}
