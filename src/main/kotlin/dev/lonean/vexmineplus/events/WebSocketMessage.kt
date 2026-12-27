package dev.lonean.vexmineplus.events

import org.polyfrost.oneconfig.api.event.v1.events.Event
import dev.lonean.vexmineplus.client.network.websocket.ClientboundPacket

class WebSocketMessage(val packet: ClientboundPacket) : Event
