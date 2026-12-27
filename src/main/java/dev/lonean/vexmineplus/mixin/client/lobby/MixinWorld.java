package dev.lonean.vexmineplus.mixin.client.lobby;

//? if = 1.8.9 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.Level;
import dev.lonean.vexmineplus.client.lobby.LobbyLights;
import dev.lonean.vexmineplus.client.lobby.LobbyScene;
import dev.lonean.vexmineplus.client.lobby.LobbySky;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Level.class)
public class MixinWorld {
    @ModifyReturnValue(method = "getSkyColor", at = @At("RETURN"))
    private Vec3 vexmineplus$lobbySkyColor(Vec3 color) {
        return LobbyScene.terrainActive() ? LobbySky.skyColor(color) : color;
    }

    @ModifyExpressionValue(method = "findLight", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getLight()I"))
    private int vexmineplus$switchedOffLobbyLight(int original, BlockPos pos, LightLayer type) {
        return LobbyLights.emission(this, pos.toLong(), original);
    }
}
*///?}
