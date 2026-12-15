package dev.lonean.vexmineplus.mixin.client.cosmetics;

//? if = 1.8.9 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.platform.GlStateManager;
import dev.lonean.vexmineplus.client.cosmetics.access.ModelPartScaleAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelPart.class)
public class MixinModelPartScale implements ModelPartScaleAccess {
    @Unique
    private float vexmineplus$scaleX = 1f;

    @Unique
    private float vexmineplus$scaleY = 1f;

    @Unique
    private float vexmineplus$scaleZ = 1f;

    @Override
    public float vexmineplus$scaleX() {
        return vexmineplus$scaleX;
    }

    @Override
    public float vexmineplus$scaleY() {
        return vexmineplus$scaleY;
    }

    @Override
    public float vexmineplus$scaleZ() {
        return vexmineplus$scaleZ;
    }

    @Override
    public void vexmineplus$setScale(float x, float y, float z) {
        vexmineplus$scaleX = x;
        vexmineplus$scaleY = y;
        vexmineplus$scaleZ = z;
    }

    @Unique
    private boolean vexmineplus$scaled() {
        return vexmineplus$scaleX != 1f || vexmineplus$scaleY != 1f || vexmineplus$scaleZ != 1f;
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/GlStateManager;callList(I)V"))
    private void vexmineplus$scaleBoxes(int list, Operation<Void> original) {
        if (!vexmineplus$scaled()) {
            original.call(list);
            return;
        }
        GlStateManager.pushMatrix();
        GlStateManager.scalef(vexmineplus$scaleX, vexmineplus$scaleY, vexmineplus$scaleZ);
        original.call(list);
        GlStateManager.popMatrix();
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/model/ModelPart;render(F)V"))
    private void vexmineplus$scaleChildren(ModelPart child, float scale, Operation<Void> original) {
        if (!vexmineplus$scaled()) {
            original.call(child, scale);
            return;
        }
        GlStateManager.pushMatrix();
        GlStateManager.scalef(vexmineplus$scaleX, vexmineplus$scaleY, vexmineplus$scaleZ);
        original.call(child, scale);
        GlStateManager.popMatrix();
    }

    @Inject(method = "transform", at = @At("TAIL"))
    private void vexmineplus$scaleTransform(float scale, CallbackInfo ci) {
        if (vexmineplus$scaled()) GlStateManager.scalef(vexmineplus$scaleX, vexmineplus$scaleY, vexmineplus$scaleZ);
    }
}
*///?}
