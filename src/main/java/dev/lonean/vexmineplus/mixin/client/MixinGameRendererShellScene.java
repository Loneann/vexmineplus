package dev.lonean.vexmineplus.mixin.client;

//? if >= 26.1 {
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import dev.lonean.vexmineplus.client.gui.screens.ScreenShell;
import dev.lonean.vexmineplus.client.gui.screens.ShellScreen;
import dev.lonean.vexmineplus.client.gui.screens.connection.TerrainCard;
import dev.lonean.vexmineplus.client.lobby.LobbyScene;
import dev.lonean.vexmineplus.client.utils.ClientPlatform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class MixinGameRendererShellScene {
    @Inject(method = "extract", at = @At("RETURN"))
    private void vexmineplus$extractLobbyBehindShell(DeltaTracker deltaTracker, boolean advanceGameTime, CallbackInfo ci) {
        Screen screen = ClientPlatform.INSTANCE.currentScreen();
        TerrainCard.sweep(screen);
        if (advanceGameTime) return;
        if (screen instanceof ShellScreen shellScreen && shellScreen.getShell() == ScreenShell.Lobby) {
            LobbyScene.onExtractEnd((GameRenderer) (Object) this, deltaTracker);
        }
    }
}
//?} elif = 1.8.9 {
/*import net.minecraft.client.renderer.GameRenderer;
import dev.lonean.vexmineplus.client.gui.screens.connection.TerrainCard;
import dev.lonean.vexmineplus.client.utils.ClientPlatform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class MixinGameRendererShellScene {
    @Inject(method = "render(FJ)V", at = @At("HEAD"))
    private void vexmineplus$sweepTerrainCard(float tickDelta, long startTime, CallbackInfo ci) {
        TerrainCard.sweep(ClientPlatform.INSTANCE.currentScreen());
    }
}
*///?} else {
/*import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import dev.lonean.vexmineplus.client.gui.screens.connection.TerrainCard;
import dev.lonean.vexmineplus.client.utils.ClientPlatform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class MixinGameRendererShellScene {
    @Inject(method = "render", at = @At("HEAD"))
    private void vexmineplus$sweepTerrainCard(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo ci) {
        TerrainCard.sweep(ClientPlatform.INSTANCE.currentScreen());
    }
}
*///?}
