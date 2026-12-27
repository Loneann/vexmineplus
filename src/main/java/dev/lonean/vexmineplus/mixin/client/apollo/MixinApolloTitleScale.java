package dev.lonean.vexmineplus.mixin.client.apollo;

import dev.lonean.vexmineplus.client.apollo.ApolloTitles;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.injection.Slice;

//? if >= 26.2 {
import net.minecraft.client.gui.Hud;
//?} elif > 1.8.9 {
/*import net.minecraft.client.gui.Gui;
*///?} else {
/*import net.minecraft.client.gui.Gui;
*///?}

/**
 * Applies Apollo's title scale to vanilla's title (4x) and subtitle (2x) scale, one factor for both as on Lunar Client. The slice starts at the title's
 * profiler section, so on 1.8.9, where titles are drawn inside the whole HUD render, only those scale calls match.
 */
//? if >= 26.2 {
@Mixin(Hud.class)
//?} elif > 1.8.9 {
/*@Mixin(Gui.class)
*///?} else {
/*@Mixin(Gui.class)
*///?}
public class MixinApolloTitleScale {
    //? if >= 26.1 {
    @Unique
    private static final String VEXMINEPLUS$METHOD = "extractTitle";
    //?} elif > 1.8.9 {
    /*@Unique
    private static final String VEXMINEPLUS$METHOD = "renderTitle";
    *///?} else {
    /*@Unique
    private static final String VEXMINEPLUS$METHOD = "render(F)V";
    *///?}
    // vanilla scales x, y and z before 1.21.6 and only x and y after; a miss fails the load instead of silently not scaling
    //? if <= 1.21.1 {
    /*@Unique
    private static final int VEXMINEPLUS$SCALE_ARGS = 3;
    *///?} else {
    @Unique
    private static final int VEXMINEPLUS$SCALE_ARGS = 2;
    //?}

    @ModifyExpressionValue(
            method = VEXMINEPLUS$METHOD,
            require = VEXMINEPLUS$SCALE_ARGS,
            allow = VEXMINEPLUS$SCALE_ARGS,
            slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=titleAndSubtitle")),
            at = {
                    @At(value = "CONSTANT", args = "floatValue=4.0", ordinal = 0),
                    @At(value = "CONSTANT", args = "floatValue=4.0", ordinal = 1),
                    @At(value = "CONSTANT", args = "floatValue=4.0", ordinal = 2)
            }
    )
    private float vexmineplus$apolloTitleScale(float scale) {
        return scale * ApolloTitles.scale();
    }

    @ModifyExpressionValue(
            method = VEXMINEPLUS$METHOD,
            require = VEXMINEPLUS$SCALE_ARGS,
            allow = VEXMINEPLUS$SCALE_ARGS,
            slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=titleAndSubtitle")),
            at = {
                    @At(value = "CONSTANT", args = "floatValue=2.0", ordinal = 0),
                    @At(value = "CONSTANT", args = "floatValue=2.0", ordinal = 1),
                    @At(value = "CONSTANT", args = "floatValue=2.0", ordinal = 2)
            }
    )
    private float vexmineplus$apolloSubtitleScale(float scale) {
        return scale * ApolloTitles.scale();
    }
}
