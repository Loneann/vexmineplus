package dev.lonean.vexmineplus.mixin.client.access;

//? if > 1.8.9 {
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.worldselection.EditWorldScreen;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(EditWorldScreen.class)
public interface WorldEditScreenAccessor {
    @Accessor("callback")
    BooleanConsumer vexmineplusCallback();

    @Accessor("levelAccess")
    LevelStorageSource.LevelStorageAccess vexmineplusLevelAccess();

    @Accessor("nameEdit")
    EditBox vexmineplusNameEdit();

    @Invoker("onRename")
    void vexmineplusOnRename(String name);
}
//?}
