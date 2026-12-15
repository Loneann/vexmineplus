package dev.lonean.vexmineplus.mixin.client.access;

//? if = 1.8.9 {
/*import net.minecraft.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.client.gui.screen.menu.world.FlatWorldPresetsScreen$FlatWorldPreset")
public interface WorldLegacyFlatPresetAccessor {
    @Accessor("presetItem")
    Item vexmineplusItem();

    @Accessor("presetName")
    String vexmineplusName();

    @Accessor("presetLayers")
    String vexmineplusLayers();
}
*///?}
