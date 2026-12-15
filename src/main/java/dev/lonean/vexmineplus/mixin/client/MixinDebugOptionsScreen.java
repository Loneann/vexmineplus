package dev.lonean.vexmineplus.mixin.client;

//? if >= 1.21.10 {
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.debug.DebugOptionsScreen;
import net.minecraft.network.chat.Component;
import dev.lonean.vexmineplus.client.gui.VexminePlusLobbyScreen;
import dev.lonean.vexmineplus.client.utils.ClientPlatform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// F3+F6 opens this over the lobby; vanilla closes it to no screen, which would rebuild the lobby from scratch.
@Mixin(DebugOptionsScreen.class)
public abstract class MixinDebugOptionsScreen extends Screen {
    @Unique
    private Screen vexmineplus$lobby;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void vexmineplus$rememberLobby(CallbackInfo ci) {
        if (ClientPlatform.INSTANCE.currentScreen() instanceof VexminePlusLobbyScreen lobby) vexmineplus$lobby = lobby;
    }

    protected MixinDebugOptionsScreen(Component title) {
        super(title);
    }

    // DebugOptionsScreen inherits onClose, so it is declared here rather than injected.
    @Override
    public void onClose() {
        if (vexmineplus$lobby != null) ClientPlatform.INSTANCE.setScreen(vexmineplus$lobby);
        else super.onClose();
    }
}
//?}
