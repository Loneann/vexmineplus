package dev.lonean.vexmineplus.server

import org.apache.logging.log4j.LogManager
import dev.lonean.vexmineplus.VexminePlusConstants

object VexmineClientApi {
    private val LOGGER = LogManager.getLogger("VexminePlus/VexmineClientApi")
    private var helloSent = false
    private var malformedLogged = false

    @Volatile
    var serverApiVersion: String? = null
        private set

    @Volatile
    var scenePolicy = VexmineClientProtocol.ScenePolicy.UNSET
        private set

    val isConnected: Boolean
        get() = serverApiVersion != null

    fun initialize() {
        ServerChannels.register(VexmineClientProtocol.CHANNEL, handler = ::handle)
        ServerChannels.onServerRegister { channels -> if (VexmineClientProtocol.CHANNEL in channels) sendHello() }
    }

    internal fun onSessionStart() {
        if (ServerChannels.canSend(VexmineClientProtocol.CHANNEL)) sendHello()
    }

    internal fun onSessionEnd() {
        helloSent = false
        malformedLogged = false
        serverApiVersion = null
        scenePolicy = VexmineClientProtocol.ScenePolicy.UNSET
    }

    private fun sendHello() {
        if (helloSent) return
        helloSent = true
        ServerChannels.send(VexmineClientProtocol.CHANNEL, VexmineClientProtocol.encodeHello(VexminePlusConstants.VERSION, VexminePlusConstants.MINECRAFT_VERSION))
    }

    private fun handle(data: ByteArray) {
        val packet = try {
            VexmineClientProtocol.decode(data)
        } catch (e: RuntimeException) {
            if (!malformedLogged) {
                malformedLogged = true
                LOGGER.warn("Dropping malformed {} packet ({} bytes): {}", VexmineClientProtocol.CHANNEL, data.size, e.message)
            }
            return
        }
        when (packet) {
            is VexmineClientProtocol.Welcome -> {
                serverApiVersion = packet.serverApiVersion
                LOGGER.info("Server runs the Vexmine Client server API {} (protocol {})", packet.serverApiVersion, packet.protocolVersion)
                ServerChannels.send(VexmineClientProtocol.CHANNEL, VexmineClientProtocol.encodeCapabilities(ServerIntegration.capabilities()))
            }

            is VexmineClientProtocol.Command -> ServerIntegration.dispatch(OverrideSource.VEXMINECLIENT, packet.command)

            is VexmineClientProtocol.LobbyScenes -> {
                scenePolicy = packet.policy
                LOGGER.info("Server set lobby scene capture to {}", packet.policy)
            }

            is VexmineClientProtocol.RawNotification -> ServerIntegration.dispatch(
                OverrideSource.VEXMINECLIENT,
                ServerCommand.Notify(
                    TextComponents.toPlainText(packet.titleJson),
                    TextComponents.toPlainText(packet.descriptionJson),
                    packet.durationMs,
                    packet.icon,
                ),
            )

            null -> Unit
        }
    }
}
