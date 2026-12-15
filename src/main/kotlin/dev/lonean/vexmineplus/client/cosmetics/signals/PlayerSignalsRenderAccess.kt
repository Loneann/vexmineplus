package dev.lonean.vexmineplus.client.cosmetics.signals

interface PlayerSignalsRenderAccess {
    fun `vexmineplus$signals`(): PlayerSignalRecord?

    fun `vexmineplus$setSignals`(record: PlayerSignalRecord?)
}
