package dev.lonean.vexmineplus.mixin.client.lobby;

//? if = 1.8.9 {
/*import net.minecraft.client.multiplayer.ClientLevel;
import dev.lonean.vexmineplus.client.lobby.LobbyCapture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public class MixinClientWorld {
    @Inject(method = "disconnect()V", at = @At("HEAD"))
    private void vexmineplus$captureBeforeDisconnect(CallbackInfo ci) {
        LobbyCapture.onLeave();
    }
}
*///?}
