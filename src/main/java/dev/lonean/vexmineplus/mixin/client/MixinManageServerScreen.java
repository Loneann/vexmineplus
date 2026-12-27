package dev.lonean.vexmineplus.mixin.client;

//? if > 1.8.9 {
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;
import dev.lonean.vexmineplus.client.featured.FeaturedServerModelsKt;
import dev.lonean.vexmineplus.client.featured.ServerFolders;
import org.spongepowered.asm.mixin.Final;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.Objects;

//? if >= 1.21.10 {
import net.minecraft.client.gui.screens.ManageServerScreen;
//?} else {
/*import net.minecraft.client.gui.screens.EditServerScreen;
*///?}

//? if >= 1.21.10 {
@Mixin(ManageServerScreen.class)
//?} else {
/*@Mixin(EditServerScreen.class)
*///?}
public abstract class MixinManageServerScreen extends Screen {
    @Unique
    private static final int ROW_HEIGHT = 24;
    @Unique
    private static final int BOX_WIDTH = 176;
    @Unique
    private static final int PICK_SIZE = 20;
    @Unique
    private static final int MAX_FOLDER_LENGTH = 32;

    @Shadow
    @Final
    private ServerData serverData;
    @Shadow
    private EditBox ipEdit;
    @Shadow
    private EditBox nameEdit;
    @Unique
    private @Nullable String vexmineplus$folder;

    protected MixinManageServerScreen(Component title) {
        super(title);
    }

    // widgets are matched by identity
    @SuppressWarnings("ReferenceEquality")
    @Inject(method = "init", at = @At("TAIL"))
    private void vexmineplus$addFolderBox(CallbackInfo ci) {
        int top = this.height / 4 + 72;
        for (var child : children()) {
            if (child instanceof AbstractWidget widget && widget != nameEdit && widget != ipEdit && widget.getY() >= top) {
                widget.setY(widget.getY() + ROW_HEIGHT);
            }
        }

        if (vexmineplus$folder == null) vexmineplus$folder = Objects.requireNonNullElse(ServerFolders.folderOf(serverData.ip), "");
        var box = new EditBox(this.font, this.width / 2 - 100, top, BOX_WIDTH, 20, Component.translatable("vexmineplus.serverFolder"));
        box.setMaxLength(MAX_FOLDER_LENGTH);
        box.setValue(vexmineplus$folder);
        box.setHint(Component.translatable("vexmineplus.serverFolder.hint"));
        box.setTooltip(Tooltip.create(Component.translatable("vexmineplus.serverFolder")));
        box.setResponder(value -> vexmineplus$folder = value);
        addRenderableWidget(box);

        var pick = Button.builder(Component.literal("\u25BC"), button -> box.setValue(vexmineplus$nextFolder(box.getValue())))
                .bounds(this.width / 2 + 100 - PICK_SIZE, top, PICK_SIZE, PICK_SIZE)
                .build();
        pick.setTooltip(Tooltip.create(Component.translatable("vexmineplus.serverFolder.pick")));
        pick.active = !ServerFolders.names().isEmpty();
        addRenderableWidget(pick);
    }

    @Unique
    private static String vexmineplus$nextFolder(String current) {
        var names = ServerFolders.names();
        var trimmed = current.trim();
        int index = -1;
        for (int i = 0; i < names.size(); i++) {
            if (names.get(i).equalsIgnoreCase(trimmed)) {
                index = i;
                break;
            }
        }
        return index + 1 < names.size() ? names.get(index + 1) : "";
    }

    @Inject(method = "onAdd", at = @At("HEAD"))
    private void vexmineplus$saveFolder(CallbackInfo ci) {
        if (vexmineplus$folder == null) return;
        var previous = serverData.ip;
        var address = ipEdit.getValue();
        if (previous != null && !previous.isBlank()
                && !FeaturedServerModelsKt.normalizeServerAddress(previous).equals(FeaturedServerModelsKt.normalizeServerAddress(address))) {
            ServerFolders.forget(previous);
        }
        ServerFolders.setFolder(address, vexmineplus$folder);
    }
}
//?} else {
/*import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screen.menu.multiplayer.AddServerScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.resources.language.I18n;
import dev.lonean.vexmineplus.client.featured.FeaturedServerModelsKt;
import dev.lonean.vexmineplus.client.featured.FeaturedServerVanillaRenderer;
import dev.lonean.vexmineplus.client.featured.ServerFolders;
import org.spongepowered.asm.mixin.Final;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.lwjgl.input.Keyboard;
import java.util.Objects;

@Mixin(AddServerScreen.class)
public abstract class MixinManageServerScreen extends Screen {
    @Unique private static final int ROW_HEIGHT = 24;
    @Unique private static final int BOX_WIDTH = 176;
    @Unique private static final int PICK_SIZE = 20;
    @Unique private static final int MAX_FOLDER_LENGTH = 32;
    @Unique private static final int PICK_BUTTON_ID = 0x50505302;
    @Unique private static final int HINT_COLOR = 0x707070;

    @Shadow @Final private ServerData server;
    @Shadow private EditBox addressField;
    @Shadow private EditBox serverNameField;

    @Unique private @Nullable EditBox vexmineplus$folderField;
    @Unique private @Nullable Button vexmineplus$pickButton;
    @Unique private @Nullable String vexmineplus$folder;

    @Inject(method = "init", at = @At("RETURN"))
    private void vexmineplus$addFolderBox(CallbackInfo ci) {
        int top = this.height / 4 + 72;
        for (var button : buttons) {
            if (button.y >= top) button.y += ROW_HEIGHT;
        }

        if (vexmineplus$folderField != null) vexmineplus$folder = vexmineplus$folderField.getValue();
        if (vexmineplus$folder == null) vexmineplus$folder = Objects.requireNonNullElse(ServerFolders.folderOf(server.ip), "");
        vexmineplus$folderField = new EditBox(2, font, this.width / 2 - 100, top, BOX_WIDTH, 20);
        vexmineplus$folderField.setMaxLength(MAX_FOLDER_LENGTH);
        vexmineplus$folderField.setValue(vexmineplus$folder);

        vexmineplus$pickButton = new Button(PICK_BUTTON_ID, this.width / 2 + 100 - PICK_SIZE, top, PICK_SIZE, PICK_SIZE, "");
        vexmineplus$pickButton.active = !ServerFolders.names().isEmpty();
        buttons.add(vexmineplus$pickButton);
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void vexmineplus$tickFolderBox(CallbackInfo ci) {
        if (vexmineplus$folderField != null) vexmineplus$folderField.tick();
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$typeFolder(char chr, int key, CallbackInfo ci) {
        if (vexmineplus$folderField == null) return;
        if (key == Keyboard.KEY_TAB) {
            boolean name = serverNameField.isFocused();
            boolean address = addressField.isFocused();
            boolean folder = vexmineplus$folderField.isFocused();
            serverNameField.setFocused(folder || (!name && !address));
            addressField.setFocused(name);
            vexmineplus$folderField.setFocused(address);
            ci.cancel();
            return;
        }
        vexmineplus$folderField.keyPressed(chr, key);
    }

    @Inject(method = "mouseClicked", at = @At("RETURN"))
    private void vexmineplus$clickFolderBox(int mouseX, int mouseY, int button, CallbackInfo ci) {
        if (vexmineplus$folderField != null) vexmineplus$folderField.mouseClicked(mouseX, mouseY, button);
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void vexmineplus$renderFolderBox(int mouseX, int mouseY, float tickDelta, CallbackInfo ci) {
        if (vexmineplus$folderField == null) return;
        vexmineplus$folderField.render();
        if (vexmineplus$folderField.getValue().isEmpty() && !vexmineplus$folderField.isFocused()) {
            font.drawWithShadow(
                I18n.get("vexmineplus.serverFolder.hint"),
                vexmineplus$folderField.x + 4,
                vexmineplus$folderField.y + 6,
                HINT_COLOR
            );
        }
        var pick = vexmineplus$pickButton;
        if (pick == null) return;
        FeaturedServerVanillaRenderer.triangleDown(pick.x + 7, pick.y + 8, pick.active ? 0xFFFFFFFF : 0xFFA0A0A0);
        if (pick.isHovered()) renderTooltip(I18n.get("vexmineplus.serverFolder.pick"), mouseX, mouseY);
    }

    @Inject(method = "buttonClicked", at = @At("HEAD"), cancellable = true)
    // buttons are matched by identity
    @SuppressWarnings("ReferenceEquality")
    private void vexmineplus$handleFolderButtons(Button button, CallbackInfo ci) {
        if (button == null || !button.active || vexmineplus$folderField == null) return;
        if (button == vexmineplus$pickButton) {
            vexmineplus$folderField.setValue(vexmineplus$nextFolder(vexmineplus$folderField.getValue()));
            ci.cancel();
            return;
        }
        if (button.id != 0) return;
        var previous = server.ip;
        var address = addressField.getValue();
        if (previous != null && !previous.isBlank()
            && !FeaturedServerModelsKt.normalizeServerAddress(previous).equals(FeaturedServerModelsKt.normalizeServerAddress(address))) {
            ServerFolders.forget(previous);
        }
        ServerFolders.setFolder(address, vexmineplus$folderField.getValue());
    }

    @Unique
    private static String vexmineplus$nextFolder(String current) {
        var names = ServerFolders.names();
        var trimmed = current.trim();
        int index = -1;
        for (int i = 0; i < names.size(); i++) {
            if (names.get(i).equalsIgnoreCase(trimmed)) {
                index = i;
                break;
            }
        }
        return index + 1 < names.size() ? names.get(index + 1) : "";
    }
}
*///?}
