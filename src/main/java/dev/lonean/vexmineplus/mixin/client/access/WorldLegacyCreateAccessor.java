package dev.lonean.vexmineplus.mixin.client.access;

//? if = 1.8.9 {
/*import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.menu.world.CreateWorldScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(CreateWorldScreen.class)
public interface WorldLegacyCreateAccessor {
    @Accessor("parent")
    Screen vexmineplusParent();

    @Accessor("worldName")
    String vexmineplusWorldName();

    @Accessor("seed")
    String vexmineplusSeed();

    @Accessor("gameModeName")
    String vexmineplusGameModeName();

    @Accessor("structures")
    boolean vexmineplusStructures();

    @Accessor("allowCommands")
    boolean vexmineplusAllowCommands();

    @Accessor("generatorType")
    int vexmineplusGeneratorType();

    @Accessor("worldName")
    void vexmineplusSetWorldName(String value);

    @Accessor("seed")
    void vexmineplusSetSeed(String value);

    @Accessor("gameModeName")
    void vexmineplusSetGameModeName(String value);

    @Accessor("structures")
    void vexmineplusSetStructures(boolean value);

    @Accessor("allowCommands")
    void vexmineplusSetAllowCommands(boolean value);

    @Accessor("cheatsEnabled")
    void vexmineplusSetCheatsEnabled(boolean value);

    @Accessor("bonusChest")
    void vexmineplusSetBonusChest(boolean value);

    @Accessor("hardcore")
    void vexmineplusSetHardcore(boolean value);

    @Accessor("generatorType")
    void vexmineplusSetGeneratorType(int value);
}
*///?}
