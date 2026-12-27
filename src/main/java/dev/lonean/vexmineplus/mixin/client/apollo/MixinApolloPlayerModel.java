package dev.lonean.vexmineplus.mixin.client.apollo;

//? if > 1.8.9 {
import net.minecraft.client.model.geom.ModelPart;
import dev.lonean.vexmineplus.client.apollo.ApolloEntityEffects;
import dev.lonean.vexmineplus.server.apollo.Limb;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

//? if >= 1.21.11 {
import net.minecraft.client.model.player.PlayerModel;
//?} else {
/*import net.minecraft.client.model.PlayerModel;*/
//?}

//? if >= 1.21.10 {
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
//?} elif >= 1.21.4 {
/*import net.minecraft.client.renderer.entity.state.PlayerRenderState;
*///?} else {
/*import net.minecraft.world.entity.LivingEntity;
*///?}

/**
 * Apollo limb module: hides the body parts the server picked. Vanilla sets every part's
 * visibility again for each player except the head's, so a head hidden here is shown again for the next player.
 */
@Mixin(PlayerModel.class)
public class MixinApolloPlayerModel {
    @Unique
    private boolean vexmineplus$apolloHidHead;

    //? if >= 1.21.10 {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("RETURN"))
    private void vexmineplus$apolloHideParts(AvatarRenderState state, CallbackInfo ci) {
        vexmineplus$apply(state.vexmineplus$apolloUuid());
    }
    //?} elif >= 1.21.4 {
    /*@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/PlayerRenderState;)V", at = @At("RETURN"))
    private void vexmineplus$apolloHideParts(PlayerRenderState state, CallbackInfo ci) {
        vexmineplus$apply(state.vexmineplus$apolloUuid());
    }
    *///?} else {
    /*@Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("RETURN"))
    private void vexmineplus$apolloHideParts(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float yRot, float xRot, CallbackInfo ci) {
        vexmineplus$apply(entity.getUUID());
    }
    *///?}

    @Unique
    private void vexmineplus$apply(@Nullable UUID uuid) {
        //~ if < 1.21.4 'PlayerModel model = (PlayerModel)' -> 'PlayerModel<?> model = (PlayerModel<?>)'
        PlayerModel model = (PlayerModel) (Object) this;
        if (vexmineplus$apolloHidHead) {
            model.head.visible = true;
            vexmineplus$apolloHidHead = false;
        }
        if (!ApolloEntityEffects.hasHiddenBodyParts(uuid)) return;
        vexmineplus$part(uuid, Limb.Body.HEAD, model.head, model.hat);
        vexmineplus$part(uuid, Limb.Body.TORSO, model.body, model.jacket);
        vexmineplus$part(uuid, Limb.Body.LEFT_ARM, model.leftArm, model.leftSleeve);
        vexmineplus$part(uuid, Limb.Body.RIGHT_ARM, model.rightArm, model.rightSleeve);
        vexmineplus$part(uuid, Limb.Body.LEFT_LEG, model.leftLeg, model.leftPants);
        vexmineplus$part(uuid, Limb.Body.RIGHT_LEG, model.rightLeg, model.rightPants);
        vexmineplus$apolloHidHead = !model.head.visible;
    }

    @Unique
    private void vexmineplus$part(@Nullable UUID uuid, Limb.Body part, ModelPart base, ModelPart overlay) {
        if (!ApolloEntityEffects.isBodyPartHidden(uuid, part)) return;
        base.visible = false;
        overlay.visible = false;
    }
}
//?}
