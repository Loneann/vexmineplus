package dev.lonean.vexmineplus.compat.capes

import dev.lonean.vexmineplus.client.cosmetics.capes.CapeLook
import dev.lonean.vexmineplus.client.cosmetics.capes.CapeProvider
import dev.lonean.vexmineplus.client.cosmetics.capes.CapeSource
import dev.lonean.vexmineplus.client.cosmetics.capes.CapeTarget
import dev.lonean.vexmineplus.client.cosmetics.capes.CapeTier
import dev.lonean.vexmineplus.client.utils.ClientPlatform
import dev.lonean.vexmineplus.compat.Mods
import dev.lonean.vexmineplus.compat.Reflect
import dev.lonean.vexmineplus.compat.ReflectiveHook
import net.minecraft.resources.Identifier
import org.apache.logging.log4j.LogManager
import java.lang.invoke.MethodHandle
import java.lang.invoke.MethodHandles
import java.util.UUID

/**
 * Lonean's cape mod. It puts its cape into the skin of the player wearing it, so in a world the cape is already there
 * and VexminePlus only decides whether it stays. Previews VexminePlus draws itself ask for the texture.
 *
 * Vexmine Capes 0.3.0 and newer answer through `VexmineCapesApi`. Older versions only have the methods on their main
 * class, which can't say whether a cape has elytra art.
 */
internal object VexmineCapesSource : CapeSource {
    private const val MOD_ID = "vexmine-capes"
    private const val API = "dev.lonean.vexminecapes.integration.VexmineCapesApi"
    private const val MAIN = "dev.lonean.vexminecapes.VexmineCapes"

    private val hook = ReflectiveHook(LogManager.getLogger("VexminePlus/VexmineCapes"))

    override val provider = CapeProvider.VEXMINE_CAPES
    override val tier = CapeTier.SHOW_HIDE
    override val editLabel: String? get() = if (available()) "Open Vexmine Capes" else null

    private class Access(
        val capeTexture: MethodHandle,
        val capeHasElytra: MethodHandle?,
        val developer: MethodHandle,
        val openSettings: MethodHandle,
    )

    private val access: Access? by lazy {
        if (!Mods.loaded(MOD_ID)) return@lazy null
        hook.attempt("Vexmine Capes changed, so VexminePlus can't place its capes in your cape order", null) {
            val lookup = MethodHandles.publicLookup()
            val api = Reflect.find(API)
            if (api != null) {
                Access(
                    capeTexture = lookup.unreflect(api.getMethod("capeTexture", UUID::class.java)),
                    capeHasElytra = lookup.unreflect(api.getMethod("capeHasElytra", UUID::class.java)),
                    developer = lookup.unreflect(api.getMethod("isDeveloper")),
                    openSettings = lookup.unreflect(api.getMethod("openSettings")),
                )
            } else {
                val main = Reflect.find(MAIN) ?: error("Vexmine Capes has no main class")
                Access(
                    capeTexture = lookup.unreflect(main.getMethod("capeOf", UUID::class.java)),
                    capeHasElytra = null,
                    developer = lookup.unreflect(main.getMethod("isDeveloper")),
                    openSettings = lookup.unreflect(main.getMethod("openMenu")),
                )
            }
        }
    }

    override fun available(): Boolean = access != null && !hook.broken

    override fun capeFor(target: CapeTarget): CapeLook {
        if (target.below == provider) return CapeLook.Below
        val access = access ?: return CapeLook.None
        if (hook.broken) return CapeLook.None
        return hook.attempt("Could not read a Vexmine Capes cape", CapeLook.None) {
            val texture = access.capeTexture.invoke(target.id) as Identifier? ?: return@attempt CapeLook.None
            // A cape without elytra art leaves the elytra as it was, as in a world. Vexmine Capes 0.2.0 can't tell.
            val elytra = access.capeHasElytra?.invoke(target.id) as Boolean? ?: true
            CapeLook.Texture(texture, raw = true, elytra = elytra)
        }
    }

    override suspend fun openEditor(): String? {
        val access = access ?: return null
        ClientPlatform.runOnMain {
            hook.attempt("Could not open Vexmine Capes", Unit) { access.openSettings.invoke() }
        }
        return null
    }

    fun isDeveloper(): Boolean {
        val access = access ?: return false
        if (hook.broken) return false
        return hook.attempt("Could not ask Vexmine Capes about your account", false) { access.developer.invoke() as Boolean }
    }
}
