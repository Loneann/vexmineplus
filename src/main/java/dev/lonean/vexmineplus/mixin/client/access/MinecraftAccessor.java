package dev.lonean.vexmineplus.mixin.client.access;

//? if > 1.8.9 {
import com.mojang.authlib.minecraft.UserApiService;
import net.minecraft.client.User;
import net.minecraft.client.multiplayer.ProfileKeyPairManager;
import net.minecraft.client.telemetry.ClientTelemetryManager;
//?} else {
/*import com.mojang.authlib.properties.PropertyMap;
import net.minecraft.client.Session;
import net.minecraft.network.Connection;
import net.minecraft.client.render.pipeline.RenderTarget;
*///?}
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import java.util.concurrent.CompletableFuture;

//? if >= 26.3 {
import com.mojang.authlib.services.ProfileResult;
//?}

//? if < 26.3 && > 1.8.9 {
/*import com.mojang.authlib.yggdrasil.ProfileResult;
*///?}

//? if >= 1.21.10
import net.minecraft.client.particle.ParticleEngine;

//? if >= 26.2 {
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import net.minecraft.client.gui.screens.social.RemoteFriendListUpdateHandler;
//?}

//? if < 1.21.8 && > 1.8.9 {
/*import com.mojang.blaze3d.pipeline.RenderTarget;
*///?}

@Mixin(Minecraft.class)
public interface MinecraftAccessor {
    //? if > 1.8.9 {
    @Accessor("missTime")
    void vexmineplus$setAttackDelay(int ticks);
    //?} else {
    /*@Accessor("attackCooldown")
    void vexmineplus$setAttackDelay(int ticks);
    *///?}

    //? if > 1.8.9 {
    @Mutable
    @Accessor("user")
    void vexmineplus$setUser(User user);

    @Mutable
    @Accessor("profileFuture")
    void vexmineplus$setProfileFuture(CompletableFuture<ProfileResult> profileFuture);

    @Mutable
    @Accessor("userApiService")
    void vexmineplus$setUserApiService(UserApiService userApiService);

    @Mutable
    @Accessor("userPropertiesFuture")
    void vexmineplus$setUserPropertiesFuture(CompletableFuture<UserApiService.UserProperties> userPropertiesFuture);

    @Mutable
    @Accessor("profileKeyPairManager")
    void vexmineplus$setProfileKeyPairManager(ProfileKeyPairManager profileKeyPairManager);

    @Mutable
    @Accessor("telemetryManager")
    void vexmineplus$setTelemetryManager(ClientTelemetryManager telemetryManager);

    //? if >= 26.2 {
    @Mutable
    @Accessor("playerSocialManager")
    void vexmineplus$setPlayerSocialManager(PlayerSocialManager playerSocialManager);

    @Accessor("remoteFriendListUpdateHandler")
    RemoteFriendListUpdateHandler vexmineplus$getRemoteFriendListUpdateHandler();

    @Mutable
    @Accessor("remoteFriendListUpdateHandler")
    void vexmineplus$setRemoteFriendListUpdateHandler(RemoteFriendListUpdateHandler handler);
    //?}

    //?} else {
    /*@Mutable
    @Accessor("session")
    void vexmineplus$setSession(Session session);

    @Accessor("profileProperties")
    PropertyMap vexmineplus$getProfileProperties();

    @Accessor("renderTarget")
    void vexmineplus$setMainRenderTarget(RenderTarget target);

    @Accessor("connection")
    Connection vexmineplus$getConnection();
    *///?}

    //? if >= 1.21.10 {
    @Mutable
    @Accessor("particleEngine")
    void vexmineplus$setParticleEngine(ParticleEngine engine);
    //?}

    //? if < 1.21.8 && > 1.8.9 {
    /*@Mutable
    @Accessor("mainRenderTarget")
    void vexmineplus$setMainRenderTarget(RenderTarget target);
    *///?}
}
