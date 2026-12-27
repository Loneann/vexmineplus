package dev.lonean.vexmineplus.mixin.client.apollo;

//? if >= 1.21.4 {
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import dev.lonean.vexmineplus.client.apollo.ApolloRenderStateAccess;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.UUID;

@Mixin(EntityRenderState.class)
public class MixinApolloEntityRenderState implements ApolloRenderStateAccess {
    @Unique
    private int vexmineplus$apolloEntityId;

    @Unique
    private @Nullable UUID vexmineplus$apolloUuid;

    @Override
    public int vexmineplus$apolloEntityId() {
        return vexmineplus$apolloEntityId;
    }

    @Override
    public @Nullable UUID vexmineplus$apolloUuid() {
        return vexmineplus$apolloUuid;
    }

    @Override
    public void vexmineplus$setApolloEntity(int entityId, UUID uuid) {
        vexmineplus$apolloEntityId = entityId;
        vexmineplus$apolloUuid = uuid;
    }
}
//?}
