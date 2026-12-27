package dev.lonean.vexmineplus.mixin.client;

//? if > 1.8.9 {
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.network.chat.Component;
import dev.lonean.vexmineplus.client.featured.FeaturedServerListAccess;
import dev.lonean.vexmineplus.client.featured.FeaturedServerModelsKt;
import dev.lonean.vexmineplus.client.featured.FeaturedServerRowRegistry;
import dev.lonean.vexmineplus.client.featured.FeaturedServers;
import dev.lonean.vexmineplus.client.featured.ServerFolders;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.ArrayList;
import java.util.Comparator;

@Mixin(JoinMultiplayerScreen.class)
public abstract class MixinJoinMultiplayerScreen extends Screen {
    @Unique
    private static final int BUTTON_ROW_WIDTH = 308;
    @Unique
    private static final int BUTTON_GAP = 4;
    @Unique
    private static final int VANILLA_BUTTON_WIDTH = 74;
    @Unique
    private static final int LABEL_PADDING = 8;
    @Unique
    private static final int SCREEN_MARGIN = 10;

    @Shadow
    protected ServerSelectionList serverSelectionList;
    @Shadow
    private Button editButton;
    //? if >= 26.3 {
    @Shadow
    private Button joinButton;
    //?} else {
    /*@Shadow private Button selectButton;
    *///?}
    @Shadow
    private Button deleteButton;

    @Unique
    private long vexmineplus$featuredRevision = Long.MIN_VALUE;
    @Unique
    private int vexmineplus$foldersRevision = Integer.MIN_VALUE;
    @Unique
    private @Nullable Button vexmineplus$sortButton;

    protected MixinJoinMultiplayerScreen(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void vexmineplus$initializeFeaturedServers(CallbackInfo ci) {
        FeaturedServers.warmUp();
        vexmineplus$refreshFeaturedServers();

        vexmineplus$sortButton = addRenderableWidget(Button.builder(Component.empty(), button -> {
            ServerFolders.cycleSort();
            vexmineplus$labelSortButton();
            vexmineplus$fitSortButton();
            vexmineplus$refreshFeaturedServers();
        }).build());
        vexmineplus$labelSortButton();
        vexmineplus$fitSortButton();
    }

    //? if >= 1.21.10 {
    @Inject(method = "repositionElements", at = @At("RETURN"))
    private void vexmineplus$refitSortButton(CallbackInfo ci) {
        vexmineplus$fitSortButton();
    }
    //?}

    @Inject(method = "tick", at = @At("RETURN"))
    private void vexmineplus$refreshFeaturedServersWhenChanged(CallbackInfo ci) {
        if (FeaturedServers.revision() != vexmineplus$featuredRevision || ServerFolders.revision() != vexmineplus$foldersRevision) {
            vexmineplus$refreshFeaturedServers();
            if (vexmineplus$sortButton != null) {
                vexmineplus$labelSortButton();
                vexmineplus$fitSortButton();
            }
        }
    }

    @Inject(method = "deleteCallback", at = @At("HEAD"))
    private void vexmineplus$demoteDeletedFeaturedServer(boolean result, CallbackInfo ci) {
        if (!result || serverSelectionList == null) return;
        if (serverSelectionList.getSelected() instanceof ServerSelectionList.OnlineServerEntry entry) {
            FeaturedServers.dismissMultiplayerByAddress(entry.getServerData().ip);
            if (FeaturedServerRowRegistry.get(entry) == null) vexmineplus$forgetFolder(entry);
        }
    }

    // server data and widgets are matched by identity
    @SuppressWarnings("ReferenceEquality")
    @Unique
    private void vexmineplus$forgetFolder(ServerSelectionList.OnlineServerEntry entry) {
        var data = entry.getServerData();
        var address = FeaturedServerModelsKt.normalizeServerAddress(data.ip);
        var servers = ((JoinMultiplayerScreen) (Object) this).getServers();
        for (int index = 0; index < servers.size(); index++) {
            var other = servers.get(index);
            if (other != data && FeaturedServerModelsKt.normalizeServerAddress(other.ip).equals(address)) return;
        }
        ServerFolders.forget(data.ip);
    }

    // server data and widgets are matched by identity
    @SuppressWarnings("ReferenceEquality")
    @Unique
    private void vexmineplus$fitSortButton() {
        if (vexmineplus$sortButton == null || editButton == null) return;
        var row = new ArrayList<AbstractWidget>();
        for (var child : children()) {
            if (child instanceof Button button && button != vexmineplus$sortButton && button.getY() == editButton.getY()) row.add(button);
        }
        if (row.isEmpty()) return;
        row.sort(Comparator.comparingInt(AbstractWidget::getX));
        row.add(row.size() - 1, vexmineplus$sortButton);

        int labelWidth = 0;
        for (var button : row) labelWidth = Math.max(labelWidth, this.font.width(button.getMessage()) + LABEL_PADDING);
        int gaps = BUTTON_GAP * (row.size() - 1);
        int width = Math.max((BUTTON_ROW_WIDTH - gaps) / row.size(), Math.min(labelWidth, VANILLA_BUTTON_WIDTH));
        width = Math.min(width, (this.width - 2 * SCREEN_MARGIN - gaps) / row.size());
        int x = this.width / 2 - (width * row.size() + gaps) / 2;
        for (var button : row) {
            button.setWidth(width);
            button.setPosition(x, editButton.getY());
            x += width + BUTTON_GAP;
        }
    }

    @Unique
    private void vexmineplus$labelSortButton() {
        var sortButton = vexmineplus$sortButton;
        if (sortButton == null) return;
        var mode = switch (ServerFolders.sort()) {
            case CUSTOM -> Component.translatable("vexmineplus.serverSort.custom");
            case A_Z -> Component.literal("A-Z");
            case Z_A -> Component.literal("Z-A");
        };
        sortButton.setMessage(Component.literal("\u21C5 ").append(mode));
        sortButton.setTooltip(Tooltip.create(Component.translatable("vexmineplus.serverSort", mode)));
    }

    @Inject(method = "onSelectedChange", at = @At("RETURN"))
    private void vexmineplus$disableRemoteRowEditing(CallbackInfo ci) {
        if (serverSelectionList == null) return;
        var row = FeaturedServerRowRegistry.get(serverSelectionList.getSelected());
        if (row == null) return;
        if (editButton != null) editButton.active = false;
        if (deleteButton != null) deleteButton.active = !row.header();
        //? if >= 26.3 {
        if (joinButton != null) joinButton.active = !row.header();
        //?} else {
        /*if (selectButton != null) selectButton.active = !row.header();
        *///?}
    }

    @Unique
    private void vexmineplus$refreshFeaturedServers() {
        vexmineplus$featuredRevision = FeaturedServers.revision();
        vexmineplus$foldersRevision = ServerFolders.revision();
        if (serverSelectionList != null) serverSelectionList.vexmineplus$rebuildFeaturedServers();
    }
}
//?} else {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.gui.widget.ServerListEntryWidget;
import net.minecraft.client.options.ServerList;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.resources.language.I18n;
import dev.lonean.vexmineplus.client.featured.FeaturedServerListAccess;
import dev.lonean.vexmineplus.client.featured.FeaturedServerModelsKt;
import dev.lonean.vexmineplus.client.featured.FeaturedServerRowRegistry;
import dev.lonean.vexmineplus.client.featured.FeaturedServers;
import dev.lonean.vexmineplus.client.featured.ServerFolders;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.lwjgl.input.Keyboard;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import org.polyfrost.lint.annotations.AllowInjector;

@Mixin(JoinMultiplayerScreen.class)
public abstract class MixinJoinMultiplayerScreen extends Screen {
    @Unique private static final int SORT_BUTTON_ID = 0x50505301;
    @Unique private static final int BUTTON_ROW_WIDTH = 308;
    @Unique private static final int BUTTON_GAP = 4;
    @Unique private static final int VANILLA_BUTTON_WIDTH = 74;
    @Unique private static final int LABEL_PADDING = 8;
    @Unique private static final int SCREEN_MARGIN = 10;

    @Shadow private ServerSelectionList serverList;
    @Shadow private ServerList servers;
    @Shadow private Button editButton;
    @Shadow private Button joinButton;
    @Shadow private Button deleteButton;
    @Shadow private boolean deleteServerConfirmationDialogOpen;

    @Shadow public abstract void moveToServer(int index);

    @Unique
    private long vexmineplus$featuredRevision = Long.MIN_VALUE;

    @Unique
    private int vexmineplus$foldersRevision = Integer.MIN_VALUE;

    @Unique
    private @Nullable Button vexmineplus$sortButton;

    @Inject(method = "init", at = @At("RETURN"))
    private void vexmineplus$initializeFeaturedServers(CallbackInfo ci) {
        FeaturedServers.warmUp();
        vexmineplus$refreshFeaturedServers();
    }

    @Inject(method = "addButtons", at = @At("RETURN"))
    private void vexmineplus$addSortButton(CallbackInfo ci) {
        if (editButton == null) return;
        vexmineplus$sortButton = new Button(SORT_BUTTON_ID, 0, editButton.y, VANILLA_BUTTON_WIDTH, 20, "");
        buttons.add(vexmineplus$sortButton);
        vexmineplus$labelSortButton();
        vexmineplus$fitSortButton();
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void vexmineplus$refreshFeaturedServersWhenChanged(CallbackInfo ci) {
        if (FeaturedServers.revision() != vexmineplus$featuredRevision || ServerFolders.revision() != vexmineplus$foldersRevision) {
            vexmineplus$refreshFeaturedServers();
            if (vexmineplus$sortButton != null) {
                vexmineplus$labelSortButton();
                vexmineplus$fitSortButton();
            }
        }
    }

    @Inject(method = "buttonClicked", at = @At("HEAD"), cancellable = true)
    // server data and widgets are matched by identity
    @SuppressWarnings("ReferenceEquality")
    private void vexmineplus$cycleSort(Button button, CallbackInfo ci) {
        if (button == null || button != vexmineplus$sortButton) return;
        ci.cancel();
        if (!button.active) return;
        ServerFolders.cycleSort();
        vexmineplus$labelSortButton();
        vexmineplus$fitSortButton();
        vexmineplus$refreshFeaturedServers();
    }

    @Unique
    private void vexmineplus$labelSortButton() {
        var sortButton = vexmineplus$sortButton;
        if (sortButton == null) return;
        String mode = switch (ServerFolders.sort()) {
            case CUSTOM -> I18n.get("vexmineplus.serverSort.custom");
            case A_Z -> "A-Z";
            case Z_A -> "Z-A";
        };
        sortButton.message = I18n.get("vexmineplus.serverSort", mode);
    }

    @Unique
    // server data and widgets are matched by identity
    @SuppressWarnings("ReferenceEquality")
    private void vexmineplus$fitSortButton() {
        if (vexmineplus$sortButton == null || editButton == null) return;
        var row = new ArrayList<Button>();
        for (var button : buttons) {
            if (button != vexmineplus$sortButton && button.y == editButton.y) row.add(button);
        }
        if (row.isEmpty()) return;
        row.sort(Comparator.comparingInt(button -> button.x));
        row.add(row.size() - 1, vexmineplus$sortButton);

        int labelWidth = 0;
        for (var button : row) labelWidth = Math.max(labelWidth, font.width(button.message) + LABEL_PADDING);
        int gaps = BUTTON_GAP * (row.size() - 1);
        int width = Math.max((BUTTON_ROW_WIDTH - gaps) / row.size(), Math.min(labelWidth, VANILLA_BUTTON_WIDTH));
        width = Math.min(width, (this.width - 2 * SCREEN_MARGIN - gaps) / row.size());
        int x = this.width / 2 - (width * row.size() + gaps) / 2;
        for (var button : row) {
            button.setWidth(width);
            button.x = x;
            button.y = editButton.y;
            x += width + BUTTON_GAP;
        }
    }

    @Inject(method = "confirmResult", at = @At("HEAD"))
    private void vexmineplus$demoteDeletedFeaturedServer(boolean result, int id, CallbackInfo ci) {
        if (!deleteServerConfirmationDialogOpen || !result) return;
        if (vexmineplus$selected() instanceof ServerListEntryWidget entry) {
            FeaturedServers.dismissMultiplayerByAddress(entry.fetchServer().ip);
            if (FeaturedServerRowRegistry.get(entry) == null) vexmineplus$forgetFolder(entry.fetchServer());
        }
    }

    @WrapOperation(
        method = "confirmResult",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/options/ServerList;remove(I)V")
    )
    private void vexmineplus$removeShownServer(ServerList list, int index, Operation<Void> original) {
        if (!(vexmineplus$selected() instanceof ServerListEntryWidget entry)) return;
        int stored = vexmineplus$storedIndex(entry.fetchServer());
        if (stored >= 0) original.call(list, stored);
    }

    @Unique
    // server data and widgets are matched by identity
    @SuppressWarnings("ReferenceEquality")
    private void vexmineplus$forgetFolder(ServerData data) {
        var address = FeaturedServerModelsKt.normalizeServerAddress(data.ip);
        for (int index = 0; index < servers.size(); index++) {
            var other = servers.get(index);
            if (other != data && FeaturedServerModelsKt.normalizeServerAddress(other.ip).equals(address)) return;
        }
        ServerFolders.forget(data.ip);
    }

    @Inject(method = "moveToServer", at = @At("RETURN"))
    private void vexmineplus$disableRemoteRowEditing(int index, CallbackInfo ci) {
        var selected = vexmineplus$selected();
        if (selected instanceof FeaturedServerRowRegistry.Header || selected instanceof FeaturedServerRowRegistry.FolderHeader) {
            joinButton.active = false;
            return;
        }
        if (FeaturedServerRowRegistry.get(selected) == null) return;
        editButton.active = false;
        deleteButton.active = false;
    }

    @AllowInjector.CancellableInject(reason = "Folders replace vanilla's list order, so vanilla's move rules never apply")
    @Inject(method = "canMoveUp", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$canMoveUpInFolder(ServerListEntryWidget entry, int index, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(vexmineplus$canMove(entry, -1));
    }

    @AllowInjector.CancellableInject(reason = "Folders replace vanilla's list order, so vanilla's move rules never apply")
    @Inject(method = "canMoveDown", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$canMoveDownInFolder(ServerListEntryWidget entry, int index, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(vexmineplus$canMove(entry, 1));
    }

    @AllowInjector.CancellableInject(reason = "Folders replace vanilla's list order, so vanilla's move rules never apply")
    @Inject(method = "moveUp", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$moveUpInFolder(ServerListEntryWidget entry, int index, boolean moveToTop, CallbackInfo ci) {
        ci.cancel();
        vexmineplus$move(entry, -1, moveToTop);
    }

    @AllowInjector.CancellableInject(reason = "Folders replace vanilla's list order, so vanilla's move rules never apply")
    @Inject(method = "moveDown", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$moveDownInFolder(ServerListEntryWidget entry, int index, boolean moveToBottom, CallbackInfo ci) {
        ci.cancel();
        vexmineplus$move(entry, 1, moveToBottom);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$moveWithKeys(char chr, int key, CallbackInfo ci) {
        if ((key != Keyboard.KEY_UP && key != Keyboard.KEY_DOWN) || !Screen.hasShiftDown()) return;
        if (serverList == null || serverList.getCurrentServerIndex() < 0) return;
        ci.cancel();
        if (!(vexmineplus$selected() instanceof ServerListEntryWidget entry)) return;
        int direction = key == Keyboard.KEY_UP ? -1 : 1;
        if (!vexmineplus$canMove(entry, direction)) return;
        vexmineplus$move(entry, direction, false);
        serverList.scroll(direction * serverList.getEntryHeight());
    }

    @Unique
    private boolean vexmineplus$canMove(ServerListEntryWidget entry, int direction) {
        if (FeaturedServerRowRegistry.get(entry) != null || ServerFolders.sort() != ServerFolders.Sort.CUSTOM) return false;
        var group = vexmineplus$folderGroup(entry.fetchServer());
        int position = vexmineplus$position(group, entry.fetchServer());
        int target = position + direction;
        return position >= 0 && target >= 0 && target < group.size();
    }

    @Unique
    private void vexmineplus$move(ServerListEntryWidget entry, int direction, boolean toEnd) {
        if (!vexmineplus$canMove(entry, direction)) return;
        var data = entry.fetchServer();
        var group = vexmineplus$folderGroup(data);
        int position = vexmineplus$position(group, data);
        int target = toEnd ? (direction < 0 ? 0 : group.size() - 1) : position + direction;
        servers.swap(group.get(position), group.get(target));
        serverList.setServers(servers);
        moveToServer(serverList.getCurrentServerIndex());
    }

    @Unique
    private List<Integer> vexmineplus$folderGroup(ServerData data) {
        var folder = ServerFolders.folderOf(data.ip);
        var group = new ArrayList<Integer>();
        for (int index = 0; index < servers.size(); index++) {
            if (Objects.equals(ServerFolders.folderOf(servers.get(index).ip), folder)) group.add(index);
        }
        return group;
    }

    @Unique
    // server data and widgets are matched by identity
    @SuppressWarnings("ReferenceEquality")
    private int vexmineplus$position(List<Integer> group, ServerData data) {
        for (int position = 0; position < group.size(); position++) {
            if (servers.get(group.get(position)) == data) return position;
        }
        return -1;
    }

    @Unique
    // server data and widgets are matched by identity
    @SuppressWarnings("ReferenceEquality")
    private int vexmineplus$storedIndex(ServerData data) {
        for (int index = 0; index < servers.size(); index++) {
            if (servers.get(index) == data) return index;
        }
        return -1;
    }

    @Unique
    private EntryListWidget.@Nullable Entry vexmineplus$selected() {
        if (serverList == null) return null;
        int index = serverList.getCurrentServerIndex();
        return index < 0 ? null : serverList.getEntry(index);
    }

    @Unique
    private void vexmineplus$refreshFeaturedServers() {
        vexmineplus$featuredRevision = FeaturedServers.revision();
        vexmineplus$foldersRevision = ServerFolders.revision();
        if (serverList != null) serverList.vexmineplus$rebuildFeaturedServers();
        if (serverList != null && joinButton != null) moveToServer(serverList.getCurrentServerIndex());
    }
}
*///?}
