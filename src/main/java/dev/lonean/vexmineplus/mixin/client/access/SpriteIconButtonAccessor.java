package dev.lonean.vexmineplus.mixin.client.access;

//? if > 1.8.9 {
import net.minecraft.client.gui.components.SpriteIconButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

//? if >= 26.4 {
/*import net.minecraft.client.gui.components.ScaledWidgetSprites;
*///?} elif >= 1.21.9 {
import net.minecraft.client.gui.components.WidgetSprites;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}

@Mixin(SpriteIconButton.class)
public interface SpriteIconButtonAccessor {
    //? if >= 26.4 {
    /*@Accessor("sprite")
    ScaledWidgetSprites vexmineplus$sprite();
    *///?} elif >= 1.21.9 {
    @Accessor("sprite")
    WidgetSprites vexmineplus$sprite();
    //?} else {
    /*@Accessor("sprite")
    ResourceLocation vexmineplus$sprite();
    *///?}

    // 26.4 keeps the sprite size in ScaledWidgetSprites
    //? if < 26.4 {
    @Accessor("spriteWidth")
    int vexmineplus$spriteWidth();

    @Accessor("spriteHeight")
    int vexmineplus$spriteHeight();
    //?}
}
//?}
