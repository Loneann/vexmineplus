package dev.lonean.vexmineplus.client.cosmetics.capes

import dev.lonean.vexmineplus.compat.capes.CeraCapeSource
import dev.lonean.vexmineplus.compat.capes.CosmeticaCapeSource
import dev.lonean.vexmineplus.compat.capes.MinecraftCapesSource
import dev.lonean.vexmineplus.compat.capes.OtherCapeModsSource
import dev.lonean.vexmineplus.compat.capes.VexmineCapesSource
import dev.lonean.vexmineplus.compat.capes.WynntilsCapeSource

object CapeSources {
    private val sources: Array<CapeSource?> = arrayOfNulls<CapeSource>(CapeProvider.entries.size).also { table ->
        listOf(VexminePlusCapeSource, VexmineCapesSource, MojangCapeSource, CeraCapeSource, MinecraftCapesSource, CosmeticaCapeSource, OtherCapeModsSource, WynntilsCapeSource)
            .forEach { table[it.provider.ordinal] = it }
    }

    fun of(provider: CapeProvider): CapeSource? = sources[provider.ordinal]

    fun managed(provider: CapeProvider): ManagedCapeSource? = of(provider) as? ManagedCapeSource

    fun all(): List<CapeSource> = sources.filterNotNull()

    fun available(): List<CapeSource> = CapeOrder.order().mapNotNull { provider -> of(provider)?.takeIf { it.available() } }
}
