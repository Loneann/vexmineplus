package dev.lonean.vexmineplus.mixin.client.cosmetics;

//? if > 1.8.9 {
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import dev.lonean.vexmineplus.client.lobby.LobbyAntics;
import dev.lonean.vexmineplus.client.lobby.LobbyHerobrine;
import dev.lonean.vexmineplus.client.lobby.LobbyHerobrineLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import dev.lonean.vexmineplus.client.cosmetics.render.CosmeticRenderLayer;
import dev.lonean.vexmineplus.client.emotes.props.EmotePropLayer;
import dev.lonean.vexmineplus.compat.EntityModelFeaturesCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.model.geom.ModelPart;
import dev.lonean.vexmineplus.client.cosmetics.render.FirstPersonHands;

//? if >= 1.21.11 {
import net.minecraft.client.model.player.PlayerModel;
//?}

//? if >= 1.21.10 {
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import dev.lonean.vexmineplus.client.cosmetics.render.PreviewCapeLayer;
//?}

//? if >= 1.21.4 {
import dev.lonean.vexmineplus.client.cosmetics.access.AvatarEmoteRenderAccess;
import dev.lonean.vexmineplus.client.cosmetics.access.PlayerEmotesAccess;
import dev.lonean.vexmineplus.client.cosmetics.signals.PlayerSignals;
import dev.lonean.vexmineplus.client.cosmetics.signals.PlayerSignalsRenderAccess;
import dev.lonean.vexmineplus.client.emotes.playback.EmoteController;
import dev.lonean.vexmineplus.client.gui.pausescreen.PauseAvatar;
import dev.lonean.vexmineplus.client.lobby.LobbyAvatar;
import dev.lonean.vexmineplus.compat.NotEnoughAnimationsCompat;
//?}

//? if >= 1.21.10 {
import dev.lonean.vexmineplus.client.gui.preview.PlayerPreviewRenderer;
//?}

//? if < 1.21.11 {
/*import net.minecraft.client.model.PlayerModel;
*///?}

//? if < 1.21.10 {
/*import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
*///?}

//? if = 1.21.1 {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import dev.lonean.vexmineplus.client.emotes.duo.MarkerGhost;
import dev.lonean.vexmineplus.client.gui.pausescreen.PauseAvatar;
*///?}

//? if >= 1.21.10 {
@Mixin(AvatarRenderer.class)
//?} else {
/*@Mixin(PlayerRenderer.class)
*///?}
public class MixinAvatarRenderer {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void vexmineplus$addEffectLayer(EntityRendererProvider.Context context, boolean slimSteve, CallbackInfo ci) {
        EntityModelFeaturesCompat.register();
        //? if >= 1.21.10 {
        AvatarRenderer<?> invoker = (AvatarRenderer<?>) (Object) this;
        //?} else
        /*PlayerRenderer invoker = (PlayerRenderer) (Object) this;*/

        //? if >= 1.21.10 {
        // this is the AvatarRenderer, whose layer parent has exactly these types
        @SuppressWarnings("unchecked")
        RenderLayerParent<AvatarRenderState, PlayerModel> parent =
                (RenderLayerParent<AvatarRenderState, PlayerModel>) this;
        //?} else {
        /*// this is the PlayerRenderer, whose layer parent has exactly these types
        @SuppressWarnings("unchecked")
        RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent =
            (RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>>) this;
        *///?}

        invoker.addLayer(new EmotePropLayer(parent));
        //? if >= 1.21.10 {
        invoker.addLayer(new CosmeticRenderLayer(parent, context.getEquipmentAssets()));
        //?} else
        /*invoker.addLayer(new CosmeticRenderLayer(parent));*/
        invoker.addLayer(new LobbyHerobrineLayer(parent));

        //? if >= 1.21.10 {
        if (FabricLoader.getInstance().isModLoaded("waveycapes")) {
            invoker.layers.add(
                    new PreviewCapeLayer(parent, context.getModelSet(), context.getEquipmentAssets()));
        }
        //?}
    }
//?}

    //? if >= 1.21.4 {
    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
            at = @At("RETURN")
    )
    private void vexmineplus$bindEmoteState(Avatar entity, AvatarRenderState state, float partialTicks, CallbackInfo ci) {
        PauseAvatar.apply(entity, state);
        if (entity instanceof LobbyAvatar || PlayerPreviewRenderer.isPreviewEntity(entity)) {
            NotEnoughAnimationsCompat.detach(state);
        }
        EmoteController controller = entity instanceof PlayerEmotesAccess playerAccess
                ? playerAccess.vexmineplus$emoteController()
                : null;

        if (controller != null) {
            state.vexmineplus$bindEmoteController(controller);
        }
    }

    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
            at = @At("RETURN")
    )
    private void vexmineplus$extractSignals(Avatar entity, AvatarRenderState state, float partialTicks, CallbackInfo ci) {
        PlayerSignals.extract(entity, state, partialTicks);
    }
    //?}

    //? if >= 1.21.10 {
    @Inject(
            method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V",
            at = @At("HEAD")
    )
    private void vexmineplus$leanHerobrine(AvatarRenderState state, PoseStack poseStack, float bodyRot, float scale, CallbackInfo ci) {
        LobbyHerobrine.lean(state.id, poseStack);
        LobbyAntics.spin(state.id, poseStack);
    }
    //?} elif > 1.8.9 {
    /*@Inject(
        method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V",
        at = @At("HEAD")
    )
    private void vexmineplus$leanHerobrine(AbstractClientPlayer player, PoseStack poseStack, float bob, float bodyRot, float partialTick, float scale, CallbackInfo ci) {
        LobbyHerobrine.lean(player.getId(), poseStack);
        LobbyAntics.spin(player.getId(), poseStack);
    }

    @Inject(method = "renderNameTag(Lnet/minecraft/client/player/AbstractClientPlayer;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IF)V", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$hidePauseAvatarName(AbstractClientPlayer player, Component name, PoseStack poseStack, MultiBufferSource buffers, int light, float partialTick, CallbackInfo ci) {
        if (PauseAvatar.hidesName(player) || MarkerGhost.isGhost(player)) ci.cancel();
    }
    *///?}

    //? if >= 1.21.10 {
    //~ if >= 26.4 'renderHand' -> 'submitHand'
    @Inject(method = "submitHand", at = @At("RETURN"))
    private void vexmineplus$drawHandCosmetics(
            CallbackInfo ci,
            @Local(argsOnly = true) PoseStack poseStack,
            @Local(argsOnly = true) SubmitNodeCollector collector,
            @Local(argsOnly = true) int light,
            @Local(argsOnly = true) ModelPart arm
    ) {
        PlayerModel model = ((AvatarRenderer<?>) (Object) this).getModel();
        FirstPersonHands.submit(poseStack, collector, light, arm, arm == model.rightArm);
    }
    //?} elif > 1.8.9 {
    /*@Inject(method = "renderHand", at = @At("RETURN"))
    private void vexmineplus$drawHandCosmetics(
        CallbackInfo ci,
        @Local(argsOnly = true) PoseStack poseStack,
        @Local(argsOnly = true) MultiBufferSource buffers,
        @Local(argsOnly = true) int light,
        @Local(argsOnly = true, ordinal = 0) ModelPart arm
    ) {
        PlayerModel<AbstractClientPlayer> model = ((PlayerRenderer) (Object) this).getModel();
        FirstPersonHands.render(poseStack, buffers, light, arm, arm == model.rightArm);
    }
    *///?}
//? if > 1.8.9
}

//? if = 1.8.9 {
/*import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.PlayerRenderer;
import dev.lonean.vexmineplus.client.lobby.LobbyAntics;
import dev.lonean.vexmineplus.client.lobby.LobbyHerobrine;
import dev.lonean.vexmineplus.client.cosmetics.render.CosmeticRenderLayer;
import dev.lonean.vexmineplus.client.cosmetics.render.FirstPersonHands;
import dev.lonean.vexmineplus.client.emotes.playback.EmotePoser;
import dev.lonean.vexmineplus.client.emotes.props.EmotePropLayer;
import dev.lonean.vexmineplus.client.lobby.LobbyHerobrineLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public class MixinAvatarRenderer {
    @Inject(method = "<init>(Lnet/minecraft/client/render/entity/EntityRenderDispatcher;Z)V", at = @At("RETURN"))
    private void vexmineplus$addCosmeticLayer(EntityRenderDispatcher dispatcher, boolean thinArms, CallbackInfo ci) {
        PlayerRenderer self = (PlayerRenderer) (Object) this;
        self.addLayer(new EmotePropLayer(self));
        self.addLayer(new CosmeticRenderLayer(self));
        self.addLayer(new LobbyHerobrineLayer(self));
    }

    @Inject(method = {"renderRightArm", "renderLeftArm"}, at = @At("HEAD"))
    private void vexmineplus$enterFirstPersonHand(CallbackInfo ci) {
        EmotePoser.firstPersonHand = true;
    }

    @Inject(method = {"renderRightArm", "renderLeftArm"}, at = @At("RETURN"))
    private void vexmineplus$exitFirstPersonHand(CallbackInfo ci) {
        EmotePoser.firstPersonHand = false;
    }

    @Inject(method = "renderRightArm", at = @At("RETURN"))
    private void vexmineplus$drawRightHandCosmetics(AbstractClientPlayer player, CallbackInfo ci) {
        FirstPersonHands.render(player, ((PlayerRenderer) (Object) this).getModel().rightArm, true);
    }

    @Inject(method = "renderLeftArm", at = @At("RETURN"))
    private void vexmineplus$drawLeftHandCosmetics(AbstractClientPlayer player, CallbackInfo ci) {
        FirstPersonHands.render(player, ((PlayerRenderer) (Object) this).getModel().leftArm, false);
    }

    @Inject(method = "applyRotation(Lnet/minecraft/client/player/AbstractClientPlayer;FFF)V", at = @At("HEAD"))
    private void vexmineplus$leanHerobrine(AbstractClientPlayer player, float bob, float bodyYaw, float tickDelta, CallbackInfo ci) {
        LobbyHerobrine.lean(player.getId());
        LobbyAntics.spin(player.getId());
    }
}
*///?}
