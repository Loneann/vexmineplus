package dev.lonean.vexmineplus.client.cosmetics.access;

//? if > 1.8.9 {
import dev.lonean.vexmineplus.client.emotes.playback.EmoteController;

public interface AvatarEmoteRenderAccess {

    EmoteController vexmineplus$boundEmoteController();

    void vexmineplus$bindEmoteController(EmoteController controller);
}
//?}
