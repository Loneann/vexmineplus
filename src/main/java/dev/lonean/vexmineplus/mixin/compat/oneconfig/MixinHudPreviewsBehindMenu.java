package dev.lonean.vexmineplus.mixin.compat.oneconfig;

import dev.lonean.vexmineplus.client.gui.MenuHudPreviews;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Opts every HUD out of OneConfig's previews behind the settings menu unless the player turned them on.
 * OneConfig's own {@code HudManager.isPreviewing} reads this, so the HUD editor keeps its previews
 */
@Pseudo
@Mixin(targets = "org.polyfrost.oneconfig.api.hud.v1.Hud", remap = false)
public class MixinHudPreviewsBehindMenu {
    // order 1100 lets other mods' HEAD injections run before this skips the method
    @Inject(method = "getPreviewsBehindMenu", at = @At("HEAD"), cancellable = true, remap = false, require = 0, order = 1100)
    private void vexmineplus$previewOnlyInEditor(CallbackInfoReturnable<Boolean> cir) {
        if (!MenuHudPreviews.allowed()) cir.setReturnValue(false);
    }
}
