package dev.lonean.vexmineplus.client.cosmetics.access

//? if > 1.8.9 {
import net.minecraft.client.model.geom.ModelPart
//?} else
//import net.minecraft.client.render.model.ModelPart

interface PlayerModelRootAccess {
    fun `vexmineplus$root`(): ModelPart = throw AssertionError("implemented by a mixin")

    //? if = 1.8.9 {
    /*fun `vexmineplus$resetPart`(part: ModelPart): Unit = throw AssertionError("implemented by a mixin")

    fun `vexmineplus$copyRest`(part: ModelPart, out: FloatArray): Unit = throw AssertionError("implemented by a mixin")

    fun `vexmineplus$markPosed`(): Unit = throw AssertionError("implemented by a mixin")

    fun `vexmineplus$resetPose`(): Unit = throw AssertionError("implemented by a mixin")
    *///?}
}
