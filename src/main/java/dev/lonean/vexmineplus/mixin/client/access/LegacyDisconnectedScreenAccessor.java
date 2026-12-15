package dev.lonean.vexmineplus.mixin.client.access;

//? if = 1.8.9 {
/*import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.menu.multiplayer.DisconnectedScreen;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(DisconnectedScreen.class)
public interface LegacyDisconnectedScreenAccessor {
    @Accessor("parent")
    Screen vexmineplusParent();

    @Accessor("title")
    String vexmineplusTitle();

    @Accessor("reason")
    Text vexmineplusReason();
}
*///?}
