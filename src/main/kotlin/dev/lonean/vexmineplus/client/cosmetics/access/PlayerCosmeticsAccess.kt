package dev.lonean.vexmineplus.client.cosmetics.access

import dev.lonean.vexmineplus.client.cosmetics.CosmeticEquipment

interface PlayerCosmeticsAccess {
    fun `vexmineplus$cosmeticEquipment`(): CosmeticEquipment = throw AssertionError("implemented by a mixin")
}
