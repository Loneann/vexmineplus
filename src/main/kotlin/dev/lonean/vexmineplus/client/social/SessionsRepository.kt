package dev.lonean.vexmineplus.client.social

import org.apache.logging.log4j.LogManager
import org.polyfrost.oneconfig.api.event.v1.eventHandler
import org.polyfrost.oneconfig.api.notifications.v1.Notifications
import dev.lonean.vexmineplus.client.VexminePlusClient
import dev.lonean.vexmineplus.client.network.http.SessionsApi
import dev.lonean.vexmineplus.client.network.http.responses.SessionInvite
import dev.lonean.vexmineplus.client.network.http.responses.SessionResponse
import dev.lonean.vexmineplus.client.network.p2p.P2PSessionManager
import dev.lonean.vexmineplus.client.network.websocket.ClientboundPacket
import dev.lonean.vexmineplus.events.WebSocketMessage
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object SessionsRepository {
    private val LOGGER = LogManager.getLogger()

    private val _incomingInvites = MutableStateFlow<List<SessionInvite>>(emptyList())
    val incomingInvites = _incomingInvites.asStateFlow()

    private val _acceptedInvites = MutableSharedFlow<SessionInvite>(extraBufferCapacity = 8)

    val acceptedInvites = _acceptedInvites.asSharedFlow()

    fun earlyInitialize() {
        eventHandler<WebSocketMessage> { event ->
            when (val packet = event.packet) {
                is ClientboundPacket.SessionInviteReceived -> {
                    refreshIncoming()
                    notifyInviteReceived(packet.inviteId, packet.sender)
                }

                is ClientboundPacket.SessionInviteUpdated -> {
                    refreshIncoming()
                }

                else -> {}
            }
            Unit
        }
    }

    fun refreshIncoming() = VexminePlusClient.SCOPE.launch {
        SessionsApi.incomingInvites()
            .onSuccess { _incomingInvites.value = it }
            .onFailure { LOGGER.error("Failed to refresh incoming session invites", it) }
    }

    fun host(eosSessionId: String? = null, onResult: (Result<SessionResponse>) -> Unit = {}) = VexminePlusClient.SCOPE.launch {
        val result = SessionsApi.create(eosSessionId)
        result.onFailure {
            LOGGER.error("Failed to host a session", it)
            SocialErrors.emit("Couldn't start hosting", it)
        }
        onResult(result)
    }

    fun close(sessionId: String) = VexminePlusClient.SCOPE.launch {
        SessionsApi.close(sessionId).onFailure { LOGGER.error("Failed to close session $sessionId", it) }
    }

    fun invite(sessionId: String, player: String, onFailure: () -> Unit = {}) = VexminePlusClient.SCOPE.launch {
        SessionsApi.invite(sessionId, player).onFailure {
            LOGGER.error("Failed to invite $player to session $sessionId", it)
            SocialErrors.emit("Couldn't send session invite", it)
            onFailure()
        }
    }

    fun accept(invite: SessionInvite) = VexminePlusClient.SCOPE.launch {
        SessionsApi.acceptInvite(invite.id)
            .onSuccess {
                refreshIncoming()
                _acceptedInvites.emit(invite)
            }
            .onFailure {
                LOGGER.error("Failed to accept session invite ${invite.id}", it)
                SocialErrors.emit("Couldn't accept session invite", it)
            }
    }

    fun rejoin(sessionId: String) = VexminePlusClient.SCOPE.launch {
        val invites = SessionsApi.incomingInvites().getOrElse {
            LOGGER.error("Failed to look up session $sessionId to rejoin it", it)
            Notifications.info("VexminePlus", "Couldn't reach Vexmine+ to rejoin that world")
            return@launch
        }
        _incomingInvites.value = invites
        val invite = invites.firstOrNull { it.sessionId == sessionId }
        if (invite == null) {
            P2PSessionManager.forgetRejoin()
            Notifications.info("VexminePlus", "That world has closed")
            return@launch
        }
        accept(invite)
    }

    fun decline(invite: SessionInvite) = VexminePlusClient.SCOPE.launch {
        SessionsApi.declineInvite(invite.id).onSuccess { refreshIncoming() }
            .onFailure {
                LOGGER.error("Failed to decline session invite ${invite.id}", it)
                SocialErrors.emit("Couldn't decline session invite", it)
            }
    }

    private fun notifyInviteReceived(inviteId: Int, sender: String) {
        if (SocialOverlay.isShowing()) return
        if (!NotificationDedup.shouldNotify("session_invite:$inviteId")) return
        val text = { name: String -> "$name invited you to their world" }
        val notice = Notifications.info("VexminePlus", text(PlayerNamesRepository.nameOr(sender)))
        PlayerNamesRepository.whenResolved(sender) { notice.update(message = text(it)) }
    }
}
