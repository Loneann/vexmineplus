package dev.lonean.vexmineplus.mixin.client.apollo;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.sugar.Local;
import dev.lonean.vexmineplus.client.apollo.ApolloEntityEffects;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >= 1.21.10 {
import net.minecraft.client.renderer.feature.FlameFeatureRenderer;
//?} else {
/*import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
*///?}

//? if >= 1.21.4 {
import net.minecraft.client.renderer.entity.state.EntityRenderState;
//?} else {
/*import net.minecraft.world.entity.Entity;
*///?}

/**
 * Apollo coloured fire: while the flames of an entity the server recoloured are drawn, every fire vertex takes that
 * colour instead of white.
 */
//? if >= 1.21.10 {
@Mixin(FlameFeatureRenderer.class)
//?} else {
/*@Mixin(EntityRenderDispatcher.class)
*///?}
public class MixinApolloFire {
    @Unique
    private static @Nullable Integer vexmineplus$fireColor;

    //? if >= 26.2 {
    @Inject(method = "prepare", at = @At("HEAD"))
    private void vexmineplus$beginFire(CallbackInfo ci, @Local(argsOnly = true) FlameFeatureRenderer.Submit submit) {
        vexmineplus$fireColor = ApolloEntityEffects.fireColor(submit.entityRenderState().vexmineplus$apolloUuid());
    }

    @Inject(method = "prepare", at = @At("RETURN"))
    //?} elif >= 1.21.4 {
    /*@Inject(method = "renderFlame", at = @At("HEAD"))
    private void vexmineplus$beginFire(CallbackInfo ci, @Local(argsOnly = true) EntityRenderState state) {
        vexmineplus$fireColor = ApolloEntityEffects.fireColor(state.vexmineplus$apolloUuid());
    }

    @Inject(method = "renderFlame", at = @At("RETURN"))
    *///?} else {
    /*@Inject(method = "renderFlame", at = @At("HEAD"))
    private void vexmineplus$beginFire(CallbackInfo ci, @Local(argsOnly = true) Entity entity) {
        vexmineplus$fireColor = ApolloEntityEffects.fireColor(entity.getUUID());
    }

    @Inject(method = "renderFlame", at = @At("RETURN"))
    *///?}
    private void vexmineplus$endFire(CallbackInfo ci) {
        vexmineplus$fireColor = null;
    }

    @ModifyArg(
            method = "fireVertex",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;setColor(I)Lcom/mojang/blaze3d/vertex/VertexConsumer;")
    )
    private static int vexmineplus$fireVertexColor(int color) {
        Integer apollo = vexmineplus$fireColor;
        return apollo == null ? color : apollo | 0xFF000000;
    }
}
//?}
