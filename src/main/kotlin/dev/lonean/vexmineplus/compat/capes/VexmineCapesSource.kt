package dev.lonean.vexmineplus.compat.capes

import net.minecraft.resources.Identifier
import org.apache.logging.log4j.LogManager
import dev.lonean.vexmineplus.client.cosmetics.capes.CapeLook
import dev.lonean.vexmineplus.client.cosmetics.capes.CapeProvider
import dev.lonean.vexmineplus.client.cosmetics.capes.CapeSource
import dev.lonean.vexmineplus.client.cosmetics.capes.CapeTarget
import dev.lonean.vexmineplus.client.cosmetics.capes.CapeTier
import dev.lonean.vexmineplus.client.utils.ClientPlatform
import dev.lonean.vexmineplus.compat.Mods
import dev.lonean.vexmineplus.compat.Reflect
import dev.lonean.vexmineplus.compat.ReflectiveHook
import java.lang.invoke.MethodHandle
import java.lang.invoke.MethodHandles
import java.util.UUID

internal object VexmineCapesSource : CapeSource {
    private const val MOD_ID = "vexmine-capes"

    private val hook = ReflectiveHook(LogManager.getLogger("VexminePlus/VexmineCapes"))

    override val provider = CapeProvider.VEXMINE_CAPES
    override val tier = CapeTier.SHOW_HIDE
    override val editLabel: String? get() = if (available()) "Open Vexmine Capes" else null

    private class Access(val capeOf: MethodHandle, val developer: MethodHandle, val openMenu: MethodHandle)

    private val access: Access? by lazy {
        if (!Mods.loaded(MOD_ID)) return@lazy null
        hook.attempt("Vexmine Capes changed, so VexminePlus can't place its capes in your cape order", null) {
            val capes = Reflect.find("dev.lonean.vexminecapes.VexmineCapes") ?: error("Vexmine Capes has no main class")
            val lookup = MethodHandles.publicLookup()
            Access(
                capeOf = lookup.unreflect(capes.getMethod("capeOf", UUID::class.java)),
                developer = lookup.unreflect(capes.getMethod("isDeveloper")),
                openMenu = lookup.unreflect(capes.getMethod("openMenu")),
            )
        }
    }

    override fun available(): Boolean = access != null && !hook.broken

    override fun capeFor(target: CapeTarget): CapeLook {
        if (target.below == provider) return CapeLook.Below
        val access = access ?: return CapeLook.None
        if (hook.broken) return CapeLook.None
        return hook.attempt("Could not read a Vexmine Capes cape", CapeLook.None) {
            (access.capeOf.invoke(target.id) as Identifier?)?.let { CapeLook.Texture(it, raw = true) } ?: CapeLook.None
        }
    }

    override suspend fun openEditor(): String? {
        val access = access ?: return null
        ClientPlatform.runOnMain {
            hook.attempt("Could not open Vexmine Capes", Unit) { access.openMenu.invoke() }
        }
        return null
    }

    fun isDeveloper(): Boolean {
        val access = access ?: return false
        if (hook.broken) return false
        return hook.attempt("Could not ask Vexmine Capes about your account", false) { access.developer.invoke() as Boolean }
    }
}
