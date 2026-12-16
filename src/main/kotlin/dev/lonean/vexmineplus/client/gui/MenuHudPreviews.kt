package dev.lonean.vexmineplus.client.gui

import dev.lonean.vexmineplus.client.VexminePlusConfig
import org.polyfrost.oneconfig.api.hud.v1.HudManager

/**
 * OneConfig shows every HUD in editing mode behind its settings menu: example content such as a sample boss
 * bar or scoreboard, with outlines. With [VexminePlusConfig.hudPreviewsBehindMenus] off, HUDs behind the
 * menu stay as they are in game and only the Edit HUD screen previews them
 *
 * HUDs that follow OneConfig's [org.polyfrost.oneconfig.api.hud.v1.Hud.previewsBehindMenu] are switched by
 * `MixinHudPreviewsBehindMenu`. Those that check [HudManager.isEditing] themselves go through [editing]
 */
object MenuHudPreviews {
    /** Whether HUDs may show example content while the settings menu is open */
    @JvmStatic
    fun allowed(): Boolean = VexminePlusConfig.hudPreviewsBehindMenus

    /**
     * [HudManager.isEditing] as a HUD should see it when deciding what to draw. With previews behind menus
     * off, only the HUD editor counts as editing, so an open settings menu leaves the HUD as in game
     */
    @JvmStatic
    fun editing(editing: Boolean): Boolean = editing && (allowed() || HudManager.isEditorOpen)

    /** Redraws the HUDs so a change to the setting shows right away, even behind the open menu */
    fun refresh() {
        HudManager.invalidate()
    }
}
