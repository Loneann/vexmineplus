package dev.lonean.vexmineplus.mixin.compat.polytime;

//? if = 1.8.9 {
/*import net.minecraft.world.level.storage.LevelData;
import dev.lonean.vexmineplus.client.lobby.LobbyScene;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelData.class)
public class MixinPolyTimeWorldData {
    @Shadow private long timeOfDay;

    @Inject(method = "getDayTime", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$lobbyClock(CallbackInfoReturnable<Long> cir) {
        if (LobbyScene.terrainActive()) cir.setReturnValue(this.timeOfDay);
    }
}
*///?}
