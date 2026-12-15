package dev.lonean.vexmineplus.mixin.client;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import dev.lonean.vexmineplus.client.emoji.EmojiChatPicker;
import dev.lonean.vexmineplus.client.emoji.EmojiRegistry;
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
public abstract class MixinChatScreen {
    @Shadow protected EditBox input;
    @Shadow private CommandSuggestions commandSuggestions;

    @Unique private static final Pattern VEXMINEPLUS_TOKEN = Pattern.compile("(?<![A-Za-z0-9_:/.+\\-]):([a-z0-9_+\\-]{2,})$");
    @Unique private static final int VEXMINEPLUS_MAX = 10;
    @Unique private static final int VEXMINEPLUS_LINE_H = 12;
    @Unique private static final int VEXMINEPLUS_CHAT_BACKGROUND = 0x80000000;

    @Unique private final EmojiChatPicker vexmineplus$picker = new EmojiChatPicker();

    @Unique private List<String> vexmineplus$suggestions = Collections.emptyList();
    @Unique private int vexmineplus$selected = 0;
    @Unique private int vexmineplus$tokenStart = -1;
    @Unique private String vexmineplus$token = null;
    @Unique private int vexmineplus$dismissedStart = -1;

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
        Matcher m = VEXMINEPLUS_TOKEN.matcher(value.substring(0, cursor));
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
        List<String> found = EmojiRegistry.completions(prefix, VEXMINEPLUS_MAX);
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
        switch (key) {
            case InputConstants.KEY_UP:
                vexmineplus$selected = (vexmineplus$selected - 1 + n) % n;
                return true;
            case InputConstants.KEY_DOWN:
                vexmineplus$selected = (vexmineplus$selected + 1) % n;
                return true;
            case InputConstants.KEY_TAB:
            case InputConstants.KEY_RETURN:
            case InputConstants.KEY_NUMPADENTER:
                return vexmineplus$accept();
            case InputConstants.KEY_ESCAPE:
                vexmineplus$dismissedStart = vexmineplus$tokenStart;
                vexmineplus$suggestions = Collections.emptyList();
                vexmineplus$tokenStart = -1;
                vexmineplus$token = null;
                return true;
            default:
                return false;
        }
    }

    @Inject(
        //? if >= 26.4 {
        /*method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V",
        *///?} elif >= 26.1 {
        method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V",
        //?} else {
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
        int mouseX, int mouseY, float delta,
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
            /*vexmineplus$picker.render(graphics, font, graphics.mouseX(), graphics.mouseY());
            *///?} else
            vexmineplus$picker.render(graphics, font, mouseX, mouseY);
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
    public boolean charTyped(CharacterEvent event) {
        if (vexmineplus$picker.charTyped(event.codepoint())) return true;
        GuiEventListener focused = ((Screen) (Object) this).getFocused();
        return focused != null && focused.charTyped(event);
    }
    //?} else {
    /*public boolean charTyped(char codepoint, int modifiers) {
        if (vexmineplus$picker.charTyped(codepoint)) return true;
        GuiEventListener focused = ((Screen) (Object) this).getFocused();
        return focused != null && focused.charTyped(codepoint, modifiers);
    }
    *///?}

    @WrapMethod(
        //? if >= 1.21.10 {
        method = "keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z"
        //?} else {
        /*method = "keyPressed(III)Z"
        *///?}
    )
    //? if >= 1.21.10 {
    private boolean vexmineplus$keyPressed(KeyEvent event, Operation<Boolean> original) {
        return vexmineplus$handleKey(event.key(), event.hasShiftDown()) || original.call(event);
    }
    //?} else {
    /*private boolean vexmineplus$keyPressed(int key, int scan, int mods, Operation<Boolean> original) {
        return vexmineplus$handleKey(key, Screen.hasShiftDown()) || original.call(key, scan, mods);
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

    @WrapMethod(
        //? if >= 1.21.10 {
        method = "mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z"
        //?} else {
        /*method = "mouseClicked(DDI)Z"
        *///?}
    )
    //? if >= 1.21.10 {
    private boolean vexmineplus$mouseClicked(MouseButtonEvent event, boolean doubleClick, Operation<Boolean> original) {
        if (vexmineplus$emojiClicked(event.x(), event.y(), event.button(), event.hasShiftDown())) return true;
        return original.call(event, doubleClick);
    }
    //?} else {
    /*private boolean vexmineplus$mouseClicked(double mouseX, double mouseY, int button, Operation<Boolean> original) {
        if (vexmineplus$emojiClicked(mouseX, mouseY, button, Screen.hasShiftDown())) return true;
        return original.call(mouseX, mouseY, button);
    }
    *///?}

    @WrapMethod(method = "mouseScrolled(DDDD)Z")
    private boolean vexmineplus$mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY, Operation<Boolean> original) {
        if (vexmineplus$emojiScrolled(mouseX, mouseY, deltaY)) return true;
        return original.call(mouseX, mouseY, deltaX, deltaY);
    }
}
//?} else {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.screen.game.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.render.TextRenderer;
import org.lwjgl.input.Mouse;
import com.mojang.blaze3d.platform.InputConstants;
import org.polyfrost.oneconfig.internal.legacy.KeyCodes;
import dev.lonean.vexmineplus.client.emoji.EmojiChatPicker;
import dev.lonean.vexmineplus.client.emoji.EmojiRegistry;
import dev.lonean.vexmineplus.client.emoji.PickerGraphics;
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
public abstract class MixinChatScreen extends Screen {
    @Shadow protected TextFieldWidget chatField;

    @Unique private static final Pattern VEXMINEPLUS_TOKEN = Pattern.compile("(?<![A-Za-z0-9_:/.+\\-]):([a-z0-9_+\\-]{2,})$");
    @Unique private static final int VEXMINEPLUS_MAX = 10;
    @Unique private static final int VEXMINEPLUS_LINE_H = 12;
    @Unique private static final int VEXMINEPLUS_CHAT_BACKGROUND = 0x80000000;

    @Unique private final EmojiChatPicker vexmineplus$picker = new EmojiChatPicker();

    @Unique private List<String> vexmineplus$suggestions = Collections.emptyList();
    @Unique private int vexmineplus$selected = 0;
    @Unique private int vexmineplus$tokenStart = -1;
    @Unique private String vexmineplus$token = null;
    @Unique private int vexmineplus$dismissedStart = -1;

    @Unique
    private void vexmineplus$layout() {
        vexmineplus$picker.layout(chatField.x, chatField.y, chatField.getInnerWidth());
    }

    @Unique
    private void vexmineplus$refresh() {
        vexmineplus$suggestions = Collections.emptyList();
        vexmineplus$tokenStart = -1;
        if (chatField == null || !EmojiRegistry.enabled()) {
            vexmineplus$token = null;
            return;
        }
        String value = chatField.getText();
        int cursor = Math.min(chatField.getCursor(), value.length());
        Matcher m = VEXMINEPLUS_TOKEN.matcher(value.substring(0, cursor));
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
        List<String> found = EmojiRegistry.completions(prefix, VEXMINEPLUS_MAX);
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
        String value = chatField.getText();
        int cursor = Math.min(chatField.getCursor(), value.length());
        String before = value.substring(0, vexmineplus$tokenStart);
        String after = value.substring(cursor);
        String insert = ":" + alias + ":";
        chatField.setText(before + insert + after);
        chatField.setCursor((before + insert).length());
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
        switch (key) {
            case InputConstants.KEY_UP:
                vexmineplus$selected = (vexmineplus$selected - 1 + n) % n;
                return true;
            case InputConstants.KEY_DOWN:
                vexmineplus$selected = (vexmineplus$selected + 1) % n;
                return true;
            case InputConstants.KEY_TAB:
            case InputConstants.KEY_RETURN:
            case InputConstants.KEY_NUMPADENTER:
                return vexmineplus$accept();
            case InputConstants.KEY_ESCAPE:
                vexmineplus$dismissedStart = vexmineplus$tokenStart;
                vexmineplus$suggestions = Collections.emptyList();
                vexmineplus$tokenStart = -1;
                vexmineplus$token = null;
                return true;
            default:
                return false;
        }
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void vexmineplus$renderEmoji(int mouseX, int mouseY, float delta, CallbackInfo ci) {
        TextRenderer font = Minecraft.getInstance().textRenderer;
        if (chatField != null && EmojiRegistry.enabled()) {
            vexmineplus$layout();
            vexmineplus$picker.render(PickerGraphics.INSTANCE, font, mouseX, mouseY);
        }
        vexmineplus$refresh();
        if (vexmineplus$suggestions.isEmpty() || vexmineplus$picker.isOpen()) return;
        int x = chatField.x;
        int bottom = chatField.y - 2;
        int top = bottom - vexmineplus$suggestions.size() * VEXMINEPLUS_LINE_H;
        int width = 0;
        for (String a : vexmineplus$suggestions) width = Math.max(width, font.getWidth(EmojiRegistry.suggestionText(a)));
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
        if (vexmineplus$handleKey(KeyCodes.fromLegacy(key).getValue(), Screen.isShiftDown())
                || (chr >= ' ' && vexmineplus$picker.charTyped(chr))) {
            ci.cancel();
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$mouseClicked(int mouseX, int mouseY, int button, CallbackInfo ci) {
        if (chatField == null || !EmojiRegistry.enabled()) return;
        vexmineplus$layout();
        if (vexmineplus$picker.mouseClicked(mouseX, mouseY, KeyCodes.mouseFromLegacy(button), Screen.isShiftDown(), this::vexmineplus$insertEmoji)) ci.cancel();
    }

    @Inject(method = "handleMouse", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$mouseScrolled(CallbackInfo ci) {
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0 || chatField == null || !EmojiRegistry.enabled()) return;
        int mouseX = Mouse.getEventX() * this.width / this.minecraft.width;
        int mouseY = this.height - Mouse.getEventY() * this.height / this.minecraft.height - 1;
        vexmineplus$layout();
        if (vexmineplus$picker.mouseScrolled(mouseX, mouseY, wheel)) ci.cancel();
    }

    @Unique
    private void vexmineplus$insertEmoji(String alias) {
        String value = chatField.getText();
        int cursor = Math.min(chatField.getCursor(), value.length());
        String insert = ":" + alias + ":";
        chatField.setText(value.substring(0, cursor) + insert + value.substring(cursor));
        chatField.setCursor(cursor + insert.length());
    }
}
*///?}
