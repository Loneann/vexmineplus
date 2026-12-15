package dev.lonean.vexmineplus.mixin.client.access;

//? if > 1.8.9 {
import io.netty.channel.ChannelFuture;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ConnectScreen.class)
public interface ConnectionConnectScreenAccessor {
    @Accessor("parent")
    Screen vexmineplusParent();

    @Accessor("status")
    Component vexmineplusStatus();

    @Accessor("connection")
    Connection vexmineplusConnection();

    @Accessor("channelFuture")
    ChannelFuture vexmineplusChannelFuture();

    @Accessor("channelFuture")
    void vexmineplusSetChannelFuture(ChannelFuture future);

    @Accessor("aborted")
    void vexmineplusSetAborted(boolean aborted);
}
//?}
