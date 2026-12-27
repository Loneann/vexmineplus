package dev.lonean.vexmineplus.mixin.compat.renderscale;

//? if >= 1.21.4 {
import dev.lonean.vexmineplus.client.lobby.LobbyScene;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "dev.zelo.renderscale.RenderScale", remap = false)
public abstract class MixinRenderScaleLobby {
    @Unique
    private boolean vexmineplus$lobbyNative;
    @Unique
    private boolean vexmineplus$targetReady;
    @Unique
    private boolean vexmineplus$skippedScale;

    @Shadow
    public abstract void resizeRenderTarget();

    @Inject(method = "getRenderScaleFactor", at = @At("HEAD"), cancellable = true, require = 0)
    private void vexmineplus$nativeLobby(CallbackInfoReturnable<Double> cir) {
        if (LobbyScene.showing()) cir.setReturnValue(1.0);
    }

    @Inject(method = "setShouldScale", at = @At("HEAD"), cancellable = true, require = 0)
    private void vexmineplus$keepLobbyTarget(boolean shouldScale, CallbackInfo ci) {
        if (shouldScale) {
            vexmineplus$skippedScale = vexmineplus$targetReady && LobbyScene.showing();
            vexmineplus$targetReady = true;
            if (vexmineplus$skippedScale) ci.cancel();
        } else if (vexmineplus$skippedScale) {
            vexmineplus$skippedScale = false;
            ci.cancel();
        }
    }

    @Inject(method = "updateDynamicScale", at = @At("RETURN"), require = 0)
    private void vexmineplus$resizeForLobby(CallbackInfo ci) {
        boolean lobby = LobbyScene.showing();
        if (lobby == vexmineplus$lobbyNative) return;
        vexmineplus$lobbyNative = lobby;
        resizeRenderTarget();
    }
}
//?}
