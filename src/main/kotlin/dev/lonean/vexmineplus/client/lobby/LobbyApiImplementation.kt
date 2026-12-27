package dev.lonean.vexmineplus.client.lobby

import net.minecraft.world.level.Level
import dev.lonean.vexmineplus.api.lobby.LobbyHandle
import dev.lonean.vexmineplus.api.lobby.LobbyImplementation
import dev.lonean.vexmineplus.api.lobby.LobbyInputs
import dev.lonean.vexmineplus.api.lobby.LobbyListener
import dev.lonean.vexmineplus.api.lobby.LobbyMode
import dev.lonean.vexmineplus.api.lobby.LobbyPhase
import dev.lonean.vexmineplus.api.lobby.LobbyState

internal class LobbyApiImplementation : LobbyImplementation {
    override fun isAvailable(): Boolean = LobbyScene.available()

    override fun phase(): LobbyPhase = LobbyScene.apiPhase()

    override fun addListener(listener: LobbyListener) = LobbyEvents.add(listener)

    override fun removeListener(listener: LobbyListener) = LobbyEvents.remove(listener)

    override fun isLobbyLevel(level: Level?): Boolean = LobbyScene.isSceneLevel(level)

    override fun isRendering(): Boolean = LobbyScene.terrainActive()

    override fun isBuilding(): Boolean = LobbyScene.building

    override fun state(): LobbyState? = LobbyScene.state()

    override fun isSceneAvailable(sceneId: String): Boolean = LobbyScene.findScene(sceneId) != null

    override fun start(sceneId: String, inputs: LobbyInputs, mode: LobbyMode): LobbyHandle? = LobbyScene.startSession(sceneId, inputs, mode)
}
