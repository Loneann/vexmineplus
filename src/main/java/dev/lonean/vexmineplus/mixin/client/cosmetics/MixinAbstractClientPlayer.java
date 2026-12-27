package dev.lonean.vexmineplus.mixin.client.cosmetics;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import dev.lonean.vexmineplus.client.cosmetics.CosmeticEquipment;
import dev.lonean.vexmineplus.client.cosmetics.PlayerSkinCache;
import dev.lonean.vexmineplus.client.cosmetics.access.PlayerCapeAccess;
import dev.lonean.vexmineplus.client.cosmetics.access.PlayerCosmeticsAccess;
import dev.lonean.vexmineplus.client.cosmetics.access.PlayerEmotesAccess;
import dev.lonean.vexmineplus.client.cosmetics.capes.CapeCache;
import dev.lonean.vexmineplus.client.emotes.playback.EmoteController;
import dev.lonean.vexmineplus.compat.LinkedModOutfits;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

//? if >= 1.21.10 {
import net.minecraft.world.entity.player.PlayerSkin;
//?}

//? if < 1.21.10 {
/*import net.minecraft.client.resources.PlayerSkin;
*///?}

@Mixin(value = AbstractClientPlayer.class, priority = 1500)
public abstract class MixinAbstractClientPlayer implements PlayerEmotesAccess, PlayerCosmeticsAccess, PlayerCapeAccess {
    @Shadow
    private PlayerInfo playerInfo;

    @Unique
    private @Nullable EmoteController vexmineplus$emoteController;

    @Unique
    private @Nullable CosmeticEquipment vexmineplus$cosmeticEquipment;

    @Unique
    private final PlayerSkinCache vexmineplus$skinCache = new PlayerSkinCache();

    @Override
    public EmoteController vexmineplus$emoteController() {
        EmoteController controller = vexmineplus$emoteController;
        if (controller == null) {
            controller = new EmoteController();
            vexmineplus$emoteController = controller;
        }
        return controller;
    }

    @Override
    public CosmeticEquipment vexmineplus$cosmeticEquipment() {
        CosmeticEquipment equipment = vexmineplus$cosmeticEquipment;
        if (equipment == null) {
            equipment = new CosmeticEquipment();
            vexmineplus$cosmeticEquipment = equipment;
        }
        return equipment;
    }

    @Override
    public CapeCache vexmineplus$capeCache() {
        return vexmineplus$skinCache.getCapes();
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void vexmineplus$tickEmote(CallbackInfo ci) {
        AbstractClientPlayer self = (AbstractClientPlayer) (Object) this;
        vexmineplus$emoteController().tick(self);
        LinkedModOutfits.tick(self, self.getUUID(), self.tickCount);
    }

    @ModifyReturnValue(method = "getSkin", at = @At("RETURN"))
    private PlayerSkin vexmineplus$replaceCapeTexture(PlayerSkin original) {
        if (this.playerInfo == null) {
            return original;
        }

        GameProfile profile = this.playerInfo.getProfile();
        //~ if >= 1.21.10 'getId' -> 'id'
        UUID player = profile.id();
        return vexmineplus$skinCache.cape(player, profile, original);
    }
}
//?} else {
/*import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.player.Player;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import dev.lonean.vexmineplus.client.cosmetics.CapeResolver;
import dev.lonean.vexmineplus.client.cosmetics.CosmeticEquipment;
import dev.lonean.vexmineplus.client.cosmetics.LocalSkinOverride;
import dev.lonean.vexmineplus.client.cosmetics.access.PlayerCapeAccess;
import dev.lonean.vexmineplus.client.cosmetics.access.PlayerCosmeticsAccess;
import dev.lonean.vexmineplus.client.cosmetics.access.PlayerEmotesAccess;
import dev.lonean.vexmineplus.client.cosmetics.access.VanillaCapeLookup;
import dev.lonean.vexmineplus.client.cosmetics.capes.CapeCache;
import dev.lonean.vexmineplus.client.cosmetics.capes.CapeLook;
import dev.lonean.vexmineplus.client.emotes.playback.EmoteController;
import dev.lonean.vexmineplus.client.gui.preview.PreviewSkin;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.polyfrost.lint.annotations.AllowInjector;

@Mixin(value = AbstractClientPlayer.class, priority = 1500)
@AllowInjector.DuckInterface(reason = "VanillaCapeLookup is also built from lambdas, so it can't have a default body")
public abstract class MixinAbstractClientPlayer extends Player implements PlayerEmotesAccess, PlayerCosmeticsAccess, PlayerCapeAccess, VanillaCapeLookup {
    @Unique
    private @Nullable EmoteController vexmineplus$emoteController;

    @Unique
    private @Nullable CosmeticEquipment vexmineplus$cosmeticEquipment;

    @Unique
    private final CapeCache vexmineplus$capeCache = new CapeCache();

    // javac needs it because the mixin extends Player, and Mixin never calls it
    @SuppressWarnings("UnusedMethod")
    private MixinAbstractClientPlayer(Level world, GameProfile profile) {
        super(world, profile);
    }

    @Shadow
    protected abstract @Nullable PlayerInfo getInfo();

    @Override
    public EmoteController vexmineplus$emoteController() {
        EmoteController controller = vexmineplus$emoteController;
        if (controller == null) {
            controller = new EmoteController();
            vexmineplus$emoteController = controller;
        }
        return controller;
    }

    @Override
    public CosmeticEquipment vexmineplus$cosmeticEquipment() {
        CosmeticEquipment equipment = vexmineplus$cosmeticEquipment;
        if (equipment == null) {
            equipment = new CosmeticEquipment();
            vexmineplus$cosmeticEquipment = equipment;
        }
        return equipment;
    }

    @Override
    public CapeCache vexmineplus$capeCache() {
        return vexmineplus$capeCache;
    }

    @Override
    public @Nullable Object vexmineplus$vanillaCape() {
        PlayerInfo info = getInfo();
        return info == null ? null : info.getCapeTexture();
    }

    @WrapMethod(method = "getCapeTextureLocation")
    private @Nullable ResourceLocation vexmineplus$replaceCapeTexture(Operation<ResourceLocation> operation) {
        ResourceLocation original = operation.call();
        AbstractClientPlayer self = (AbstractClientPlayer) (Object) this;
        String namespace = original == null ? null : original.getNamespace();
        CapeLook look = vexmineplus$capeCache.resolve(self.getUuid(), self.getGameProfile().getName(), namespace, this);
        return CapeResolver.legacyCape(look, original, this);
    }

    @ModifyReturnValue(method = "getSkinTextureLocation()Lnet/minecraft/resources/ResourceLocation;", at = @At("RETURN"))
    private ResourceLocation vexmineplus$replaceSkinTexture(ResourceLocation original) {
        PreviewSkin skin = vexmineplus$localSkin();
        return skin != null ? skin.getTexture() : original;
    }

    @ModifyReturnValue(method = "getModelType", at = @At("RETURN"))
    private String vexmineplus$replaceSkinModel(String original) {
        PreviewSkin skin = vexmineplus$localSkin();
        if (skin == null) return original;
        return skin.getSlim() ? "slim" : "default";
    }

    @Unique
    private @Nullable PreviewSkin vexmineplus$localSkin() {
        // MixinPlayerInfo handles players that are in the player list
        return getInfo() == null ? LocalSkinOverride.forPlayer(((AbstractClientPlayer) (Object) this).getUuid()) : null;
    }
}
*///?}
