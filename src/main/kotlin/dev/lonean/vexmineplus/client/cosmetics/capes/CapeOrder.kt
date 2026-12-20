package dev.lonean.vexmineplus.client.cosmetics.capes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import dev.lonean.vexmineplus.client.VexminePlusCosmeticsConfig
import dev.lonean.vexmineplus.client.cosmetics.CapeResolver
import dev.lonean.vexmineplus.compat.capes.VexmineCapesSource

object CapeOrder {
    private val DEFAULT_ORDER = listOf(
        CapeProvider.VEXMINEPLUS,
        CapeProvider.VEXMINE_CAPES,
        CapeProvider.OPTIFINE,
        CapeProvider.MINECRAFT_CAPES,
        CapeProvider.COSMETICA,
        CapeProvider.WYNNTILS,
        CapeProvider.OTHER,
        CapeProvider.MOJANG,
    )

    @Volatile
    private var order: Array<CapeProvider>? = null

    @Volatile
    private var orderMojangLast: Array<CapeProvider>? = null

    @Volatile
    private var enabled = BooleanArray(CapeProvider.entries.size) { true }

    var revision by mutableIntStateOf(0)
        private set

    fun order(): List<CapeProvider> = resolved().toList()

    fun available(): List<CapeProvider> = resolved().filter { CapeSources.of(it)?.available() == true }

    fun listed(): List<CapeProvider> = available().filter(::isListed)

    fun isListed(provider: CapeProvider): Boolean = provider != CapeProvider.MOJANG || VexmineCapesSource.isDeveloper()

    fun isEnabled(provider: CapeProvider): Boolean {
        stored()
        return enabled[provider.ordinal] || !isListed(provider)
    }

    fun setEnabled(provider: CapeProvider, value: Boolean) {
        stored()
        if (enabled[provider.ordinal] == value) return
        enabled = enabled.copyOf().also { it[provider.ordinal] = value }
        save()
    }

    fun move(provider: CapeProvider, toIndex: Int) {
        if (provider == CapeProvider.VEXMINEPLUS) return
        val visible = listed().toMutableList()
        if (!visible.remove(provider)) return
        visible.add(toIndex.coerceIn(1, visible.size), provider)
        setOrder(visible)
    }

    fun setOrder(providers: List<CapeProvider>) {
        val current = stored()
        val listed = providers.filter { it != CapeProvider.VEXMINEPLUS }.distinct()
        val slots = current.indices.filter { current[it] in listed }
        if (slots.size != listed.size) return
        val next = current.copyOf()
        slots.forEachIndexed { i, slot -> next[slot] = listed[i] }
        if (next.contentEquals(current)) return
        store(next)
        save()
    }

    fun changed() {
        revision++
    }

    internal fun resolved(): Array<CapeProvider> {
        val current = stored()
        return if (isListed(CapeProvider.MOJANG)) current else orderMojangLast ?: current
    }

    private fun stored(): Array<CapeProvider> = order ?: load()

    private fun store(providers: Array<CapeProvider>) {
        orderMojangLast = mojangLast(providers)
        order = providers
    }

    internal fun mojangLast(providers: Array<CapeProvider>): Array<CapeProvider> =
        providers.filter { it != CapeProvider.MOJANG }.plus(CapeProvider.MOJANG).toTypedArray()

    internal fun merge(saved: List<CapeProvider>): Array<CapeProvider> {
        val merged = LinkedHashSet<CapeProvider>()
        merged += CapeProvider.VEXMINEPLUS
        if (CapeProvider.VEXMINE_CAPES !in saved) merged += CapeProvider.VEXMINE_CAPES
        merged += saved
        merged += DEFAULT_ORDER
        merged += CapeProvider.entries
        return merged.toTypedArray()
    }

    @Synchronized
    private fun load(): Array<CapeProvider> {
        order?.let { return it }
        val saved = VexminePlusCosmeticsConfig.capeOrder.split(',').mapNotNull { CapeProvider.of(it.trim()) }
        val off = VexminePlusCosmeticsConfig.disabledCapeProviders.split(',').mapNotNull { CapeProvider.of(it.trim()) }.toSet()
        enabled = BooleanArray(CapeProvider.entries.size) { CapeProvider.entries[it] !in off }
        return merge(saved).also(::store)
    }

    private fun save() {
        val current = stored()
        VexminePlusCosmeticsConfig.capeOrder = current.joinToString(",") { it.id }
        VexminePlusCosmeticsConfig.disabledCapeProviders = CapeProvider.entries.filter { !enabled[it.ordinal] }.joinToString(",") { it.id }
        VexminePlusCosmeticsConfig.save()
        revision++
        CapeResolver.invalidate()
    }
}
