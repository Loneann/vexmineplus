package dev.lonean.vexmineplus.mixin.client.lobby;

//? if > 1.8.9 {
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.packs.resources.ReloadInstance;
import dev.lonean.vexmineplus.client.lobby.LobbyScene;
import dev.lonean.vexmineplus.client.lobby.StartupOverlay;
import dev.lonean.vexmineplus.client.utils.ClientPlatform;
import org.spongepowered.asm.mixin.Final;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >= 26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}

import java.util.Optional;
import java.util.function.Consumer;

@Mixin(value = LoadingOverlay.class, priority = 1500)
public class MixinLoadingOverlay {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    @Final
    private ReloadInstance reload;

    @Shadow
    @Final
    private boolean fadeIn;

    @Shadow
    private long fadeOutStart;

    @Shadow
    @Final
    private Consumer<Optional<Throwable>> onFinish;

    @Unique
    private boolean vexmineplus$branded;

    @Unique
    private StartupOverlay.@Nullable ReloadState vexmineplus$reloadState;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void vexmineplus$claimInitialLoad(CallbackInfo ci) {
        boolean loaded = minecraft.isGameLoadFinished();
        vexmineplus$branded = StartupOverlay.begin(fadeIn, loaded);
        if (!vexmineplus$branded && StartupOverlay.ownsReload(fadeIn)) vexmineplus$reloadState = new StartupOverlay.ReloadState();
        if (!loaded || vexmineplus$reloadState != null) LobbyScene.noteReload(reload::isDone);
    }

    //? if >= 26.4 {
    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$drawReload(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        float partial = graphics.partialTicks();
    //?} elif >= 26.1 {
    /*@Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$drawReload(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partial, CallbackInfo ci) {
    *///?} else {
    /*@Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$drawReload(GuiGraphics graphics, int mouseX, int mouseY, float partial, CallbackInfo ci) {
    *///?}
        if (vexmineplus$reloadState == null) return;
        ci.cancel();
        vexmineplus$finishReload(graphics.guiWidth(), graphics.guiHeight());
        if (StartupOverlay.reloadFrame(minecraft, graphics, partial, vexmineplus$reloadState, reload.getActualProgress(), fadeOutStart > -1L)) {
            vexmineplus$close();
        }
    }

    //? if >= 26.4 {
    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$drawStartup(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        float partial = graphics.partialTicks();
    //?} elif >= 26.1 {
    /*@Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$drawStartup(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partial, CallbackInfo ci) {
    *///?} else {
    /*@Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$drawStartup(GuiGraphics graphics, int mouseX, int mouseY, float partial, CallbackInfo ci) {
    *///?}
        if (!vexmineplus$takesFrame(graphics)) return;
        ci.cancel();
        //? if < 1.21.10
        /*vexmineplus$finishReload(graphics.guiWidth(), graphics.guiHeight());*/
        StartupOverlay.frame(minecraft, graphics, partial, reload.getActualProgress(), fadeOutStart > -1L);
    }

    @Unique
    private boolean vexmineplus$takesFrame(Object graphics) {
        if (!vexmineplus$branded) return false;
        //? if >= 26.1 {
        boolean visible = graphics.getClass() == GuiGraphicsExtractor.class;
        //?} else {
        /*boolean visible = graphics.getClass() == GuiGraphics.class;
        *///?}
        if (!visible) {
            vexmineplus$branded = false;
            StartupOverlay.abandon(reload.done());
            return false;
        }
        return true;
    }

    @Unique
    private void vexmineplus$finishReload(int width, int height) {
        if (fadeOutStart != -1L || !reload.isDone()) return;
        try {
            reload.checkExceptions();
            onFinish.accept(Optional.empty());
        } catch (Throwable error) {
            onFinish.accept(Optional.of(error));
        }
        fadeOutStart = System.currentTimeMillis();
        Screen screen = ClientPlatform.INSTANCE.currentScreen();
        if (screen == null) return;
        //? if >= 1.21.11 {
        screen.init(width, height);
        //?} else {
        /*screen.init(minecraft, width, height);
        *///?}
    }

    // the overlay is matched by identity
    @SuppressWarnings("ReferenceEquality")
    @Unique
    private void vexmineplus$close() {
        //? if >= 26.2 {
        if (minecraft.gui.overlay() == (Object) this) minecraft.gui.setOverlay(null);
        //?} else {
        /*if (minecraft.getOverlay() == (Object) this) minecraft.setOverlay(null);
        *///?}
    }
}
//?}
