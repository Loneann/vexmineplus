package dev.lonean.vexmineplus.client.cosmetics.access

interface ModelPartScaleAccess {
    fun `vexmineplus$scaleX`(): Float = throw AssertionError("implemented by a mixin")

    fun `vexmineplus$scaleY`(): Float = throw AssertionError("implemented by a mixin")

    fun `vexmineplus$scaleZ`(): Float = throw AssertionError("implemented by a mixin")

    fun `vexmineplus$setScale`(x: Float, y: Float, z: Float): Unit = throw AssertionError("implemented by a mixin")
}
