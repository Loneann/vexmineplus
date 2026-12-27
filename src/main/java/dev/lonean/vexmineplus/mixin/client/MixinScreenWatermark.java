package dev.lonean.vexmineplus.mixin.client;

//? if > 1.8.9 {
import net.minecraft.client.gui.screens.Screen;
import dev.lonean.vexmineplus.client.gui.ClientWatermark;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >= 26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}

@Mixin(Screen.class)
public class MixinScreenWatermark {
    @Inject(
            //? if >= 26.1 {
            method = "extractRenderStateWithTooltipAndSubtitles",
            //?} else if >= 1.21.10 {
            /*method = "renderWithTooltipAndSubtitles",
            *///?} else {
            /*method = "renderWithTooltip",
            *///?}
            at = @At("TAIL")
    )
    private void vexmineplus$drawWatermark(
            //? if >= 26.1 {
            GuiGraphicsExtractor graphics,
            //?} else {
            /*GuiGraphics graphics,
            *///?}
        //? if < 26.4
        //int mouseX, int mouseY, float tickDelta,
            CallbackInfo ci
    ) {
        ClientWatermark.render(graphics, (Screen) (Object) this);
    }
}
//?} else {
/*import net.minecraft.client.renderer.GameRenderer;
import dev.lonean.vexmineplus.client.gui.ClientWatermark;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class MixinScreenWatermark {
    @Inject(method = "render(FJ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;render(IIF)V", shift = At.Shift.AFTER))
    private void vexmineplus$drawWatermark(float tickDelta, long startTime, CallbackInfo ci) {
        ClientWatermark.render();
    }
}
*///?}
