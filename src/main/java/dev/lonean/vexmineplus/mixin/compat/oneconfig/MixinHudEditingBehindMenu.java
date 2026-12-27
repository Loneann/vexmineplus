package dev.lonean.vexmineplus.mixin.compat.oneconfig;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.lonean.vexmineplus.client.gui.MenuHudPreviews;
import org.polyfrost.oneconfig.api.hud.v1.HudManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * HUDs that decide on example content with {@code HudManager.isEditing} instead of OneConfig's
 * {@code isPreviewing}, so {@link MixinHudPreviewsBehindMenu} doesn't reach them. For these, only the HUD
 * editor counts as editing unless the player turned previews behind menus on
 *
 * OneConfig's own uses of {@code isEditing} are left alone, since it also keeps clicks on the menu from
 * reaching interactive HUDs behind it
 */
@Pseudo
@Mixin(
        targets = {
                "dev.deftu.screencapper.gui.ScreenshotPreviewHud",
                "org.polyfrost.polysprint.client.PolySprintHud",
                "org.polyfrost.evergreenhud.client.hud.ArmorHud",
                "org.polyfrost.evergreenhud.client.hud.battery.BatteryHud",
                "org.polyfrost.evergreenhud.client.hud.CustomImageHud",
                "org.polyfrost.evergreenhud.client.hud.InventoryHud",
                "org.polyfrost.evergreenhud.client.hud.ItemCounterHud",
                "org.polyfrost.evergreenhud.client.hud.ItemCounterHud$setup$$inlined$eventHandler$1",
                "org.polyfrost.evergreenhud.client.hud.ItemTrackerHud",
                "org.polyfrost.evergreenhud.client.hud.ItemTrackerHud$setup$$inlined$eventHandler$1",
                "org.polyfrost.evergreenhud.client.hud.LoreHud$setup$$inlined$eventHandler$1",
                "org.polyfrost.evergreenhud.client.hud.PositionHud",
                "org.polyfrost.evergreenhud.client.hud.media.LyricsHud",
                "org.polyfrost.evergreenhud.client.hud.media.MediaHud",
                "org.polyfrost.evergreenhud.client.hud.potion.PotionEffectsHud",
                "org.polyfrost.evergreenhud.client.hud.potion.PotionEffectsHud$Companion",
                "org.polyfrost.evergreenhud.client.hud.potion.PotionEffectsHud$setup$$inlined$eventHandler$1",
        },
        remap = false
)
public class MixinHudEditingBehindMenu {
    // static so it also fits the static methods Kotlin compiles lambdas into
    @WrapOperation(
            method = "*",
            at = @At(value = "INVOKE", target = "Lorg/polyfrost/oneconfig/api/hud/v1/HudManager;isEditing()Z", remap = false),
            remap = false,
            require = 0
    )
    private static boolean vexmineplus$editingOnlyInEditor(HudManager manager, Operation<Boolean> original) {
        return MenuHudPreviews.editing(original.call(manager));
    }
}
