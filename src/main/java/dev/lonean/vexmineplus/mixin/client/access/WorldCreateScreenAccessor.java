package dev.lonean.vexmineplus.mixin.client.access;

//? if > 1.8.9 {
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.world.level.WorldDataConfiguration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(CreateWorldScreen.class)
public interface WorldCreateScreenAccessor {
    @Accessor("recreated")
    boolean vexmineplusRecreated();

    @Invoker("onCreate")
    void vexmineplusOnCreate();

    @Invoker("openDataPackSelectionScreen")
    void vexmineplusOpenDataPacks(WorldDataConfiguration configuration);

    @Invoker("openExperimentsScreen")
    void vexmineplusOpenExperiments(WorldDataConfiguration configuration);
}
//?}
