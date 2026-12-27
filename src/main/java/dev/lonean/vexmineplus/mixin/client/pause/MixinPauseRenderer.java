package dev.lonean.vexmineplus.mixin.client.pause;

import dev.lonean.vexmineplus.client.gui.pausescreen.PauseStage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
//?} else {
/*import java.nio.FloatBuffer;
import net.minecraft.client.renderer.GameRenderer;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}

//? if > 1.8.9 && < 26.1 {
/*import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}

@Mixin(GameRenderer.class)
public class MixinPauseRenderer {
    //? if > 1.8.9 {
    @Unique
    private static final Matrix4f vexmineplus$bobPose = new Matrix4f();

    @Unique
    private static final Matrix3f vexmineplus$bobNormal = new Matrix3f();

    @Inject(method = "render", at = @At("HEAD"))
    private void vexmineplus$stepPauseStage(CallbackInfo ci) {
        PauseStage.frame();
    }

    @Inject(method = {"bobHurt", "bobView"}, at = @At("HEAD"))
    private void vexmineplus$keepPauseBob(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack) {
        vexmineplus$bobPose.set(poseStack.last().pose());
        vexmineplus$bobNormal.set(poseStack.last().normal());
    }

    @Inject(method = {"bobHurt", "bobView"}, at = @At("RETURN"))
    private void vexmineplus$fadePauseBob(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack) {
        float keep = PauseStage.bobKeep();
        if (keep >= 1.0F) return;
        PoseStack.Pose last = poseStack.last();
        vexmineplus$bobPose.lerp(last.pose(), keep, last.pose());
        vexmineplus$bobNormal.lerp(last.normal(), keep, last.normal());
    }
    //?} else {
    /*@Unique
    private static final FloatBuffer vexmineplus$bobBefore = BufferUtils.createFloatBuffer(16);

    @Unique
    private static final FloatBuffer vexmineplus$bobAfter = BufferUtils.createFloatBuffer(16);

    @Inject(method = "render(FJ)V", at = @At("HEAD"))
    private void vexmineplus$stepPauseStage(float tickDelta, long startTime, CallbackInfo ci) {
        PauseStage.frame();
    }

    @Inject(method = {"applyHurtCam", "applyViewBobbing"}, at = @At("HEAD"))
    private void vexmineplus$keepPauseBob(float tickDelta, CallbackInfo ci) {
        if (PauseStage.bobKeep() >= 1.0F) return;
        vexmineplus$bobBefore.clear();
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, vexmineplus$bobBefore);
    }

    @Inject(method = {"applyHurtCam", "applyViewBobbing"}, at = @At("RETURN"))
    private void vexmineplus$fadePauseBob(float tickDelta, CallbackInfo ci) {
        float keep = PauseStage.bobKeep();
        if (keep >= 1.0F) return;
        vexmineplus$bobAfter.clear();
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, vexmineplus$bobAfter);
        for (int i = 0; i < 16; i++) {
            float before = vexmineplus$bobBefore.get(i);
            vexmineplus$bobAfter.put(i, before + (vexmineplus$bobAfter.get(i) - before) * keep);
        }
        vexmineplus$bobAfter.rewind();
        GL11.glLoadMatrix(vexmineplus$bobAfter);
    }

    @Inject(method = "getFov", at = @At("HEAD"))
    private void vexmineplus$pauseFovPass(float tickDelta, boolean fovChanged, CallbackInfoReturnable<Float> cir) {
        PauseStage.fovPass(fovChanged);
    }

    @Inject(method = "transformCamera", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$pauseCamera(float tickDelta, CallbackInfo ci) {
        if (PauseStage.applyLegacyCamera(tickDelta)) ci.cancel();
    }
    *///?}

    //? if > 1.8.9 && < 26.1 {
    /*@Inject(method = "getFov", at = @At("HEAD"))
    private void vexmineplus$pauseFovPass(Camera camera, float partialTick, boolean useFovSetting, CallbackInfoReturnable<?> cir) {
        PauseStage.fovPass(useFovSetting);
    }
    *///?}
}
