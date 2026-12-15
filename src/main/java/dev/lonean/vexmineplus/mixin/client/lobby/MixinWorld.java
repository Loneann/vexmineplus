package dev.lonean.vexmineplus.mixin.client.lobby;

//? if = 1.8.9 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import dev.lonean.vexmineplus.client.lobby.LobbyLights;
import dev.lonean.vexmineplus.client.lobby.LobbyScene;
import dev.lonean.vexmineplus.client.lobby.LobbySky;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(World.class)
public class MixinWorld {
    @ModifyReturnValue(method = "getSkyColor", at = @At("RETURN"))
    private Vec3d vexmineplus$lobbySkyColor(Vec3d color) {
        return LobbyScene.terrainActive() ? LobbySky.skyColor(color) : color;
    }

    @ModifyExpressionValue(method = "findLight", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;getLight()I"))
    private int vexmineplus$switchedOffLobbyLight(int original, BlockPos pos, LightType type) {
        return LobbyLights.emission(this, pos.toLong(), original);
    }
}
*///?}
