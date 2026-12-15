package dev.lonean.vexmineplus.mixin.client.access;

//? if > 1.8.9 {
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MouseHandler.class)
public interface MouseHandlerAccessor {
    @Accessor("xpos")
    double vexmineplus$xpos();

    @Accessor("ypos")
    double vexmineplus$ypos();

    @Accessor("xpos")
    void vexmineplus$setXpos(double xpos);

    @Accessor("ypos")
    void vexmineplus$setYpos(double ypos);
}
//?}
