package dev.lonean.vexmineplus.mixin.client;

//? if > 1.8.9 {
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import dev.lonean.vexmineplus.client.launcher.SessionRefresh;
import dev.lonean.vexmineplus.client.launcher.SessionRefreshPrompt;
import dev.lonean.vexmineplus.client.network.p2p.P2PSessionManager;
import org.spongepowered.asm.mixin.Final;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DisconnectedScreen.class)
public abstract class MixinDisconnectedScreen extends Screen {
    protected MixinDisconnectedScreen(Component title) {
        super(title);
    }

    @Shadow
    @Final
    private LinearLayout layout;

    @Unique
    private boolean vexmineplus$promptResolved;

    @Unique
    private @Nullable SessionRefreshPrompt vexmineplus$prompt;

    @Inject(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;allowsMultiplayer()Z"))
    private void vexmineplus$addRefreshSessionButton(CallbackInfo ci) {
        if (!this.vexmineplus$promptResolved) {
            this.vexmineplus$promptResolved = true;
            this.vexmineplus$prompt = SessionRefresh.createPrompt();
        }
        SessionRefreshPrompt prompt = this.vexmineplus$prompt;
        if (prompt == null) {
            return;
        }
        Button button = Button.builder(prompt.label(), pressed -> prompt.onPress()).width(200).build();
        this.layout.addChild(button);
        prompt.attach(button, this);
    }

    @Inject(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;allowsMultiplayer()Z"))
    private void vexmineplus$addRejoinButton(CallbackInfo ci) {
        if (!P2PSessionManager.canRejoin()) {
            return;
        }
        this.layout.addChild(Button.builder(Component.literal("Rejoin world"), pressed -> {
            P2PSessionManager.rejoin();
        }).width(200).build());
    }
}
//?} else {
/*import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import dev.lonean.vexmineplus.client.launcher.SessionRefresh;
import dev.lonean.vexmineplus.client.launcher.SessionRefreshPrompt;
import dev.lonean.vexmineplus.client.network.p2p.P2PSessionManager;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DisconnectedScreen.class)
public abstract class MixinDisconnectedScreen extends Screen {
    @Unique
    private static final int VEXMINEPLUS_REFRESH_BUTTON_ID = 0x504C5553;

    @Unique
    private static final int VEXMINEPLUS_REJOIN_BUTTON_ID = 0x504C5554;

    @Shadow
    private int textHeight;

    @Unique
    private boolean vexmineplus$promptResolved;

    @Unique
    private @Nullable SessionRefreshPrompt vexmineplus$prompt;

    @Inject(method = "init", at = @At("TAIL"))
    private void vexmineplus$addRefreshSessionButton(CallbackInfo ci) {
        if (!this.vexmineplus$promptResolved) {
            this.vexmineplus$promptResolved = true;
            this.vexmineplus$prompt = SessionRefresh.createPrompt();
        }
        SessionRefreshPrompt prompt = this.vexmineplus$prompt;
        if (prompt == null) {
            return;
        }
        int y = this.height / 2 + this.textHeight / 2 + this.font.lineHeight + 24;
        Button button = new Button(VEXMINEPLUS_REFRESH_BUTTON_ID, this.width / 2 - 100, y, prompt.label().getString());
        this.buttons.add(button);
        prompt.attach(button, this);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void vexmineplus$addRejoinButton(CallbackInfo ci) {
        if (!P2PSessionManager.canRejoin()) {
            return;
        }
        int rows = this.vexmineplus$prompt == null ? 1 : 2;
        int y = this.height / 2 + this.textHeight / 2 + this.font.lineHeight + 24 * rows;
        this.buttons.add(new Button(VEXMINEPLUS_REJOIN_BUTTON_ID, this.width / 2 - 100, y, "Rejoin world"));
    }

    @Inject(method = "buttonClicked", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$pressRejoinButton(Button button, CallbackInfo ci) {
        if (button.id == VEXMINEPLUS_REJOIN_BUTTON_ID) {
            P2PSessionManager.rejoin();
            ci.cancel();
        }
    }

    @Inject(method = "buttonClicked", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$pressRefreshSessionButton(Button button, CallbackInfo ci) {
        if (button.id == VEXMINEPLUS_REFRESH_BUTTON_ID && this.vexmineplus$prompt != null) {
            this.vexmineplus$prompt.onPress();
            ci.cancel();
        }
    }
}
*///?}
