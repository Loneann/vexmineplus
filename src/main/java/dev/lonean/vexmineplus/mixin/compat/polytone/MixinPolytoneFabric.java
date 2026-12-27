package dev.lonean.vexmineplus.mixin.compat.polytone;

import org.polyfrost.lint.annotations.AllowInjector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.mehvahdjukaar.polytone.platform.PolytoneFabric", remap = false)
public class MixinPolytoneFabric {
    @AllowInjector.CancellableInject(reason = "Polytone's own registration must not run, and no other mod hooks it")
    @Inject(method = "addToProfiles", at = @At("HEAD"), cancellable = true, remap = false, require = 0, expect = 0)
    private static void vexmineplus$particleHitboxesOffByDefault(CallbackInfo ci) {
        ci.cancel();
    }
}
