package dev.lonean.vexmineplus.client.network.p2p

import dev.lonean.vexmineplus.client.network.eos.EosProductUserId
import java.net.SocketAddress

internal data class EosVoicechatAddress(val remote: EosProductUserId) : SocketAddress()
