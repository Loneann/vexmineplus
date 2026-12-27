package dev.lonean.vexmineplus.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import dev.lonean.vexmineplus.client.gui.MainMenuReplacement;
import dev.lonean.vexmineplus.client.gui.pausescreen.PauseRouter;
import dev.lonean.vexmineplus.client.gui.pausescreen.PauseStage;
import dev.lonean.vexmineplus.client.gui.screens.Routed;
import dev.lonean.vexmineplus.client.gui.screens.ScreenRouter;
import dev.lonean.vexmineplus.client.gui.screens.settings.SettingsMemory;
import dev.lonean.vexmineplus.client.lobby.LobbyScene;
import org.polyfrost.lint.annotations.AllowInjector;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

//? if >= 26.2 {
import net.minecraft.client.gui.Gui;
//?}

//? if = 26.2 {
/*import net.minecraft.client.gui.screens.MultiplayerOptionsScreen;
*///?}

//? if < 26.3 {
/*import dev.lonean.vexmineplus.client.VexminePlusPauseConfig;
import dev.lonean.vexmineplus.client.social.SocialOverlay;
import dev.lonean.vexmineplus.client.utils.ClientPlatform;
import dev.lonean.vexmineplus.privacy.PrivacyConsent;
*///?}

//? if < 26.2 && > 1.8.9 {
/*import net.minecraft.client.gui.screens.ShareToLanScreen;
*///?} elif = 1.8.9 {
/*import net.minecraft.client.gui.screen.menu.world.OpenToLanScreen;
*///?}

//? if >= 26.2 {
@Mixin(Gui.class)
//?} else {
/*@Mixin(Minecraft.class)
*///?}
public class MixinGui {
    @AllowInjector.OriginalCall(reason = "Swaps the screen argument, runs code after the call, and hides skipped screens from mods")
    @WrapMethod(method = "setScreen")
    private void vexmineplus$replaceScreen(@Nullable Screen screen, Operation<Void> original) {
        // on 26.3+ the LAN controls live inside World Options, so MixinWorldOptionsScreen handles them instead
        //? if = 26.2 {
        /*if (VexminePlusPauseConfig.getReplacePauseLanButton() && PrivacyConsent.allowsOnlineServices() && screen instanceof MultiplayerOptionsScreen) {
            SocialOverlay.INSTANCE.openHostCurrentWorld(ClientPlatform.INSTANCE.currentScreen());
            return;
        }
        *///?} elif < 26.2 && > 1.8.9 {
        /*if (VexminePlusPauseConfig.getReplacePauseLanButton() && PrivacyConsent.allowsOnlineServices() && screen instanceof ShareToLanScreen) {
            SocialOverlay.INSTANCE.openHostCurrentWorld(ClientPlatform.INSTANCE.currentScreen());
            return;
        }
        *///?} elif = 1.8.9 {
        /*if (VexminePlusPauseConfig.getReplacePauseLanButton() && PrivacyConsent.allowsOnlineServices() && screen instanceof OpenToLanScreen) {
            SocialOverlay.INSTANCE.openHostCurrentWorld(ClientPlatform.INSTANCE.currentScreen());
            return;
        }
        *///?}
        if (screen == null) screen = SettingsMemory.returning();
        screen = PauseRouter.replace(screen);
        PauseStage.onScreen(screen);
        screen = MainMenuReplacement.replaceLists(screen);
        Routed routed = ScreenRouter.route(screen);
        if (routed.getConsumed()) return;
        screen = routed.getScreen();
        if (MainMenuReplacement.enabled() && vexmineplus$opensTitleScreen(screen)) {
            if (!MainMenuReplacement.alreadyOpen()) {
                original.call(MainMenuReplacement.create());
            }
            return;
        }
        boolean leavingPause = PauseRouter.leaving(screen);
        original.call(screen);
        if (leavingPause) Minecraft.getInstance().missTime = 0;
    }

    @Unique
    private static boolean vexmineplus$opensTitleScreen(@Nullable Screen screen) {
        return screen instanceof TitleScreen || (screen == null && !LobbyScene.hasRealPlayer());
    }
}
