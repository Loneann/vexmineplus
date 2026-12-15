package dev.lonean.vexmineplus.mixin.client.cosmetics;

//? if >= 1.21.10 {
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
//?}

//? if >= 1.21.4 {
import dev.lonean.vexmineplus.client.cosmetics.access.AvatarEmoteRenderAccess;
import dev.lonean.vexmineplus.client.cosmetics.signals.PlayerSignalRecord;
import dev.lonean.vexmineplus.client.cosmetics.signals.PlayerSignalsRenderAccess;
import dev.lonean.vexmineplus.client.emotes.playback.EmoteController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
//?}

//? if >= 1.21.10 {
@Mixin(AvatarRenderState.class)
//?}
public class MixinAvatarRenderState
    //? if >= 1.21.4
    implements AvatarEmoteRenderAccess, PlayerSignalsRenderAccess
{
    //? if >= 1.21.4 {
    @Unique
    private EmoteController vexmineplus$boundEmoteController;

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
    private PlayerSignalRecord vexmineplus$signals;

    @Override
    public PlayerSignalRecord vexmineplus$signals() {
        return vexmineplus$signals;
    }

    @Override
    public void vexmineplus$setSignals(PlayerSignalRecord record) {
        vexmineplus$signals = record;
    }
    //?}
}
