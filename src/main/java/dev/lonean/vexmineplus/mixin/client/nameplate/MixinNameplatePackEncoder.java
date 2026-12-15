package dev.lonean.vexmineplus.mixin.client.nameplate;

//? if >= 1.21.5 {
import dev.lonean.vexmineplus.client.nameplate.material.NameplateShaderPacks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >= 26.3 {
import com.mojang.renderpearl.backend.opengl.GlRenderPipeline;
//?} else {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}

//? if >= 26.3 {
@Mixin(targets = "com.mojang.renderpearl.backend.opengl.GlCommandEncoder")
//?} else {
/*@Mixin(targets = "com.mojang.blaze3d.opengl.GlCommandEncoder")
*///?}
public class MixinNameplatePackEncoder {
    @Shadow
    //? if >= 26.3 {
    private GlRenderPipeline lastPipeline;
    //?} else {
    /*private RenderPipeline lastPipeline;
    *///?}

    //? if >= 26.3 {
    @Inject(method = "setupDraw", at = @At("RETURN"))
    private void vexmineplus$drawIntoShaderPack(CallbackInfo ci) {
        NameplateShaderPacks.redirect(this.lastPipeline);
    }
    //?} else {
    /*@Inject(method = "applyPipelineState", at = @At("HEAD"))
    private void vexmineplus$unlockShaderPackBlend(RenderPipeline pipeline, CallbackInfo ci) {
        NameplateShaderPacks.unlockBlend(pipeline);
    }

    @Inject(method = "trySetup", at = @At("RETURN"))
    private void vexmineplus$drawIntoShaderPack(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) NameplateShaderPacks.redirect(this.lastPipeline);
    }
    *///?}

    //? if >= 26.3 {
    @Inject(method = {"executeDraw", "executeDraws", "executeDrawIndirect"}, at = @At("TAIL"))
    //?} elif >= 26.2 {
    /*@Inject(method = {"executeDraw", "executeDrawMultiple", "executeDraws", "executeDrawIndirect"}, at = @At("TAIL"))
    *///?} else {
    /*@Inject(method = {"executeDraw", "executeDrawMultiple"}, at = @At("TAIL"))
    *///?}
    private void vexmineplus$restoreAfterDraw(CallbackInfo ci) {
        NameplateShaderPacks.restore();
    }

    //? if >= 26.2 {
    @Inject(method = "submitRenderPass", at = @At("HEAD"))
    //?} else {
    /*@Inject(method = "finishRenderPass", at = @At("HEAD"))
    *///?}
    private void vexmineplus$restoreAtPassEnd(CallbackInfo ci) {
        NameplateShaderPacks.restore();
    }
}
//?}
