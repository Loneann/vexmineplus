package dev.lonean.vexmineplus.mixin.client;

//? if > 1.8.9 {

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import dev.lonean.vexmineplus.client.VexminePlusBadge;
import dev.lonean.vexmineplus.client.cosmetics.moments.Moments;
import dev.lonean.vexmineplus.client.cosmetics.render.WearerJumps;
import dev.lonean.vexmineplus.client.emoji.EmojiRegistry;
import dev.lonean.vexmineplus.server.ServerIntegration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class MixinClientPacketListener {
    @Unique
    //? if >= 1.21.10 {
    private static final String VEXMINEPLUS_SAME_THREAD = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/network/PacketProcessor;)V";
    //?} else {
    /*private static final String VEXMINEPLUS_SAME_THREAD = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V";
    *///?}

    @ModifyVariable(method = "sendChat(Ljava/lang/String;)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private String vexmineplus$emojiChat(String message) {
        return EmojiRegistry.toShortcodes(message);
    }

    @ModifyVariable(method = "sendCommand(Ljava/lang/String;)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private String vexmineplus$emojiCommand(String command) {
        return EmojiRegistry.commandToShortcodes(command);
    }

    @Inject(method = "handleLogin", at = @At("TAIL"))
    private void vexmineplus$serverSession(ClientboundLoginPacket packet, CallbackInfo ci) {
        ServerIntegration.onJoinGame();
    }

    @Inject(
            method = "handleRespawn",
            at = @At(value = "INVOKE", target = VEXMINEPLUS_SAME_THREAD, shift = At.Shift.AFTER)
    )
    private void vexmineplus$respawnMoment(ClientboundRespawnPacket packet, CallbackInfo ci) {
        Moments.onRespawnPacket();
    }

    @Inject(method = "handleRespawn", at = @At("TAIL"))
    private void vexmineplus$respawnBreaksRings(ClientboundRespawnPacket packet, CallbackInfo ci) {
        WearerJumps.localRespawned();
    }

    @Inject(
            method = "handleMovePlayer",
            at = @At(value = "INVOKE", target = VEXMINEPLUS_SAME_THREAD, shift = At.Shift.AFTER)
    )
    private void vexmineplus$positionSyncStarts(ClientboundPlayerPositionPacket packet, CallbackInfo ci) {
        WearerJumps.localSyncStarted();
    }

    @Inject(method = "handleMovePlayer", at = @At("TAIL"))
    private void vexmineplus$positionSyncBreaksRings(ClientboundPlayerPositionPacket packet, CallbackInfo ci) {
        WearerJumps.localSyncEnded();
    }

    @Inject(
            method = "handleTeleportEntity",
            at = @At(value = "INVOKE", target = VEXMINEPLUS_SAME_THREAD, shift = At.Shift.AFTER)
    )
    private void vexmineplus$teleportBreaksRings(ClientboundTeleportEntityPacket packet, CallbackInfo ci) {
        WearerJumps.entityTeleported(packet);
    }

    @Inject(method = "handleAddEntity", at = @At("TAIL"))
    private void vexmineplus$appearBreaksRings(ClientboundAddEntityPacket packet, CallbackInfo ci) {
        WearerJumps.entityAppeared(packet.getId());
    }

    @Inject(method = "handlePlayerInfoUpdate", at = @At("TAIL"))
    private void vexmineplus$tabInfoUpdated(ClientboundPlayerInfoUpdatePacket packet, CallbackInfo ci) {
        VexminePlusBadge.tabLayoutDirty = true;
    }

    @Inject(method = "handlePlayerInfoRemove", at = @At("TAIL"))
    private void vexmineplus$tabInfoRemoved(ClientboundPlayerInfoRemovePacket packet, CallbackInfo ci) {
        VexminePlusBadge.tabLayoutDirty = true;
    }

    @Inject(method = "handleSetPlayerTeamPacket", at = @At("TAIL"))
    private void vexmineplus$tabTeamChanged(ClientboundSetPlayerTeamPacket packet, CallbackInfo ci) {
        VexminePlusBadge.tabLayoutDirty = true;
    }
}
//?} else {
/*import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.network.packet.s2c.play.AddPlayerS2CPacket;
import net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityTeleportS2CPacket;
import net.minecraft.network.packet.s2c.play.LoginS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerInfoS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.TeamS2CPacket;
import dev.lonean.vexmineplus.client.VexminePlusBadge;
import dev.lonean.vexmineplus.client.cosmetics.moments.MomentChannel;
import dev.lonean.vexmineplus.client.cosmetics.moments.Moments;
import dev.lonean.vexmineplus.client.cosmetics.render.WearerJumps;
import dev.lonean.vexmineplus.client.emoji.EmojiRegistry;
import dev.lonean.vexmineplus.client.network.p2p.P2PSessionManager;
import dev.lonean.vexmineplus.server.ServerChannels;
import dev.lonean.vexmineplus.server.ServerIntegration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class MixinClientPacketListener {
    @ModifyVariable(method = "sendPacket", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private Packet<?> vexmineplus$emojiChat(Packet<?> packet) {
        if (packet instanceof ChatMessageC2SPacket chat) {
            String message = chat.getMessage();
            String converted = message.startsWith("/") ? EmojiRegistry.commandToShortcodes(message) : EmojiRegistry.toShortcodes(message);
            if (!converted.equals(message)) {
                return new ChatMessageC2SPacket(converted);
            }
        }
        return packet;
    }

    @Inject(method = "closeWorld", at = @At("HEAD"))
    private void vexmineplus$onDisconnect(CallbackInfo ci) {
        P2PSessionManager.onClientDisconnected();
        ServerIntegration.onDisconnect();
        MomentChannel.reset();
    }

    @Inject(
        method = "handleCustomPayload",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/PacketUtils;ensureOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/handler/PacketHandler;Lnet/minecraft/util/thread/BlockableEventLoop;)V",
            shift = At.Shift.AFTER
        )
    )
    private void vexmineplus$serverChannels(CustomPayloadS2CPacket packet, CallbackInfo ci) {
        ServerChannels.onLegacyPayload(packet.getChannel(), packet.getData());
        MomentChannel.onLegacyPayload(packet.getChannel(), packet.getData());
    }

    @Inject(method = "handleLogin", at = @At("TAIL"))
    private void vexmineplus$serverSession(LoginS2CPacket packet, CallbackInfo ci) {
        ServerIntegration.onJoinGame();
    }

    @Inject(
        method = "handlePlayerRespawn",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/PacketUtils;ensureOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/handler/PacketHandler;Lnet/minecraft/util/thread/BlockableEventLoop;)V",
            shift = At.Shift.AFTER
        )
    )
    private void vexmineplus$respawnMoment(PlayerRespawnS2CPacket packet, CallbackInfo ci) {
        Moments.onRespawnPacket();
    }

    @Inject(method = "handlePlayerRespawn", at = @At("TAIL"))
    private void vexmineplus$respawned(PlayerRespawnS2CPacket packet, CallbackInfo ci) {
        WearerJumps.localRespawned();
        ServerChannels.onLegacyRespawn();
    }

    @Inject(
        method = "handlePlayerMove",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/PacketUtils;ensureOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/handler/PacketHandler;Lnet/minecraft/util/thread/BlockableEventLoop;)V",
            shift = At.Shift.AFTER
        )
    )
    private void vexmineplus$positionSyncStarts(PlayerMoveS2CPacket packet, CallbackInfo ci) {
        WearerJumps.localSyncStarted();
    }

    @Inject(method = "handlePlayerMove", at = @At("TAIL"))
    private void vexmineplus$positionSyncBreaksRings(PlayerMoveS2CPacket packet, CallbackInfo ci) {
        WearerJumps.localSyncEnded();
    }

    @Inject(
        method = "handleEntityTeleport",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/PacketUtils;ensureOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/handler/PacketHandler;Lnet/minecraft/util/thread/BlockableEventLoop;)V",
            shift = At.Shift.AFTER
        )
    )
    private void vexmineplus$teleportBreaksRings(EntityTeleportS2CPacket packet, CallbackInfo ci) {
        WearerJumps.entityTeleported(packet);
    }

    @Inject(method = "handleAddPlayer", at = @At("TAIL"))
    private void vexmineplus$appearBreaksRings(AddPlayerS2CPacket packet, CallbackInfo ci) {
        WearerJumps.entityAppeared(packet.getId());
    }

    @Inject(method = "handlePlayerInfo", at = @At("TAIL"))
    private void vexmineplus$tabInfoUpdated(PlayerInfoS2CPacket packet, CallbackInfo ci) {
        VexminePlusBadge.tabLayoutDirty = true;
    }

    @Inject(method = "handleTeam", at = @At("TAIL"))
    private void vexmineplus$tabTeamChanged(TeamS2CPacket packet, CallbackInfo ci) {
        VexminePlusBadge.tabLayoutDirty = true;
    }
}
*///?}
