package dev.lonean.vexmineplus.client.nameplate

import dev.lonean.vexmineplus.client.VexminePlusBadge
import dev.lonean.vexmineplus.client.VexminePlusCosmeticsConfig
import dev.lonean.vexmineplus.client.nameplate.engine.NameplateBundleInfo
import dev.lonean.vexmineplus.client.nameplate.render.NameplateDrawSources
import dev.lonean.vexmineplus.client.nameplate.render.NameplateDrawTag
import dev.lonean.vexmineplus.client.network.http.responses.BodySlot
import java.util.UUID

object NameplateBadges {
    const val NONE: Int = NameplateDrawTag.BADGE_NONE
    const val RESERVE: Int = NameplateBundleInfo.BADGE_RESERVE
    const val CARRIED: Int = NameplateBundleInfo.BADGE_CARRIED
    const val PLACED: Int = NameplateBundleInfo.BADGE_PLACED

    @JvmStatic
    fun placement(wearer: UUID): Int {
        if (!VexminePlusCosmeticsConfig.isVisible(BodySlot.Nameplate, wearer)) return NONE
        val equip = NameplateWearers.resolve(wearer) ?: return NONE
        return try {
            NameplateDrawSources.current.badgePlacement(equip)
        } catch (e: RuntimeException) {
            NONE
        }
    }

    @JvmStatic
    fun shown(wearer: UUID): Boolean = VexminePlusBadge.shouldBadge(wearer)
}
