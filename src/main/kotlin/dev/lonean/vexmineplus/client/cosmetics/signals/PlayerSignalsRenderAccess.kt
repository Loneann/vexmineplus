package dev.lonean.vexmineplus.client.cosmetics.signals

interface PlayerSignalsRenderAccess {
    fun `vexmineplus$signals`(): PlayerSignalRecord? = throw AssertionError("implemented by a mixin")

    fun `vexmineplus$setSignals`(record: PlayerSignalRecord?): Unit = throw AssertionError("implemented by a mixin")
}
