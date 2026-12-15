package dev.lonean.vexmineplus.mixin.compat.dynamicfps;

import dev.lonean.vexmineplus.compat.DynamicFpsCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
//? if > 1.8.9 {
@Mixin(targets = "dynamic_fps.impl.DynamicFPSMod", remap = false)
//?} else {
/*@Mixin(targets = "net.lostluma.dynamic_fps.impl.fabric.DynamicFPSMod", remap = false)
*///?}
public class MixinDynamicFPSMod {
    //? if > 1.8.9 {
    @Inject(method = "checkForRender()Z", at = @At("HEAD"), remap = false, require = 0, expect = 0)
    private static void vexmineplus$trackAnimations(CallbackInfoReturnable<Boolean> cir) {
        DynamicFpsCompat.frame();
    }
    //?}

    @Inject(method = "checkForRender(J)Z", at = @At("HEAD"), cancellable = true, remap = false, require = 0, expect = 0)
    private static void vexmineplus$renderDuringAnimations(long timeSinceLastRender, CallbackInfoReturnable<Boolean> cir) {
        if (DynamicFpsCompat.holding()) cir.setReturnValue(true);
    }

    @Inject(method = "powerState", at = @At("HEAD"), cancellable = true, remap = false, require = 0, expect = 0)
    private static void vexmineplus$focusedDuringAnimations(CallbackInfoReturnable<Object> cir) {
        //? if = 1.8.9 {
        /*DynamicFpsCompat.frame();
        *///?}
        Object held = DynamicFpsCompat.heldState();
        if (held != null) cir.setReturnValue(held);
    }
}
