package dev.lonean.vexmineplus.mixin.client.nameplate.render;

//? if >= 1.21.4 {
import net.minecraft.client.renderer.entity.state.TextDisplayEntityRenderState;
import dev.lonean.vexmineplus.client.nameplate.render.DisplayTagBinding;
import dev.lonean.vexmineplus.client.nameplate.render.DisplayTagState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(TextDisplayEntityRenderState.class)
public class MixinDisplayTagState implements DisplayTagState {
    @Unique
    private @Nullable DisplayTagBinding vexmineplus$displayTagBinding;

    @Override
    public @Nullable DisplayTagBinding vexmineplus$displayTag() {
        return vexmineplus$displayTagBinding;
    }

    @Override
    public void vexmineplus$setDisplayTag(@Nullable DisplayTagBinding binding) {
        vexmineplus$displayTagBinding = binding;
    }
}
//?}
