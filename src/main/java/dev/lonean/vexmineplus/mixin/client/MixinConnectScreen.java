package dev.lonean.vexmineplus.mixin.client;

//? if > 1.8.9 {
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.TransferState;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import dev.lonean.vexmineplus.client.VexminePlusRecentServers;
import com.llamalad7.mixinextras.injector.WrapWithCondition;
import dev.lonean.vexmineplus.client.gui.screens.connection.ConnectingScreen;
import dev.lonean.vexmineplus.client.gui.screens.connection.ConnectionTarget;
import dev.lonean.vexmineplus.client.lobby.LobbyScene;
import dev.lonean.vexmineplus.client.launcher.SessionRefresh;
import dev.lonean.vexmineplus.client.network.p2p.P2PConnectionContext;
import dev.lonean.vexmineplus.client.network.p2p.P2PSessionManager;
import dev.lonean.vexmineplus.client.utils.ClientPlatform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ConnectScreen.class)
public class MixinConnectScreen {
    @Inject(method = "startConnecting", at = @At("HEAD"), cancellable = true)
    private static void vexmineplus$blockWhileConnecting(
        Screen screen,
        Minecraft minecraft,
        ServerAddress address,
        ServerData serverData,
        boolean quickPlay,
        TransferState transferState,
        CallbackInfo ci
    ) {
        if (ClientPlatform.INSTANCE.currentScreen() instanceof ConnectingScreen) {
            ci.cancel();
            return;
        }
        ConnectionTarget.note(serverData, address);
    }

    //? if >= 1.21.11 {
    @WrapWithCondition(
        method = "startConnecting",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;disconnectWithProgressScreen(Z)V")
    )
    private static boolean vexmineplus$keepLobbyScene(Minecraft minecraft, boolean stopSound) {
        return !LobbyScene.holdForJoin();
    }
    //?} else {
    /*@WrapWithCondition(
        method = "startConnecting",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;disconnect()V")
    )
    private static boolean vexmineplus$keepLobbyScene(Minecraft minecraft) {
        return !LobbyScene.holdForJoin();
    }
    *///?}

    @Inject(method = "startConnecting", at = @At("HEAD"))
    private static void vexmineplus$trackConnectAttempt(
        Screen screen,
        Minecraft minecraft,
        ServerAddress address,
        ServerData serverData,
        boolean quickPlay,
        TransferState transferState,
        CallbackInfo ci
    ) {
        SessionRefresh.onConnectStarted(screen, address, serverData, quickPlay, transferState);
        if (serverData == null || !P2PSessionManager.P2P_PLACEHOLDER_IP.equals(serverData.ip)) {
            P2PConnectionContext.clearPendingJoin();
            if (serverData != null) {
                VexminePlusRecentServers.record(serverData.name, serverData.ip);
            }
        }
    }
}
//?} else {
/*import com.llamalad7.mixinextras.injector.WrapWithCondition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.client.world.ClientWorld;
import dev.lonean.vexmineplus.client.VexminePlusRecentServers;
import dev.lonean.vexmineplus.client.gui.screens.connection.ConnectionTarget;
import dev.lonean.vexmineplus.client.lobby.LobbyScene;
import dev.lonean.vexmineplus.client.launcher.SessionRefresh;
import dev.lonean.vexmineplus.client.network.p2p.P2PConnectionContext;
import dev.lonean.vexmineplus.client.network.p2p.P2PSessionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ConnectScreen.class)
public class MixinConnectScreen {
    @WrapWithCondition(
        method = {
            "<init>(Lnet/minecraft/client/gui/screen/Screen;Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/options/ServerListEntry;)V",
            "<init>(Lnet/minecraft/client/gui/screen/Screen;Lnet/minecraft/client/Minecraft;Ljava/lang/String;I)V"
        },
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;setWorld(Lnet/minecraft/client/world/ClientWorld;)V")
    )
    private boolean vexmineplus$keepLobbyScene(Minecraft minecraft, ClientWorld world) {
        return !LobbyScene.holdForJoin();
    }

    @Inject(
        method = "<init>(Lnet/minecraft/client/gui/screen/Screen;Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/options/ServerListEntry;)V",
        at = @At("RETURN")
    )
    private void vexmineplus$noteServer(Screen parent, Minecraft minecraft, ServerListEntry server, CallbackInfo ci) {
        ConnectionTarget.note(server, null, 0);
    }

    @Inject(
        method = "<init>(Lnet/minecraft/client/gui/screen/Screen;Lnet/minecraft/client/Minecraft;Ljava/lang/String;I)V",
        at = @At("RETURN")
    )
    private void vexmineplus$noteAddress(Screen parent, Minecraft minecraft, String host, int port, CallbackInfo ci) {
        ConnectionTarget.note(null, host, port);
    }

    @Inject(
        method = "<init>(Lnet/minecraft/client/gui/screen/Screen;Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/options/ServerListEntry;)V",
        at = @At("RETURN")
    )
    private void vexmineplus$trackConnectAttempt(Screen parent, Minecraft minecraft, ServerListEntry server, CallbackInfo ci) {
        SessionRefresh.onConnectStarted(parent, server);
        if (server != null && !P2PSessionManager.P2P_PLACEHOLDER_IP.equals(server.ip)) {
            VexminePlusRecentServers.record(server.name, server.ip);
        }
    }

    @Inject(method = "connect", at = @At("HEAD"))
    private void vexmineplus$clearStaleP2PJoin(String address, int port, CallbackInfo ci) {
        if (!P2PSessionManager.P2P_PLACEHOLDER_IP.equals(address)) {
            P2PConnectionContext.clearPendingJoin();
        }
    }
}
*///?}
