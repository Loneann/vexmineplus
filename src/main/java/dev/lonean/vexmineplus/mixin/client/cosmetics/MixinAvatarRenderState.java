package dev.lonean.vexmineplus.mixin.client.cosmetics;

//? if >= 1.21.10 {
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import dev.lonean.vexmineplus.client.cosmetics.access.AvatarEmoteRenderAccess;
import dev.lonean.vexmineplus.client.cosmetics.signals.PlayerSignalRecord;
import dev.lonean.vexmineplus.client.cosmetics.signals.PlayerSignalsRenderAccess;
import dev.lonean.vexmineplus.client.emotes.playback.EmoteController;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
public class MixinAvatarRenderState implements AvatarEmoteRenderAccess, PlayerSignalsRenderAccess {
    @Unique
    private @Nullable EmoteController vexmineplus$boundEmoteController;

    @Override
    public EmoteController vexmineplus$boundEmoteController() {
        EmoteController controller = vexmineplus$boundEmoteController;
        if (controller == null) {
            controller = new EmoteController();
            vexmineplus$boundEmoteController = controller;
        }
        return controller;
    }

    @Override
    public void vexmineplus$bindEmoteController(EmoteController controller) {
        vexmineplus$boundEmoteController = controller;
    }

    @Unique
    private @Nullable PlayerSignalRecord vexmineplus$signals;

    @Override
    public @Nullable PlayerSignalRecord vexmineplus$signals() {
        return vexmineplus$signals;
    }

    @Override
    public void vexmineplus$setSignals(@Nullable PlayerSignalRecord record) {
        vexmineplus$signals = record;
    }
}
//?}
