package dev.lonean.vexmineplus.mixin.client;

//? if > 1.8.9 {
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import dev.lonean.vexmineplus.client.emoji.EmojiChatPicker;
import dev.lonean.vexmineplus.client.emoji.EmojiRegistry;
import dev.lonean.vexmineplus.client.emoji.EmojiOverlayAccess;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

//? if >= 26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?}

//? if >= 1.21.10 {
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}

//? if < 26.1 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}

@Mixin(ChatScreen.class)
public abstract class MixinChatScreen extends Screen implements EmojiOverlayAccess {
    @Shadow
    protected EditBox input;
    @Shadow
    private CommandSuggestions commandSuggestions;

    protected MixinChatScreen(Component title) {
        super(title);
    }

    @Unique
    private static final Pattern VEXMINEPLUS$TOKEN = Pattern.compile("(?<![A-Za-z0-9_:/.+\\-]):([a-z0-9_+\\-]{2,})$");
    @Unique
    private static final int VEXMINEPLUS$MAX = 10;
    @Unique
    private static final int VEXMINEPLUS_LINE_H = 12;
    @Unique
    private static final int VEXMINEPLUS_CHAT_BACKGROUND = 0x80000000;

    @Unique
    private final EmojiChatPicker vexmineplus$picker = new EmojiChatPicker();

    @Unique
    private List<String> vexmineplus$suggestions = Collections.emptyList();
    @Unique
    private int vexmineplus$selected = 0;
    @Unique
    private int vexmineplus$tokenStart = -1;
    @Unique
    private @Nullable String vexmineplus$token;
    @Unique
    private int vexmineplus$dismissedStart = -1;

    @Override
    public boolean vexmineplus$emojiOverlayOpen() {
        return vexmineplus$picker.isOpen() || !vexmineplus$suggestions.isEmpty();
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void vexmineplus$installEmojiFormatter(CallbackInfo ci) {
        if (input == null) return;
        //? if >= 1.21.10 {
        input.addFormatter((str, offset) -> vexmineplus$formatInput(str));
        //?} else {
        /*input.setFormatter((str, offset) -> vexmineplus$formatInput(str));
        *///?}
    }

    @Unique
    private FormattedCharSequence vexmineplus$formatInput(String str) {
        if (EmojiRegistry.enabled()) {
            FormattedCharSequence styled = EmojiRegistry.styleInput(str, Style.EMPTY);
            if (styled != null) return styled;
        }
        return FormattedCharSequence.forward(str, Style.EMPTY);
    }

    @Unique
    private void vexmineplus$refresh() {
        vexmineplus$suggestions = Collections.emptyList();
        vexmineplus$tokenStart = -1;
        if (input == null || !EmojiRegistry.enabled()) {
            vexmineplus$token = null;
            return;
        }
        if (commandSuggestions != null && commandSuggestions.isVisible()) {
            vexmineplus$token = null;
            return;
        }
        String value = input.getValue();
        int cursor = Math.min(input.getCursorPosition(), value.length());
        Matcher m = VEXMINEPLUS$TOKEN.matcher(value.substring(0, cursor));
        if (!m.find()) {
            vexmineplus$dismissedStart = -1;
            vexmineplus$token = null;
            return;
        }
        if (m.start() == vexmineplus$dismissedStart) {
            vexmineplus$token = null;
            return;
        }
        vexmineplus$dismissedStart = -1;
        String prefix = m.group(1);
        List<String> found = EmojiRegistry.completions(prefix, VEXMINEPLUS$MAX);
        if (found.isEmpty()) {
            vexmineplus$token = null;
            return;
        }
        if (!prefix.equals(vexmineplus$token)) {
            vexmineplus$selected = 0;
            vexmineplus$token = prefix;
        }
        vexmineplus$suggestions = found;
        vexmineplus$tokenStart = m.start();
        if (vexmineplus$selected >= found.size()) vexmineplus$selected = 0;
    }

    @Unique
    private boolean vexmineplus$accept() {
        if (vexmineplus$suggestions.isEmpty() || vexmineplus$tokenStart < 0) return false;
        String alias = vexmineplus$suggestions.get(vexmineplus$selected);
        String value = input.getValue();
        int cursor = Math.min(input.getCursorPosition(), value.length());
        String before = value.substring(0, vexmineplus$tokenStart);
        String after = value.substring(cursor);
        String insert = ":" + alias + ":";
        input.setValue(before + insert + after);
        input.setCursorPosition((before + insert).length());
        vexmineplus$suggestions = Collections.emptyList();
        vexmineplus$tokenStart = -1;
        vexmineplus$token = null;
        return true;
    }

    @Unique
    private boolean vexmineplus$handleKey(int key, boolean shiftDown) {
        if (vexmineplus$picker.handleKey(key, shiftDown, this::vexmineplus$insertEmoji)) return true;
        if (vexmineplus$suggestions.isEmpty()) return false;
        int n = vexmineplus$suggestions.size();
        return switch (key) {
            case InputConstants.KEY_UP -> {
                vexmineplus$selected = (vexmineplus$selected - 1 + n) % n;
                yield true;
            }
            case InputConstants.KEY_DOWN -> {
                vexmineplus$selected = (vexmineplus$selected + 1) % n;
                yield true;
            }
            case InputConstants.KEY_TAB, InputConstants.KEY_RETURN, InputConstants.KEY_NUMPADENTER -> vexmineplus$accept();
            case InputConstants.KEY_ESCAPE -> {
                vexmineplus$dismissedStart = vexmineplus$tokenStart;
                vexmineplus$suggestions = Collections.emptyList();
                vexmineplus$tokenStart = -1;
                vexmineplus$token = null;
                yield true;
            }
            default -> false;
        };
    }

    @Inject(
            //? if >= 26.4 {
            method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V",
            //?} elif >= 26.1 {
            /*method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V",
            *///?} else {
            /*method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
            *///?}
            at = @At("TAIL")
    )
    private void vexmineplus$renderEmoji(
            //? if >= 26.1 {
            GuiGraphicsExtractor graphics,
            //?} else {
            /*GuiGraphics graphics,
            *///?}
        //? if < 26.4
        //int mouseX, int mouseY, float delta,
            CallbackInfo ci
    ) {
        // Vanilla draws chat lines in this same stratum, and text renders after all fills in a stratum,
        // so without this the chat text shows on top of the picker panel and suggestion list.
        //? if >= 1.21.6
        graphics.nextStratum();
        Font font = Minecraft.getInstance().font;
        if (input != null && EmojiRegistry.enabled()) {
            vexmineplus$picker.layout(input.getX(), input.getY(), input.getWidth());
            //? if >= 26.4 {
            vexmineplus$picker.render(graphics, font, graphics.mouseX(), graphics.mouseY());
            //?} else
            //vexmineplus$picker.render(graphics, font, mouseX, mouseY);
        }
        vexmineplus$refresh();
        if (vexmineplus$suggestions.isEmpty() || vexmineplus$picker.isOpen()) return;
        int x = input.getX();
        int bottom = input.getY() - 2;
        int top = bottom - vexmineplus$suggestions.size() * VEXMINEPLUS_LINE_H;
        int width = 0;
        for (String a : vexmineplus$suggestions) width = Math.max(width, font.width(EmojiRegistry.suggestionRow(a)));
        width += 6;
        graphics.fill(x, top, x + width, bottom, Minecraft.getInstance().options.getBackgroundColor(VEXMINEPLUS_CHAT_BACKGROUND));
        for (int i = 0; i < vexmineplus$suggestions.size(); i++) {
            int rowY = top + i * VEXMINEPLUS_LINE_H;
            if (i == vexmineplus$selected) graphics.fill(x, rowY, x + width, rowY + VEXMINEPLUS_LINE_H, 0x40FFFFFF);
            int color = i == vexmineplus$selected ? 0xFFFFFF00 : 0xFFAAAAAA;
            //? if >= 26.1 {
            graphics.text(font, EmojiRegistry.suggestionRow(vexmineplus$suggestions.get(i)), x + 3, rowY + 2, color);
            //?} else {
            /*graphics.drawString(font, EmojiRegistry.suggestionRow(vexmineplus$suggestions.get(i)), x + 3, rowY + 2, color);
            *///?}
        }
    }

    //? if >= 1.21.10 {
    @Override
    public boolean charTyped(CharacterEvent event) {
        return vexmineplus$picker.charTyped(event.codepoint()) || super.charTyped(event);
    }
    //?} else {
    /*@Override
    public boolean charTyped(char codepoint, int modifiers) {
        return vexmineplus$picker.charTyped(codepoint) || super.charTyped(codepoint, modifiers);
    }
    *///?}

    @Inject(
            //? if >= 1.21.10 {
            method = "keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z",
            //?} else {
            /*method = "keyPressed(III)Z",
            *///?}
            at = @At("HEAD"),
            cancellable = true
    )
    //? if >= 1.21.10 {
    private void vexmineplus$keyPressed(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (vexmineplus$handleKey(event.key(), event.hasShiftDown())) cir.setReturnValue(true);
    }
    //?} else {
    /*private void vexmineplus$keyPressed(int key, int scan, int mods, CallbackInfoReturnable<Boolean> cir) {
        if (vexmineplus$handleKey(key, Screen.hasShiftDown())) cir.setReturnValue(true);
    }
    *///?}

    @Unique
    private boolean vexmineplus$emojiClicked(double mouseX, double mouseY, int button, boolean shiftDown) {
        if (input == null || !EmojiRegistry.enabled()) return false;
        vexmineplus$picker.layout(input.getX(), input.getY(), input.getWidth());
        return vexmineplus$picker.mouseClicked(mouseX, mouseY, button, shiftDown, this::vexmineplus$insertEmoji);
    }

    @Unique
    private boolean vexmineplus$emojiScrolled(double mouseX, double mouseY, double deltaY) {
        if (input == null || !EmojiRegistry.enabled()) return false;
        vexmineplus$picker.layout(input.getX(), input.getY(), input.getWidth());
        return vexmineplus$picker.mouseScrolled(mouseX, mouseY, deltaY);
    }

    @Unique
    private void vexmineplus$insertEmoji(String alias) {
        String value = input.getValue();
        int cursor = Math.min(input.getCursorPosition(), value.length());
        String insert = ":" + alias + ":";
        input.setValue(value.substring(0, cursor) + insert + value.substring(cursor));
        input.setCursorPosition(cursor + insert.length());
    }

    @Inject(
            //? if >= 1.21.10 {
            method = "mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z",
            //?} else {
            /*method = "mouseClicked(DDI)Z",
            *///?}
            at = @At("HEAD"),
            cancellable = true
    )
    //? if >= 1.21.10 {
    private void vexmineplus$mouseClicked(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        if (vexmineplus$emojiClicked(event.x(), event.y(), event.button(), event.hasShiftDown())) cir.setReturnValue(true);
    }
    //?} else {
    /*private void vexmineplus$mouseClicked(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (vexmineplus$emojiClicked(mouseX, mouseY, button, Screen.hasShiftDown())) cir.setReturnValue(true);
    }
    *///?}

    @Inject(method = "mouseScrolled(DDDD)Z", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY, CallbackInfoReturnable<Boolean> cir) {
        if (vexmineplus$emojiScrolled(mouseX, mouseY, deltaY)) cir.setReturnValue(true);
    }
}
//?} else {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.Font;
import org.lwjgl.input.Mouse;
import com.mojang.blaze3d.platform.InputConstants;
import org.polyfrost.oneconfig.internal.legacy.KeyCodes;
import dev.lonean.vexmineplus.client.emoji.EmojiChatPicker;
import dev.lonean.vexmineplus.client.emoji.EmojiRegistry;
import dev.lonean.vexmineplus.client.emoji.EmojiOverlayAccess;
import dev.lonean.vexmineplus.client.emoji.PickerGraphics;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Mixin(ChatScreen.class)
public abstract class MixinChatScreen extends Screen implements EmojiOverlayAccess {
    @Shadow protected EditBox input;

    @Unique private static final Pattern VEXMINEPLUS$TOKEN = Pattern.compile("(?<![A-Za-z0-9_:/.+\\-]):([a-z0-9_+\\-]{2,})$");
    @Unique private static final int VEXMINEPLUS$MAX = 10;
    @Unique private static final int VEXMINEPLUS_LINE_H = 12;
    @Unique private static final int VEXMINEPLUS_CHAT_BACKGROUND = 0x80000000;

    @Unique private final EmojiChatPicker vexmineplus$picker = new EmojiChatPicker();

    @Unique private List<String> vexmineplus$suggestions = Collections.emptyList();
    @Unique private int vexmineplus$selected = 0;
    @Unique private int vexmineplus$tokenStart = -1;
    @Unique private @Nullable String vexmineplus$token;
    @Unique private int vexmineplus$dismissedStart = -1;

    @Override
    public boolean vexmineplus$emojiOverlayOpen() {
        return vexmineplus$picker.isOpen() || !vexmineplus$suggestions.isEmpty();
    }

    @Unique
    private void vexmineplus$layout() {
        vexmineplus$picker.layout(input.x, input.y, input.getInnerWidth());
    }

    @Unique
    private void vexmineplus$refresh() {
        vexmineplus$suggestions = Collections.emptyList();
        vexmineplus$tokenStart = -1;
        if (input == null || !EmojiRegistry.enabled()) {
            vexmineplus$token = null;
            return;
        }
        String value = input.getValue();
        int cursor = Math.min(input.getCursor(), value.length());
        Matcher m = VEXMINEPLUS$TOKEN.matcher(value.substring(0, cursor));
        if (!m.find()) {
            vexmineplus$dismissedStart = -1;
            vexmineplus$token = null;
            return;
        }
        if (m.start() == vexmineplus$dismissedStart) {
            vexmineplus$token = null;
            return;
        }
        vexmineplus$dismissedStart = -1;
        String prefix = m.group(1);
        List<String> found = EmojiRegistry.completions(prefix, VEXMINEPLUS$MAX);
        if (found.isEmpty()) {
            vexmineplus$token = null;
            return;
        }
        if (!prefix.equals(vexmineplus$token)) {
            vexmineplus$selected = 0;
            vexmineplus$token = prefix;
        }
        vexmineplus$suggestions = found;
        vexmineplus$tokenStart = m.start();
        if (vexmineplus$selected >= found.size()) vexmineplus$selected = 0;
    }

    @Unique
    private boolean vexmineplus$accept() {
        if (vexmineplus$suggestions.isEmpty() || vexmineplus$tokenStart < 0) return false;
        String alias = vexmineplus$suggestions.get(vexmineplus$selected);
        String value = input.getValue();
        int cursor = Math.min(input.getCursor(), value.length());
        String before = value.substring(0, vexmineplus$tokenStart);
        String after = value.substring(cursor);
        String insert = ":" + alias + ":";
        input.setValue(before + insert + after);
        input.setCursor((before + insert).length());
        vexmineplus$suggestions = Collections.emptyList();
        vexmineplus$tokenStart = -1;
        vexmineplus$token = null;
        return true;
    }

    @Unique
    private boolean vexmineplus$handleKey(int key, boolean shiftDown) {
        if (vexmineplus$picker.handleKey(key, shiftDown, this::vexmineplus$insertEmoji)) return true;
        if (vexmineplus$suggestions.isEmpty()) return false;
        int n = vexmineplus$suggestions.size();
        return switch (key) {
            case InputConstants.KEY_UP -> {
                vexmineplus$selected = (vexmineplus$selected - 1 + n) % n;
                yield true;
            }
            case InputConstants.KEY_DOWN -> {
                vexmineplus$selected = (vexmineplus$selected + 1) % n;
                yield true;
            }
            case InputConstants.KEY_TAB, InputConstants.KEY_RETURN, InputConstants.KEY_NUMPADENTER -> vexmineplus$accept();
            case InputConstants.KEY_ESCAPE -> {
                vexmineplus$dismissedStart = vexmineplus$tokenStart;
                vexmineplus$suggestions = Collections.emptyList();
                vexmineplus$tokenStart = -1;
                vexmineplus$token = null;
                yield true;
            }
            default -> false;
        };
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void vexmineplus$renderEmoji(int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Font font = Minecraft.getInstance().font;
        if (input != null && EmojiRegistry.enabled()) {
            vexmineplus$layout();
            vexmineplus$picker.render(PickerGraphics.INSTANCE, font, mouseX, mouseY);
        }
        vexmineplus$refresh();
        if (vexmineplus$suggestions.isEmpty() || vexmineplus$picker.isOpen()) return;
        int x = input.x;
        int bottom = input.y - 2;
        int top = bottom - vexmineplus$suggestions.size() * VEXMINEPLUS_LINE_H;
        int width = 0;
        for (String a : vexmineplus$suggestions) width = Math.max(width, font.width(EmojiRegistry.suggestionText(a)));
        width += 6;
        GuiElement.fill(x, top, x + width, bottom, VEXMINEPLUS_CHAT_BACKGROUND);
        for (int i = 0; i < vexmineplus$suggestions.size(); i++) {
            int rowY = top + i * VEXMINEPLUS_LINE_H;
            if (i == vexmineplus$selected) GuiElement.fill(x, rowY, x + width, rowY + VEXMINEPLUS_LINE_H, 0x40FFFFFF);
            int color = i == vexmineplus$selected ? 0xFFFFFF00 : 0xFFAAAAAA;
            font.drawWithShadow(EmojiRegistry.suggestionText(vexmineplus$suggestions.get(i)), x + 3, rowY + 2, color);
        }
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$keyPressed(char chr, int key, CallbackInfo ci) {
        if (vexmineplus$handleKey(KeyCodes.fromLegacy(key).getValue(), Screen.hasShiftDown())
                || (chr >= ' ' && vexmineplus$picker.charTyped(chr))) {
            ci.cancel();
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$mouseClicked(int mouseX, int mouseY, int button, CallbackInfo ci) {
        if (input == null || !EmojiRegistry.enabled()) return;
        vexmineplus$layout();
        if (vexmineplus$picker.mouseClicked(mouseX, mouseY, KeyCodes.mouseFromLegacy(button), Screen.hasShiftDown(), this::vexmineplus$insertEmoji)) ci.cancel();
    }

    @Inject(method = "handleMouse", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$mouseScrolled(CallbackInfo ci) {
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0 || input == null || !EmojiRegistry.enabled()) return;
        int mouseX = Mouse.getEventX() * this.width / this.minecraft.width;
        int mouseY = this.height - Mouse.getEventY() * this.height / this.minecraft.height - 1;
        vexmineplus$layout();
        if (vexmineplus$picker.mouseScrolled(mouseX, mouseY, wheel)) ci.cancel();
    }

    @Unique
    private void vexmineplus$insertEmoji(String alias) {
        String value = input.getValue();
        int cursor = Math.min(input.getCursor(), value.length());
        String insert = ":" + alias + ":";
        input.setValue(value.substring(0, cursor) + insert + value.substring(cursor));
        input.setCursor(cursor + insert.length());
    }
}
*///?}
