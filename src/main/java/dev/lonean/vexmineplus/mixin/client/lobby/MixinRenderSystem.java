package dev.lonean.vexmineplus.mixin.client.lobby;

//? if < 1.21.4 && > 1.8.9 {
/*import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import dev.lonean.vexmineplus.client.lobby.LobbyPipelines;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GameRenderer.class)
public class MixinRenderSystem {
    @ModifyReturnValue(method = "getRendertypeSolidShader", at = @At("RETURN"))
    private static ShaderInstance vexmineplus$solid(ShaderInstance original) {
        return LobbyPipelines.solid(original);
    }

    @ModifyReturnValue(method = "getRendertypeCutoutMippedShader", at = @At("RETURN"))
    private static ShaderInstance vexmineplus$cutoutMipped(ShaderInstance original) {
        return LobbyPipelines.cutoutMipped(original);
    }

    @ModifyReturnValue(method = "getRendertypeCutoutShader", at = @At("RETURN"))
    private static ShaderInstance vexmineplus$cutout(ShaderInstance original) {
        return LobbyPipelines.cutout(original);
    }

    @ModifyReturnValue(method = "getRendertypeTranslucentShader", at = @At("RETURN"))
    private static ShaderInstance vexmineplus$translucent(ShaderInstance original) {
        return LobbyPipelines.translucent(original);
    }

    @ModifyReturnValue(method = "getRendertypeTripwireShader", at = @At("RETURN"))
    private static ShaderInstance vexmineplus$tripwire(ShaderInstance original) {
        return LobbyPipelines.tripwire(original);
    }

    @ModifyReturnValue(method = "getRendertypeEntityCutoutNoCullShader", at = @At("RETURN"))
    private static ShaderInstance vexmineplus$entity(ShaderInstance original) {
        return LobbyPipelines.entity(original);
    }

    @ModifyReturnValue(method = "getRendertypeEntitySolidShader", at = @At("RETURN"))
    private static ShaderInstance vexmineplus$hologramSolid(ShaderInstance original) {
        return LobbyPipelines.hologram(original);
    }

    @ModifyReturnValue(method = "getRendertypeEntityCutoutShader", at = @At("RETURN"))
    private static ShaderInstance vexmineplus$hologramCutout(ShaderInstance original) {
        return LobbyPipelines.hologram(original);
    }

    @ModifyReturnValue(method = "getRendertypeEntityTranslucentShader", at = @At("RETURN"))
    private static ShaderInstance vexmineplus$hologramTranslucent(ShaderInstance original) {
        return LobbyPipelines.hologram(original);
    }
}
*///?}
