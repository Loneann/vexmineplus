package dev.lonean.vexmineplus.mixin.client.apollo;

//? if = 1.8.9 {
/*import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.world.entity.LivingEntity;
import dev.lonean.vexmineplus.client.apollo.ApolloEntityEffects;
import dev.lonean.vexmineplus.client.apollo.ApolloNametags;
import dev.lonean.vexmineplus.client.apollo.ApolloServerRules;
import dev.lonean.vexmineplus.client.apollo.ApolloStaffMods;
import dev.lonean.vexmineplus.server.apollo.Nametag;
import dev.lonean.vexmineplus.server.apollo.StaffMod;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// 1.8.9: Apollo nametags (VexminePlus draws them, the server's render distance applies), the entity module's flip and the
// glow module's outline colour, on the living-entity renderer.
@Mixin(LivingEntityRenderer.class)
public class MixinApolloLegacyLivingRenderer {
    @Shadow
    protected boolean renderMarker;

    @Unique
    private static @Nullable LivingEntity vexmineplus$solidEntity;

    @Inject(method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;)Z", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$apolloNametag(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        boolean staffDraws = entity instanceof Player && ApolloStaffMods.isEnabled(StaffMod.Mod.NAMETAGS);
        if (staffDraws || ApolloNametags.isHidden(entity.getUuid())) cir.setReturnValue(false);
    }

    // a SHOWN override forces the tag past the scoreboard team rule, like on Lunar; entities are matched by identity
    @SuppressWarnings("ReferenceEquality")
    @ModifyReturnValue(method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;)Z", at = @At("RETURN"))
    private boolean vexmineplus$forceApolloNametag(boolean shown, LivingEntity entity) {
        if (shown) return true;
        Nametag.Override override = ApolloNametags.INSTANCE.override(entity.getUuid());
        if (override == null || override.getVisibility() != Nametag.Visibility.SHOWN) return false;
        Minecraft mc = Minecraft.getInstance();
        return Minecraft.renderNames() && mc.player != null && entity != mc.player && !entity.isInvisibleTo(mc.player);
    }

    @ModifyExpressionValue(method = "renderNameTag(Lnet/minecraft/world/entity/LivingEntity;DDD)V", at = @At(value = "CONSTANT", args = "floatValue=64.0"))
    private float vexmineplus$apolloNametagDistance(float distance) {
        return (float) ApolloServerRules.nametagDistance(distance);
    }

    @ModifyExpressionValue(method = "renderNameTag(Lnet/minecraft/world/entity/LivingEntity;DDD)V", at = @At(value = "CONSTANT", args = "floatValue=32.0"))
    private float vexmineplus$apolloSneakingNametagDistance(float distance) {
        return Math.min(distance, (float) ApolloServerRules.nametagDistance(distance));
    }

    @Inject(method = "applyRotation(Lnet/minecraft/world/entity/LivingEntity;FFF)V", at = @At("TAIL"))
    private void vexmineplus$apolloFlip(LivingEntity entity, float age, float bodyYaw, float tickDelta, CallbackInfo ci) {
        if (!ApolloEntityEffects.isFlipped(entity.getId(), entity.getUuid())) return;
        GlStateManager.translatef(0.0F, entity.height + 0.1F, 0.0F);
        GlStateManager.rotatef(180.0F, 0.0F, 0.0F, 1.0F);
    }

    // The outline pass shows an invisible entity the server made glow, like the glowing effect on newer versions
    @ModifyExpressionValue(method = "renderModel(Lnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isInvisible()Z"))
    private boolean vexmineplus$apolloGlowInvisible(boolean invisible, LivingEntity entity) {
        return invisible && !(renderMarker && ApolloEntityEffects.glowColor(entity.getUuid()) != null);
    }

    @Inject(method = "setupSolidState(Lnet/minecraft/world/entity/LivingEntity;)Z", at = @At("HEAD"))
    private void vexmineplus$apolloGlowEntity(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        vexmineplus$solidEntity = entity;
    }

    @WrapOperation(method = "setupSolidState(Lnet/minecraft/world/entity/LivingEntity;)Z",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/GlStateManager;color4f(FFFF)V"))
    private void vexmineplus$apolloGlowColor(float red, float green, float blue, float alpha, Operation<Void> original) {
        LivingEntity entity = vexmineplus$solidEntity;
        vexmineplus$solidEntity = null;
        Integer glow = entity == null ? null : ApolloEntityEffects.glowColor(entity.getUuid());
        if (glow == null || glow == ApolloEntityEffects.TEAM_COLOR) {
            original.call(red, green, blue, alpha);
        } else {
            GlStateManager.color4f((glow >> 16 & 0xFF) / 255.0F, (glow >> 8 & 0xFF) / 255.0F, (glow & 0xFF) / 255.0F, alpha);
        }
    }
}
*///?}
