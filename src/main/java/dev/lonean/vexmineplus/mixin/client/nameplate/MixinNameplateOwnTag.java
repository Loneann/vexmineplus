package dev.lonean.vexmineplus.mixin.client.nameplate;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.lonean.vexmineplus.client.nameplate.NameplateOwnTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
//? if = 1.21.1
/*import net.minecraft.client.Minecraft;*/

@Mixin(LivingEntityRenderer.class)
public class MixinNameplateOwnTag {
    //? if >= 1.21.4 {
    @ModifyReturnValue(method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;D)Z", at = @At("RETURN"))
    private boolean vexmineplus$showOwnNameplate(boolean original, LivingEntity entity, double distanceToCameraSq) {
        return NameplateOwnTag.shows(original, entity, distanceToCameraSq);
    }
    //?} elif = 1.21.1 {
    /*@ModifyReturnValue(method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;)Z", at = @At("RETURN"))
    private boolean vexmineplus$showOwnNameplate(boolean original, LivingEntity entity) {
        if (original) return true;
        return NameplateOwnTag.shows(false, entity, Minecraft.getInstance().getEntityRenderDispatcher().distanceToSqr(entity));
    }
    *///?} else {
    /*@ModifyReturnValue(method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;)Z", at = @At("RETURN"))
    private boolean vexmineplus$showOwnNameplate(boolean original, LivingEntity entity) {
        if (original) return true;
        return NameplateOwnTag.shows(false, entity, NameplateOwnTag.cameraDistanceSq(entity));
    }
    *///?}
}
