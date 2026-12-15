package dev.lonean.vexmineplus.mixin.client.cosmetics;

//? if > 1.8.9 {
import dev.lonean.vexmineplus.client.emotes.playback.EmoteController;
import dev.lonean.vexmineplus.client.gui.pausescreen.PauseAvatar;
import dev.lonean.vexmineplus.client.lobby.LobbyHerobrine;
import dev.lonean.vexmineplus.client.render.PlayerRenderContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >= 1.21.11 {
import net.minecraft.client.model.player.PlayerModel;
//?}

//? if >= 1.21.10 {
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
//?}

//? if >= 1.21.4 {
import dev.lonean.vexmineplus.client.cosmetics.access.AvatarEmoteRenderAccess;
//?}

//? if < 1.21.11 {
/*import net.minecraft.client.model.PlayerModel;
*///?}

//? if = 1.21.1 {
/*import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;
import dev.lonean.vexmineplus.client.cosmetics.access.PlayerEmotesAccess;
import dev.lonean.vexmineplus.client.cosmetics.access.PlayerModelRootAccess;
import org.spongepowered.asm.mixin.Unique;
*///?}

@Mixin(PlayerModel.class)
public class MixinPlayerModel
    //? if < 1.21.4
    //implements PlayerModelRootAccess
{

    //? if < 1.21.4 {
    /*@Unique
    private ModelPart vexmineplus$root;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void vexmineplus$captureRoot(ModelPart root, boolean thinArms, CallbackInfo ci) {
        vexmineplus$root = root;
    }

    @Override
    public ModelPart vexmineplus$root() {
        return vexmineplus$root;
    }

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("HEAD"))
    private void vexmineplus$resetRoot(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float yRot, float xRot, CallbackInfo ci) {
        vexmineplus$root.getAllParts().forEach(ModelPart::resetPose);
    }

    @Unique
    private boolean vexmineplus$tilted;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("RETURN"))
    private void vexmineplus$tiltHerobrine(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float yRot, float xRot, CallbackInfo ci) {
        PlayerModel model = (PlayerModel) (Object) this;
        float tilt = entity == null ? 0f : LobbyHerobrine.tilt(entity.getId());
        if (tilt == 0f && !vexmineplus$tilted) return;
        vexmineplus$tilted = tilt != 0f;
        model.head.zRot = tilt;
        model.hat.zRot = tilt;
    }
    *///?}

    //? if >= 1.21.10 {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("RETURN"))
    private void vexmineplus$tiltHerobrine(AvatarRenderState state, CallbackInfo ci) {
        ((PlayerModel) (Object) this).head.zRot += LobbyHerobrine.tilt(state.id);
    }
    //?}

    //? if >= 1.21.10 {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("RETURN"))
    private void vexmineplus$applyEmote(AvatarRenderState state, CallbackInfo ci) {
        PauseAvatar.breathe((PlayerModel) (Object) this, state);
    //?} else {
    /*@Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("RETURN"))
    private void vexmineplus$applyEmote(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float yRot, float xRot, CallbackInfo ci) {
        PauseAvatar.breathe((PlayerModel) (Object) this, entity);
        if (!(entity instanceof AbstractClientPlayer player) || !(player instanceof PlayerEmotesAccess playerAccess))
            return;

        EmoteController controller = playerAccess.vexmineplus$emoteController();
        if (!controller.isActive())
            return;

        PlayerModel model = (PlayerModel) (Object) this;
        controller.applyToModel(model, PlayerRenderContext.Companion.from(player, 0f, limbSwingAmount, ageInTicks));
        return;
    *///?}
        //? if >= 1.21.4 {
        if (!(state instanceof AvatarEmoteRenderAccess renderAccess))
            return;

        EmoteController controller = renderAccess.vexmineplus$boundEmoteController();
        if (!controller.isActive())
            return;

        PlayerModel model = (PlayerModel) (Object) this;
        controller.applyToModel(model, PlayerRenderContext.Companion.from(state));
        //?}
    }
}
//?} else {
/*import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.entity.Entity;
import dev.lonean.vexmineplus.client.cosmetics.access.ModelPartScaleAccess;
import dev.lonean.vexmineplus.client.cosmetics.access.PlayerModelRootAccess;
import dev.lonean.vexmineplus.client.emotes.playback.EmotePoser;
import dev.lonean.vexmineplus.client.gui.pausescreen.PauseAvatar;
import dev.lonean.vexmineplus.client.lobby.LobbyHerobrine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class MixinPlayerModel implements PlayerModelRootAccess {
    @Shadow public ModelPart head;
    @Shadow public ModelPart hat;
    @Shadow public ModelPart body;
    @Shadow public ModelPart rightArm;
    @Shadow public ModelPart leftArm;
    @Shadow public ModelPart rightLeg;
    @Shadow public ModelPart leftLeg;

    @Unique
    private ModelPart vexmineplus$root;

    @Unique
    private float[] vexmineplus$pivots;

    @Unique
    private boolean vexmineplus$posed;

    @Unique
    private boolean vexmineplus$tilted;

    @Unique
    private ModelPart[] vexmineplus$parts() {
        return new ModelPart[]{head, hat, body, rightArm, leftArm, rightLeg, leftLeg};
    }

    @Override
    public ModelPart vexmineplus$root() {
        if (vexmineplus$root == null) {
            HumanoidModel model = (HumanoidModel) (Object) this;
            vexmineplus$root = new ModelPart(model);
            model.parts.remove(vexmineplus$root);
        }
        return vexmineplus$root;
    }

    @Override
    public void vexmineplus$resetPart(ModelPart part) {
        ModelPart[] parts = vexmineplus$parts();
        for (int i = 0; i < parts.length; i++) {
            if (parts[i] == part) {
                part.x = vexmineplus$pivots[i * 3];
                part.y = vexmineplus$pivots[i * 3 + 1];
                part.z = vexmineplus$pivots[i * 3 + 2];
                part.rotationX = part.rotationY = part.rotationZ = 0f;
                ((ModelPartScaleAccess) part).vexmineplus$setScale(1f, 1f, 1f);
                return;
            }
        }
        if (part == vexmineplus$root) {
            part.x = part.y = part.z = 0f;
            part.rotationX = part.rotationY = part.rotationZ = 0f;
            ((ModelPartScaleAccess) part).vexmineplus$setScale(1f, 1f, 1f);
        }
    }

    @Override
    public void vexmineplus$copyRest(ModelPart part, float[] out) {
        ModelPart[] parts = vexmineplus$parts();
        for (int i = 0; i < parts.length; i++) {
            if (parts[i] == part && vexmineplus$pivots != null) {
                out[0] = vexmineplus$pivots[i * 3];
                out[1] = vexmineplus$pivots[i * 3 + 1];
                out[2] = vexmineplus$pivots[i * 3 + 2];
                return;
            }
        }
        out[0] = out[1] = out[2] = 0f;
    }

    @Override
    public void vexmineplus$markPosed() {
        vexmineplus$posed = true;
    }

    @Inject(method = "setupAnimation", at = @At("RETURN"))
    private void vexmineplus$breathePauseAvatar(float walkAnimationProgress, float walkAnimationSpeed, float bob, float yaw, float pitch, float scale, Entity entity, CallbackInfo ci) {
        PauseAvatar.breathe((HumanoidModel) (Object) this, entity);
    }

    @Override
    public void vexmineplus$resetPose() {
        vexmineplus$capturePivots();
        vexmineplus$posed = false;
        for (ModelPart part : vexmineplus$parts()) vexmineplus$resetPart(part);
        vexmineplus$resetPart(vexmineplus$root());
    }

    @Unique
    private void vexmineplus$capturePivots() {
        if (vexmineplus$pivots != null) return;
        ModelPart[] parts = vexmineplus$parts();
        vexmineplus$pivots = new float[parts.length * 3];
        for (int i = 0; i < parts.length; i++) {
            vexmineplus$pivots[i * 3] = parts[i].x;
            vexmineplus$pivots[i * 3 + 1] = parts[i].y;
            vexmineplus$pivots[i * 3 + 2] = parts[i].z;
        }
    }

    @Inject(method = "setupAnimation", at = @At("HEAD"))
    private void vexmineplus$resetEmotePose(float walkAnimationProgress, float walkAnimationSpeed, float bob, float yaw, float pitch, float scale, Entity entity, CallbackInfo ci) {
        vexmineplus$capturePivots();
        if (vexmineplus$posed) vexmineplus$resetPose();
    }

    @Inject(method = "setupAnimation", at = @At("RETURN"))
    private void vexmineplus$tiltHerobrine(float walkAnimationProgress, float walkAnimationSpeed, float bob, float yaw, float pitch, float scale, Entity entity, CallbackInfo ci) {
        float tilt = entity == null ? 0f : LobbyHerobrine.tilt(entity.getNetworkId());
        if (tilt == 0f && !vexmineplus$tilted) return;
        vexmineplus$tilted = tilt != 0f;
        head.rotationZ = tilt;
        hat.rotationZ = tilt;
    }

    @Inject(method = "setupAnimation", at = @At("RETURN"))
    private void vexmineplus$applyEmote(float walkAnimationProgress, float walkAnimationSpeed, float bob, float yaw, float pitch, float scale, Entity entity, CallbackInfo ci) {
        EmotePoser.afterSetupAnimation((HumanoidModel) (Object) this, entity, walkAnimationSpeed, bob);
    }
}
*///?}
