package dev.lonean.vexmineplus.mixin.client;

//? if > 1.8.9 {
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import dev.lonean.vexmineplus.client.emoji.EmojiRegistry;
import dev.lonean.vexmineplus.client.utils.ServerUtils;
import dev.lonean.vexmineplus.compat.E4mcCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if < 1.21.11 {
/*import net.minecraft.network.chat.FormattedText;
import org.spongepowered.asm.mixin.injection.ModifyArg;
*///?}

@Mixin(ChatComponent.class)
public class MixinChatComponent {
    //? if < 1.21.11 {
    /*// emoji are applied to the display lines only, so the stored message stays comparable for chat compacting mods
    @ModifyArg(
        method = "addMessageToDisplayQueue",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ComponentRenderUtils;wrapComponents(Lnet/minecraft/network/chat/FormattedText;ILnet/minecraft/client/gui/Font;)Ljava/util/List;"),
        index = 0
    )
    private FormattedText vexmineplus$emojiLines(FormattedText text) {
        return EmojiRegistry.transformForViewer(text);
    }
    *///?}

    @Inject(
            //? if >= 26.1 {
            method = "addClientSystemMessage",
            //?} else {
            /*method = "addMessage(Lnet/minecraft/network/chat/Component;)V",
            *///?}
            at = @At("HEAD"),
            cancellable = true
    )
    private void vexmineplus$hideBobbyUpgradeMessage(Component message, CallbackInfo ci) {
        if (vexmineplus$isBobbyUpgradeMessage(message) && ServerUtils.isOnHypixel()) ci.cancel();
    }

    @Inject(
            //? if >= 26.1 {
            method = "addClientSystemMessage",
            //?} else {
            /*method = "addMessage(Lnet/minecraft/network/chat/Component;)V",
            *///?}
            at = @At("HEAD")
    )
    private void vexmineplus$observeE4mcLink(Component message, CallbackInfo ci) {
        E4mcCompat.observe(message);
    }

    @Unique
    private static boolean vexmineplus$isBobbyUpgradeMessage(Component message) {
        if (!(message.getContents() instanceof TranslatableContents contents)) {
            return false;
        }
        String key = contents.getKey();
        return "bobby.upgrade.required".equals(key) || "bobby.upgrade.fallback_world".equals(key);
    }
}
//?} else {
/*import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import dev.lonean.vexmineplus.client.emoji.EmojiRegistry;
import dev.lonean.vexmineplus.compat.E4mcCompat;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatComponent.class)
public class MixinChatComponent {
    @Inject(method = "addMessage(Lnet/minecraft/network/chat/Component;)V", at = @At("HEAD"))
    private void vexmineplus$observeE4mcLink(Component message, CallbackInfo ci) {
        E4mcCompat.observe(message);
    }

    // emoji are applied to the display lines only, so the stored message stays comparable for chat compacting mods
    @ModifyArg(
        method = "addMessage(Lnet/minecraft/network/chat/Component;IIZ)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ComponentRenderUtils;wrapText(Lnet/minecraft/network/chat/Component;ILnet/minecraft/client/gui/Font;ZZ)Ljava/util/List;"),
        index = 0
    )
    private @Nullable Component vexmineplus$emojiLines(@Nullable Component text) {
        return EmojiRegistry.transformLegacy(text);
    }
}
*///?}
