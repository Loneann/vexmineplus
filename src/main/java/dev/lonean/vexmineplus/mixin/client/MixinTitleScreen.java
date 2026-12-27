package dev.lonean.vexmineplus.mixin.client;

//? if > 1.8.9 {
import net.minecraft.client.gui.screens.TitleScreen;
import dev.lonean.vexmineplus.client.gui.MainMenuReplacement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public class MixinTitleScreen {
    @Inject(method = "init", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$replaceMainMenu(CallbackInfo ci) {
        if (MainMenuReplacement.replacesTitleScreen() && !MainMenuReplacement.alreadyOpen()) {
            MainMenuReplacement.open();
            ci.cancel();
        }
    }
}
//?} else {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.components.Button;
import com.mojang.blaze3d.platform.GlStateManager;
import dev.lonean.vexmineplus.client.gui.MainMenuReplacement;
import dev.lonean.vexmineplus.client.gui.VanillaMenuButton;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public class MixinTitleScreen {
    @WrapMethod(method = "init")
    // the current screen is matched by identity
    @SuppressWarnings("ReferenceEquality")
    private void vexmineplus$replaceMainMenu(Operation<Void> original) {
        original.call();
        if (Minecraft.getInstance().screen != (Object) this) return;
        if (MainMenuReplacement.replacesTitleScreen() && !MainMenuReplacement.alreadyOpen()) {
            MainMenuReplacement.open();
            return;
        }
        ((Screen) (Object) this).buttons.addAll(VanillaMenuButton.legacyButtons(((Screen) (Object) this).width));
    }

    // argentum skips clearing the default framebuffer, which the panorama blur draws into, clear it manually
    @Inject(method = "drawBackground", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/pipeline/RenderTarget;unbindWrite()V", shift = At.Shift.AFTER))
    private void vexmineplus$clearDefaultFramebuffer(int mouseX, int mouseY, float tickDelta, CallbackInfo ci) {
        GlStateManager.clear(GL11.GL_DEPTH_BUFFER_BIT);
    }

    @Inject(method = "buttonClicked", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$openVexminePlusMenu(Button button, CallbackInfo ci) {
        if (VanillaMenuButton.onLegacyButton(button.id)) ci.cancel();
    }
}
*///?}
