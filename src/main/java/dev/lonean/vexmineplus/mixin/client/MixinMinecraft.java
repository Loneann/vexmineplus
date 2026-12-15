package dev.lonean.vexmineplus.mixin.client;

//? if > 1.8.9
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import org.objectweb.asm.Opcodes;
import dev.lonean.vexmineplus.client.features.DefaultSettings;
import dev.lonean.vexmineplus.client.gui.MenuPanorama;
import dev.lonean.vexmineplus.client.utils.ClientPlatform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if = 1.8.9 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.options.GameOptions;
import dev.lonean.vexmineplus.VexminePlusEntrypoint;
*///?}

@Mixin(value = Minecraft.class, priority = 1500)
public class MixinMinecraft {
    //? if > 1.8.9 {
    @Inject(method = "<init>", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;options:Lnet/minecraft/client/Options;", opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER))
    private void vexmineplus$applyVsyncDefaultBeforeWindow(CallbackInfo ci) {
        DefaultSettings.applyVsyncBeforeWindow();
    }

    @Inject(method = "runTick", at = @At("HEAD"))
    private void vexmineplus$beginMenuBackdropFrame(boolean renderLevel, CallbackInfo ci) {
        MenuPanorama.beginPass();
    }
    //?} else {
    /*@Inject(method = "runGame", at = @At("HEAD"))
    private void vexmineplus$beginMenuBackdropFrame(CallbackInfo ci) {
        MenuPanorama.beginPass();
    }

    @ModifyExpressionValue(method = "tick", at = @At(value = "CONSTANT", args = "intValue=59"))
    private int vexmineplus$hideScreenKey(int key) {
        return VexminePlusEntrypoint.remap(VexminePlusEntrypoint.hideScreen, key);
    }

    @ModifyExpressionValue(method = "tick", at = @At(value = "CONSTANT", args = "intValue=61"))
    private int vexmineplus$customDebugKey(int key) {
        return VexminePlusEntrypoint.remap(VexminePlusEntrypoint.customDebug, key);
    }

    @ModifyExpressionValue(method = "tick", at = @At(value = "CONSTANT", args = "intValue=62"))
    private int vexmineplus$clearShadersKey(int key) {
        return VexminePlusEntrypoint.remap(VexminePlusEntrypoint.clearShaders, key);
    }

    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screen/Screen;isControlDown()Z"))
    private boolean vexmineplus$dropStackModifier(boolean controlDown) {
        return controlDown || GameOptions.isPressed(VexminePlusEntrypoint.dropModifier);
    }
    *///?}

    //? if >= 26.1 {
    @ModifyExpressionValue(method = "renderFrame", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/FramerateLimitTracker;getFramerateLimit()I"))
    //?} elif >= 1.21.4 {
    /*@ModifyExpressionValue(method = "runTick", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/FramerateLimitTracker;getFramerateLimit()I"))
    *///?} elif > 1.8.9 {
    /*@ModifyExpressionValue(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;getFramerateLimit()I"))
    *///?} else {
    /*@ModifyExpressionValue(method = {"runGame", "isFramerateValid"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;getMaxFramerate()I"))
    *///?}
    private int vexmineplus$throttleMinimizedMenu(int limit) {
        return ClientPlatform.INSTANCE.menuFrameLimit(limit);
    }
}
