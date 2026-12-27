package dev.lonean.vexmineplus.client.status

import dev.lonean.vexmineplus.Endpoints
import dev.lonean.vexmineplus.client.VexminePlusConfig
import dev.lonean.vexmineplus.libs.ktor.client.plugins.ResponseException
import dev.lonean.vexmineplus.libs.ktor.client.plugins.timeout
import dev.lonean.vexmineplus.libs.ktor.client.request.head
import org.apache.logging.log4j.LogManager
import org.polyfrost.oneconfig.api.notifications.v1.Notifications
import dev.lonean.vexmineplus.client.VexminePlusClient
import dev.lonean.vexmineplus.privacy.PrivacyConsent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

data class ServiceStatus(val backendUp: Boolean) {
    val operational: Boolean get() = backendUp

    fun summary(): String = if (backendUp) "Vexmine+ is working" else "Vexmine+ can't be reached right now"
}

/**
 * Whether the Vexmine+ server works, from the HTTP status it answered a probe with, or `null` when
 * that can't be told. With no answer at all the server only counts as down while the internet is
 * reachable, so being offline never shows up as a Vexmine+ problem.
 */
internal inline fun backendUp(answer: Int?, internetReachable: () -> Boolean): Boolean? = when {
    answer != null -> answer in 200..299
    internetReachable() -> false
    else -> null
}

/**
 * Watches the Vexmine+ server the mod is connected to, the same way VexmineClient does. While the
 * backend is down or restarting, the proxy in front of it answers with an error.
 */
object StatusPage {
    private const val POLL_INTERVAL_MS = 5 * 60 * 1000L

    /** How often to look again while the server is down, so the warning goes away by itself */
    private const val RECHECK_WHILE_DOWN_MS = 60 * 1000L
    private const val PROBE_TIMEOUT_MS = 8_000L
    private const val TITLE = "VexminePlus"

    private val LOGGER = LogManager.getLogger("VexminePlus/Status")

    private val _status = MutableStateFlow<ServiceStatus?>(null)
    val status: StateFlow<ServiceStatus?> = _status.asStateFlow()

    private val wake = Channel<Unit>(Channel.CONFLATED)
    private var poller: Job? = null

    fun start() {
        if (poller?.isActive == true) return
        poller = VexminePlusClient.SCOPE.launch(Dispatchers.IO) {
            while (isActive) {
                if (PrivacyConsent.allowsOnlineServices()) poll()
                val interval = if (_status.value?.operational == false) RECHECK_WHILE_DOWN_MS else POLL_INTERVAL_MS
                withTimeoutOrNull(interval) { wake.receive() }
            }
        }
    }

    /** Looks again now instead of at the next poll */
    fun recheck() {
        wake.trySend(Unit)
    }

    fun disconnectHint(): String =
        if (_status.value?.operational == false) " Vexmine+ can't be reached right now." else ""

    private suspend fun poll() {
        val statusUrl = VexminePlusConfig.apiUrl.url.trimEnd('/') + Endpoints.STATUS_PATH
        val up = backendUp(answer(statusUrl)) { answer(Endpoints.INTERNET_PROBE) != null }
        if (up == null) {
            LOGGER.debug("Could not reach the Vexmine+ server or the internet, keeping the last status")
            return
        }
        update(ServiceStatus(up))
    }

    /** The HTTP status `url` answered with, or `null` when nothing answered */
    private suspend fun answer(url: String): Int? = try {
        VexminePlusClient.HTTP.head(url) { timeout { requestTimeoutMillis = PROBE_TIMEOUT_MS } }.status.value
    } catch (e: CancellationException) {
        throw e
    } catch (e: ResponseException) {
        e.response.status.value
    } catch (e: Exception) {
        LOGGER.debug("No answer from {}", url, e)
        null
    }

    private fun update(current: ServiceStatus) {
        val previous = _status.value
        _status.value = current
        if (previous?.operational == current.operational) return
        when {
            !current.operational -> notify {
                Notifications.error(TITLE, "Vexmine+ can't be reached right now, so friends, parties and cosmetics may not work. VexminePlus keeps trying.")
            }

            previous != null -> notify { Notifications.success(TITLE, "Vexmine+ is working again.") }
        }
    }

    private inline fun notify(block: () -> Unit) {
        runCatching(block).onFailure { LOGGER.debug("Could not show a status notification", it) }
    }
}
