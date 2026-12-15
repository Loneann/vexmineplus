package dev.lonean.vexmineplus.mixin.client.nameplate.render;

//? if >= 1.21.4 {
import net.minecraft.client.renderer.entity.state.TextDisplayEntityRenderState;
import dev.lonean.vexmineplus.client.nameplate.render.DisplayTagBinding;
import dev.lonean.vexmineplus.client.nameplate.render.DisplayTagState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(TextDisplayEntityRenderState.class)
public class MixinDisplayTagState implements DisplayTagState {
    @Unique
    private DisplayTagBinding vexmineplus$displayTagBinding;

    @Override
    public DisplayTagBinding vexmineplus$displayTag() {
        return vexmineplus$displayTagBinding;
    }

    @Override
    public void vexmineplus$setDisplayTag(DisplayTagBinding binding) {
        vexmineplus$displayTagBinding = binding;
    }
}
//?}
