package dev.lonean.vexmineplus.client.cosmetics.access;

//? if > 1.8.9 {
import net.minecraft.client.model.geom.ModelPart;

public interface PlayerModelRootAccess {
    ModelPart vexmineplus$root();
}
//?} else {
/*import net.minecraft.client.render.model.ModelPart;

public interface PlayerModelRootAccess {
    ModelPart vexmineplus$root();

    void vexmineplus$resetPart(ModelPart part);

    void vexmineplus$copyRest(ModelPart part, float[] out);

    void vexmineplus$markPosed();

    void vexmineplus$resetPose();
}
*///?}
