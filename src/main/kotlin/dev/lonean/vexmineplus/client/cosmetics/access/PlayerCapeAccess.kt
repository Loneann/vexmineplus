package dev.lonean.vexmineplus.client.cosmetics.access

import dev.lonean.vexmineplus.client.cosmetics.capes.CapeCache

interface PlayerCapeAccess {
    fun `vexmineplus$capeCache`(): CapeCache = throw AssertionError("implemented by a mixin")
}
