package dev.lonean.vexmineplus.mixin.client.access;

//? if > 1.8.9 {
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(VideoSettingsScreen.class)
public interface SettingsVideoAccessor {
    //? if >= 1.21.11 {
    @Invoker("displayOptions")
    static OptionInstance<?>[] vexmineplus$displayOptions(Options options) {
        throw new AssertionError();
    }

    @Invoker("qualityOptions")
    static OptionInstance<?>[] vexmineplus$qualityOptions(Options options) {
        throw new AssertionError();
    }

    @Invoker("preferenceOptions")
    static OptionInstance<?>[] vexmineplus$preferenceOptions(Options options) {
        throw new AssertionError();
    }
    //?} else {
    /*@Invoker("options")
    static OptionInstance<?>[] vexmineplus$options(Options options) {
        throw new AssertionError();
    }
    *///?}
}
//?}
