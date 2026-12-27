//~ identifier
package dev.lonean.vexmineplus.mixin.client.cosmetics;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.resources.Identifier;
import dev.lonean.vexmineplus.client.cosmetics.CachedCape;
import dev.lonean.vexmineplus.client.cosmetics.CosmeticAssetCache;
import dev.lonean.vexmineplus.client.cosmetics.render.CapeLayers;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
//? if >= 1.21.11 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import dev.lonean.vexmineplus.compat.EntityModelFeaturesCompat;
//?} else {
/*import com.mojang.blaze3d.vertex.VertexConsumer;
import org.polyfrost.lint.annotations.AllowInjector;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
*///?}
//? if >= 1.21.11 && < 26.3 {
/*import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
*///?}

@Mixin(CapeLayer.class)
public abstract class MixinCapeLayer {
    //? if < 1.21.11 {
    /*@Unique
    private static final int vexmineplus$FULL_BRIGHT = 0xF000F0;
    *///?}

    @Unique
    private @Nullable RenderType vexmineplus$glow;

    //? if >= 1.21.11 {
    @WrapMethod(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V")
    private void vexmineplus$followRoot(PoseStack poseStack, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot, float xRot, Operation<Void> original) {
        poseStack.pushPose();
        try {
            if (!EntityModelFeaturesCompat.animatesRoot(((RenderLayer<?, ?>) (Object) this).getParentModel())) {
                ((RenderLayer<?, ?>) (Object) this).getParentModel().root().translateAndRotate(poseStack);
            }
            original.call(poseStack, collector, light, state, yRot, xRot);
        } finally {
            poseStack.popPose();
        }
    }

    @WrapOperation(method = "submit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;entitySolid(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/rendertype/RenderType;"))
    //?} else {
    /*@WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderType;entitySolid(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/RenderType;"))
    *///?}
    private RenderType vexmineplus$capeType(Identifier texture, Operation<RenderType> original) {
        CachedCape cape = CosmeticAssetCache.capeForTexture(texture);
        vexmineplus$glow = CapeLayers.glowType(cape);
        return cape != null ? CapeLayers.capeType(texture, cape) : original.call(texture);
    }

    //? if >= 26.3 {
    @WrapOperation(method = "submit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;III)V"))
    private void vexmineplus$capeGlow(SubmitNodeCollector collector, Model<?> model, Object state, PoseStack pose, RenderType type, int light, int overlay, int outline, Operation<Void> original) {
        original.call(collector, model, state, pose, type, light, overlay, outline);
    //?} elif >= 1.21.11 {
    /*@WrapOperation(method = "submit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V"))
    private void vexmineplus$capeGlow(SubmitNodeCollector collector, Model<?> model, Object state, PoseStack pose, RenderType type, int light, int overlay, int outline, ModelFeatureRenderer.CrumblingOverlay crumbling, Operation<Void> original) {
    original.call(collector, model, state, pose, type, light, overlay, outline, crumbling);
    *///?}
        //? if >= 1.21.11 {
        RenderType glow = vexmineplus$glow;
        vexmineplus$glow = null;
        if (glow != null) CapeLayers.submitGlow(collector, model, state, pose, glow, overlay);
    }
        //?} else {
        /*@WrapOperation(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/player/AbstractClientPlayer;FFFFFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/PlayerModel;renderCloak(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;II)V"))
        @AllowInjector.OriginalCall(reason = "The second call draws the cape again into the glow buffer")
        private void vexmineplus$capeGlow(PlayerModel<?> model, PoseStack pose, VertexConsumer buffer, int light, int overlay, Operation<Void> original, PoseStack unusedPose, MultiBufferSource buffers) {
            original.call(model, pose, buffer, light, overlay);
            RenderType glow = vexmineplus$glow;
            vexmineplus$glow = null;
            if (glow != null) original.call(model, pose, buffers.getBuffer(glow), vexmineplus$FULL_BRIGHT, overlay);
        }
        *///?}
}
//?}
