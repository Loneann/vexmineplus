package dev.lonean.vexmineplus.mixin.client;

//? if = 1.8.9 {
/*import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.menu.options.ControlsOptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.options.GameOptions;
import dev.lonean.vexmineplus.client.features.PylonRawInput;
import dev.lonean.vexmineplus.client.features.SensitivityConverter;
import dev.lonean.vexmineplus.client.gui.SensitivityConverterScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ControlsOptionsScreen.class)
public abstract class MixinControlsOptionsScreen extends Screen {
    @Unique
    private static final int vexmineplus$CONVERT_BUTTON = 8675310;

    @Shadow
    private GameOptions options;

    @Inject(method = "init", at = @At("RETURN"))
    private void vexmineplus$addConvertButton(CallbackInfo ci) {
        if (PylonRawInput.isAvailable()) {
            this.buttons.add(new ButtonWidget(vexmineplus$CONVERT_BUTTON, this.width / 2 + 5, 18 + 24, 150, 20, vexmineplus$rawInputLabel()));
            return;
        }
        if (!SensitivityConverter.INSTANCE.isWindows()) return;
        this.buttons.add(new ButtonWidget(vexmineplus$CONVERT_BUTTON, this.width / 2 + 5, 18 + 24, 150, 20, "Convert Sensitivity..."));
    }

    @Inject(method = "buttonClicked", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$openConverter(ButtonWidget button, CallbackInfo ci) {
        if (button.id != vexmineplus$CONVERT_BUTTON) return;
        ci.cancel();

        if (PylonRawInput.isAvailable()) {
            PylonRawInput.setEnabled(!PylonRawInput.getEnabled());
            button.message = vexmineplus$rawInputLabel();
            return;
        }
        this.minecraft.openScreen(new SensitivityConverterScreen(this, this.options));
    }

    @Unique
    private static String vexmineplus$rawInputLabel() {
        return "Raw Input: " + (PylonRawInput.getEnabled() ? "ON" : "OFF");
    }
}
*///?}
