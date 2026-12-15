package dev.lonean.vexmineplus.client.cosmetics

//? if > 1.8.9 {
import net.minecraft.client.player.AbstractClientPlayer
//?} else {
/*import net.minecraft.client.entity.living.player.ClientPlayerEntity as AbstractClientPlayer
*///?}
import dev.lonean.vexmineplus.client.cosmetics.access.PlayerCosmeticsAccess
import dev.lonean.vexmineplus.client.cosmetics.runtime.AttachedCosmetic
import dev.lonean.vexmineplus.client.network.http.responses.BodySlot

object CosmeticApi {
    fun equippedSlot(player: AbstractClientPlayer, slot: BodySlot): CosmeticEquipment.EquippedEntry? =
        (player as PlayerCosmeticsAccess).`vexmineplus$cosmeticEquipment`().get(slot)

    fun equipLocal(player: AbstractClientPlayer, cosmetic: AttachedCosmetic): Boolean =
        (player as PlayerCosmeticsAccess).`vexmineplus$cosmeticEquipment`().equip(cosmetic)

    fun unequipSlot(player: AbstractClientPlayer, slot: BodySlot): Boolean =
        (player as PlayerCosmeticsAccess).`vexmineplus$cosmeticEquipment`().unequip(slot)
}
