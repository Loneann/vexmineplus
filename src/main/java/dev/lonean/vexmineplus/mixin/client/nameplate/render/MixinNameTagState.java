package dev.lonean.vexmineplus.mixin.client.nameplate.render;

//? if >= 1.21.4 {
import dev.lonean.vexmineplus.client.nameplate.render.NameTagBinding;
import dev.lonean.vexmineplus.client.nameplate.render.NameTagState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

@Mixin(AvatarRenderState.class)
public class MixinNameTagState implements NameTagState {
    @Unique
    private @Nullable NameTagBinding vexmineplus$nameTagBinding;

    @Override
    public @Nullable NameTagBinding vexmineplus$nameTag() {
        return vexmineplus$nameTagBinding;
    }

    @Override
    public void vexmineplus$setNameTag(@Nullable NameTagBinding binding) {
        vexmineplus$nameTagBinding = binding;
    }
}
//?}
