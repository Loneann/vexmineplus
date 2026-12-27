package dev.lonean.vexmineplus.mixin.compat.fullbright;

//? if = 1.8.9 {
/*import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.Minecraft;
import dev.lonean.vexmineplus.api.lobby.LobbyApi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "org.polyfrost.fullbright.legacy.LegacyLight", remap = false)
public class MixinLegacyLight {
    @ModifyReturnValue(method = "isEnabled", at = @At("RETURN"), remap = false, require = 0, expect = 0)
    private static boolean vexmineplus$keepLobbyLighting(boolean original) {
        return original && !vexmineplus$outsideWorld();
    }

    @Unique
    private static boolean vexmineplus$outsideWorld() {
        return LobbyApi.isRendering() || LobbyApi.isBuilding() || Minecraft.getInstance().level == null;
    }
}
*///?}
