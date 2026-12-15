package dev.lonean.vexmineplus.client.cosmetics.capes

import dev.lonean.vexmineplus.client.cosmetics.CapeResolver
import dev.lonean.vexmineplus.client.cosmetics.CosmeticAssetCache
import dev.lonean.vexmineplus.client.cosmetics.CosmeticCatalog
import dev.lonean.vexmineplus.client.cosmetics.CosmeticService
import dev.lonean.vexmineplus.client.network.http.responses.BodySlot
import dev.lonean.vexmineplus.client.network.http.responses.CosmeticType

internal object VexminePlusCapeSource : ManagedCapeSource {
    override val provider = CapeProvider.VEXMINEPLUS
    override val tier = CapeTier.MANAGE

    override fun available(): Boolean = true

    override fun capeFor(target: CapeTarget): CapeLook {
        val texture = CosmeticAssetCache.getCapeTexture(target.id)
        if (texture != null) return CapeLook.Texture(texture)
        return if (CosmeticAssetCache.hasEngineCape(target.id)) CapeLook.Drawn else CapeLook.None
    }

    override fun owned(): List<OwnedCape> {
        val equippedGroup = CosmeticCatalog.localEquipped().cape?.let { CosmeticCatalog.getCosmeticDefinition(it)?.groupId }
        return CosmeticCatalog.ownedCosmeticIds()
            .mapNotNull(CosmeticCatalog::getCosmeticDefinition)
            .filter { it.type == CosmeticType.Cape }
            .map { OwnedCape(provider, it.id.toString(), it.name, it.groupId == equippedGroup, CosmeticAssetCache.getCapeResource(it.id)) }
    }

    override suspend fun equip(id: String): Result<Unit> {
        val cosmeticId = id.toIntOrNull() ?: return Result.failure(IllegalArgumentException("Unknown VexminePlus cape $id"))
        return CosmeticService.equip(cosmeticId).also { CapeResolver.invalidate() }
    }

    override suspend fun unequip(): Result<Unit> = CosmeticService.clearSlot(BodySlot.Cape).also { CapeResolver.invalidate() }
}
