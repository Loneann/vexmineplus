package dev.lonean.vexmineplus.mixin.client.nameplate;

//? if >= 26.3 {
import com.mojang.renderpearl.backend.opengl.GlRenderPipeline;
import dev.lonean.vexmineplus.client.nameplate.material.NameplateShaderPacks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GlRenderPipeline.class)
public class MixinNameplatePackPipeline {
    @Inject(method = "bind", at = @At("HEAD"))
    private void vexmineplus$unlockShaderPackBlend(CallbackInfo ci) {
        NameplateShaderPacks.unlockBlend(this);
    }
}
//?}
