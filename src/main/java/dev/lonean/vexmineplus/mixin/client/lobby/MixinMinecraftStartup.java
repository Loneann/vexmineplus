package dev.lonean.vexmineplus.mixin.client.lobby;

//? if = 1.8.9 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureManager;
import dev.lonean.vexmineplus.client.lobby.StartupOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MixinMinecraftStartup {
    @Inject(method = "renderLoadingScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;updateDisplay()V"))
    private void vexmineplus$brandSplash(TextureManager textureManager, CallbackInfo ci) {
        StartupOverlay.legacySplash();
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void vexmineplus$initDone(CallbackInfo ci) {
        StartupOverlay.legacyInitDone();
    }
}
*///?}
