package dev.lonean.vexmineplus.client.featured

//? if > 1.8.9 {
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList
import net.minecraft.client.multiplayer.ServerData
//?}

interface FeaturedServerListAccess {
    fun `vexmineplus$rebuildFeaturedServers`(): Unit = throw AssertionError("implemented by a mixin")

    //? if > 1.8.9 {
    fun `vexmineplus$saveFeaturedServer`(row: FeaturedServerRowRegistry.Row, moveDirection: Int): Unit = throw AssertionError("implemented by a mixin")

    fun `vexmineplus$moveSavedRow`(moved: ServerSelectionList.OnlineServerEntry, neighbor: ServerData): Unit = throw AssertionError("implemented by a mixin")
    //?} else {
    /*fun `vexmineplus$saveFeaturedServer`(row: FeaturedServerRowRegistry.Row): Unit = throw AssertionError("implemented by a mixin")

    fun `vexmineplus$folders`(): List<String> = throw AssertionError("implemented by a mixin")
    *///?}
}
