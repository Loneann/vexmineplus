@file:OptIn(ExperimentalOneConfigUiApi::class)

package dev.lonean.vexmineplus.client.gui

import dev.lonean.vexmineplus.Endpoints
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.polyfrost.oneconfig.api.ui.v1.ChangelogSource
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import dev.lonean.vexmineplus.client.VexminePlusClient
import dev.lonean.vexmineplus.client.features.ModpackDiff
import dev.lonean.vexmineplus.libs.ktor.client.request.get
import dev.lonean.vexmineplus.libs.ktor.client.statement.bodyAsText
import dev.lonean.vexmineplus.libs.ktor.http.isSuccess
import java.util.concurrent.CompletableFuture

internal object ModpackChangelog : ChangelogSource() {
    private const val URL = Endpoints.MODPACK_CHANGELOG
    private val HEADING = Regex("""^##\s+\[v?(\d+)\.(\d+)\.(\d+)]""", RegexOption.MULTILINE)

    private val ORDER = compareBy<Triple<Int, Int, Int>>({ it.first }, { it.second }, { it.third })

    @Volatile
    private var releases: List<Triple<Int, Int, Int>> = emptyList()

    override fun load(): CompletableFuture<String> {
        val future = CompletableFuture<String>()
        VexminePlusClient.SCOPE.launch(Dispatchers.IO) {
            runCatching {
                val response = VexminePlusClient.HTTP.get(URL)
                check(response.status.isSuccess()) { "Modpack changelog returned ${response.status}" }
                response.bodyAsText()
            }.onSuccess { text ->
                releases = HEADING.findAll(text).map { it.version() }.toList()
                future.complete(text)
            }.onFailure(future::completeExceptionally)
        }
        return future
    }

    override fun installedVersion(): String? {
        val installed = ModpackDiff.installedVersion?.let { HEADING.find("## [$it]") }?.version() ?: return null
        return releases
            .filter { ORDER.compare(it, installed) <= 0 }
            .maxWithOrNull(ORDER)
            ?.let { "${it.first}.${it.second}.${it.third}" }
    }

    private fun MatchResult.version(): Triple<Int, Int, Int> =
        Triple(groupValues[1].toInt(), groupValues[2].toInt(), groupValues[3].toInt())
}
