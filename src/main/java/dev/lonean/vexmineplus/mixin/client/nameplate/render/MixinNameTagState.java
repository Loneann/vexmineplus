package dev.lonean.vexmineplus.mixin.client.nameplate.render;

//? if >= 1.21.4 {
import dev.lonean.vexmineplus.client.nameplate.render.NameTagBinding;
import dev.lonean.vexmineplus.client.nameplate.render.NameTagState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

@Mixin(AvatarRenderState.class)
public class MixinNameTagState implements NameTagState {
    @Unique
    private NameTagBinding vexmineplus$nameTagBinding;

    @Override
    public NameTagBinding vexmineplus$nameTag() {
        return vexmineplus$nameTagBinding;
    }

    @Override
    public void vexmineplus$setNameTag(NameTagBinding binding) {
        vexmineplus$nameTagBinding = binding;
    }
}
//?}
