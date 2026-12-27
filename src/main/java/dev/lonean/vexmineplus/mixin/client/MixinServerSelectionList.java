package dev.lonean.vexmineplus.mixin.client;

//? if > 1.8.9 {
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.client.multiplayer.ServerData;
import dev.lonean.vexmineplus.client.featured.FeaturedServer;
import dev.lonean.vexmineplus.client.featured.FeaturedServerListAccess;
import dev.lonean.vexmineplus.client.featured.FeaturedServerModelsKt;
import dev.lonean.vexmineplus.client.featured.FeaturedServerRowRegistry;
import dev.lonean.vexmineplus.client.featured.FeaturedServers;
import dev.lonean.vexmineplus.client.featured.ServerFolders;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList.OnlineServerEntry;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Objects;

@Mixin(ServerSelectionList.class)
public abstract class MixinServerSelectionList implements FeaturedServerListAccess {
    //? if >= 1.21.10 {
    @Unique
    private static final int VEXMINEPLUS$SPONSORED_HEADER_HEIGHT = 18;
    //?}

    @Shadow
    @Final
    private JoinMultiplayerScreen screen;
    @Shadow
    @Final
    private List<ServerSelectionList.OnlineServerEntry> onlineServers;
    @Shadow
    @Final
    private ServerSelectionList.Entry lanHeader;
    @Shadow
    @Final
    private List<ServerSelectionList.NetworkServerEntry> networkServers;

    @Inject(method = "refreshEntries", at = @At("HEAD"))
    private void vexmineplus$releaseFeaturedEntries(CallbackInfo ci) {
        FeaturedServerRowRegistry.release((ServerSelectionList) (Object) this);
    }

    @Inject(method = "refreshEntries", at = @At("RETURN"))
    private void vexmineplus$appendFeaturedEntries(CallbackInfo ci) {
        vexmineplus$rebuildFeaturedServers();
    }

    @Override
    public void vexmineplus$saveFeaturedServer(FeaturedServerRowRegistry.Row row, int moveDirection) {
        var servers = screen.getServers();
        var address = FeaturedServerModelsKt.normalizeServerAddress(row.data().ip);
        boolean alreadySaved = false;
        for (int index = 0; index < servers.size(); index++) {
            if (FeaturedServerModelsKt.normalizeServerAddress(servers.get(index).ip).equals(address)) {
                alreadySaved = true;
                break;
            }
        }

        if (!alreadySaved) {
            int previousSize = servers.size();
            servers.add(row.data(), false);
            int targetIndex = row.promoted() ? 0 : previousSize;
            if (moveDirection > 0 && targetIndex < previousSize) targetIndex++;
            if (moveDirection < 0 && targetIndex > 0) targetIndex--;
            for (int index = previousSize; index > targetIndex; index--) {
                servers.swap(index, index - 1);
            }
            servers.save();
        }

        var self = (ServerSelectionList) (Object) this;
        self.updateOnlineServers(servers);
        for (var entry : onlineServers) {
            if (FeaturedServerModelsKt.normalizeServerAddress(entry.getServerData().ip).equals(address)) {
                self.setSelected(entry);
                break;
            }
        }
    }

    // server data is matched by identity
    @SuppressWarnings("ReferenceEquality")
    @Override
    public void vexmineplus$moveSavedRow(ServerSelectionList.OnlineServerEntry moved, ServerData neighbor) {
        var self = (ServerSelectionList) (Object) this;
        var servers = screen.getServers();
        var position = new IdentityHashMap<ServerData, Integer>();
        for (int index = 0; index < servers.size(); index++) position.put(servers.get(index), index);
        onlineServers.sort(Comparator.comparingInt(entry -> position.getOrDefault(entry.getServerData(), Integer.MAX_VALUE)));

        //? if >= 1.21.10 {
        var children = vexmineplus$mutableChildren();
        int from = children.indexOf(moved);
        int to = -1;
        for (int index = 0; index < children.size(); index++) {
            if (children.get(index) instanceof ServerSelectionList.OnlineServerEntry entry
                    && entry.getServerData() == neighbor
                    && FeaturedServerRowRegistry.get(entry) == null) {
                to = index;
                break;
            }
        }
        if (from >= 0 && to >= 0) {
            self.swap(from, to);
            self.setSelected(moved);
            return;
        }
        //?}
        vexmineplus$rebuildFeaturedServers();
        if (vexmineplus$mutableChildren().contains(moved)) self.setSelected(moved);
    }

    @Override
    public void vexmineplus$rebuildFeaturedServers() {
        var self = (ServerSelectionList) (Object) this;
        var selectedRow = FeaturedServerRowRegistry.get(self.getSelected());
        boolean keepHeader = selectedRow != null && selectedRow.header();
        String keepFolder = selectedRow != null ? selectedRow.folder() : null;
        if (selectedRow != null) self.setSelected(null);
        FeaturedServerRowRegistry.release(self);

        long now = System.currentTimeMillis();
        var snapshot = FeaturedServers.snapshot();
        var promoted = snapshot.featuredServers(now);
        var sponsored = snapshot.sponsoredServers(now);
        var savedByAddress = new HashMap<String, ServerData>();
        for (var entry : onlineServers) {
            savedByAddress.putIfAbsent(
                    FeaturedServerModelsKt.normalizeServerAddress(entry.getServerData().ip),
                    entry.getServerData()
            );
        }
        vexmineplus$mutableChildren().clear();
        for (var server : promoted) {
            if (!savedByAddress.containsKey(FeaturedServerModelsKt.normalizeServerAddress(server.getAddress()))) {
                vexmineplus$addRemote(server, true);
            }
        }
        var groups = new ArrayList<>(ServerFolders.layout(
                onlineServers,
                entry -> entry.getServerData().ip,
                entry -> entry.getServerData().name
        ));
        groups.sort(Comparator.comparingInt(group -> group.folder == null ? 0 : 1));
        for (var group : groups) {
            if (group.folder != null) vexmineplus$addFolderHeader(group.folder);
            if (group.folder == null || !ServerFolders.isCollapsed(group.folder)) {
                for (var entry : group.items) vexmineplus$add(entry);
            }
        }
        vexmineplus$add(lanHeader);
        for (var entry : networkServers) vexmineplus$add(entry);

        boolean hasUnsavedSponsored = sponsored.stream().anyMatch(server -> !savedByAddress.containsKey(FeaturedServerModelsKt.normalizeServerAddress(server.getAddress()))
        );
        if (hasUnsavedSponsored) {
            vexmineplus$addHeader();
            if (!ServerFolders.isSponsoredCollapsed()) for (var server : sponsored) {
                if (!savedByAddress.containsKey(FeaturedServerModelsKt.normalizeServerAddress(server.getAddress()))) {
                    vexmineplus$addRemote(server, false);
                }
            }
        }
        if (self.getSelected() != null && !vexmineplus$mutableChildren().contains(self.getSelected())) self.setSelected(null);
        // Header rows are recreated on every rebuild; reselect the replacement so keyboard navigation continues from it.
        if (keepHeader) {
            for (var entry : vexmineplus$mutableChildren()) {
                var row = FeaturedServerRowRegistry.get(entry);
                if (row != null && row.header() && Objects.equals(row.folder(), keepFolder)) {
                    self.setSelected(entry);
                    break;
                }
            }
        }
    }

    @Unique
    private void vexmineplus$addRemote(FeaturedServer server, boolean promoted) {
        var data = new ServerData(server.getName(), server.getAddress(), ServerData.Type.OTHER);
        var self = (ServerSelectionList) (Object) this;
        var entry = self.new OnlineServerEntry(screen, data);
        FeaturedServerRowRegistry.register(entry, self, screen, data, server, promoted, false);
        vexmineplus$add(entry);
    }

    @Unique
    private void vexmineplus$addFolderHeader(String folder) {
        var data = new ServerData(folder, "0.0.0.0", ServerData.Type.OTHER);
        var self = (ServerSelectionList) (Object) this;
        var entry = self.new OnlineServerEntry(screen, data);
        FeaturedServerRowRegistry.registerFolder(entry, self, screen, data, folder);
        vexmineplus$add(entry, true);
    }

    @Unique
    private void vexmineplus$addHeader() {
        var data = new ServerData("Sponsored", "0.0.0.0", ServerData.Type.OTHER);
        var self = (ServerSelectionList) (Object) this;
        var entry = self.new OnlineServerEntry(screen, data);
        FeaturedServerRowRegistry.register(entry, self, screen, data, null, false, true);
        vexmineplus$add(entry, true);
    }

    @Unique
    private void vexmineplus$add(ServerSelectionList.Entry entry) {
        vexmineplus$add(entry, false);
    }

    @Unique
    //? if < 1.21.10 {
    /*// entries size themselves before 1.21.10, so only later versions read the header flag
    @SuppressWarnings("UnusedVariable")
    *///?}
    private void vexmineplus$add(ServerSelectionList.Entry entry, boolean sponsoredHeader) {
        //? if >= 1.21.10 {
        var self = (ServerSelectionList) (Object) this;
        entry.setX(self.getRowLeft());
        entry.setWidth(self.getRowWidth());
        entry.setY(self.getNextY());
        entry.setHeight(
                sponsoredHeader
                        ? VEXMINEPLUS$SPONSORED_HEADER_HEIGHT
                        : self.defaultEntryHeight
        );
        //?}
        vexmineplus$mutableChildren().add(entry);
    }

    // children only holds this list's entries, so the cast only narrows the wildcard
    @SuppressWarnings("unchecked")
    @Unique
    private List<ServerSelectionList.Entry> vexmineplus$mutableChildren() {
        return (List<ServerSelectionList.Entry>) (List<?>) ((AbstractSelectionList<?>) (Object) this).children;
    }
}
//?} else {
/*import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.gui.widget.LanServerEntry;
import net.minecraft.client.gui.widget.ServerListEntryWidget;
import net.minecraft.client.options.ServerList;
import net.minecraft.client.multiplayer.ServerData;
import dev.lonean.vexmineplus.client.featured.FeaturedServer;
import dev.lonean.vexmineplus.client.featured.FeaturedServerListAccess;
import dev.lonean.vexmineplus.client.featured.FeaturedServerModelsKt;
import dev.lonean.vexmineplus.client.featured.FeaturedServerRowRegistry;
import dev.lonean.vexmineplus.client.featured.FeaturedServers;
import dev.lonean.vexmineplus.client.featured.ServerFolders;
import org.spongepowered.asm.mixin.Final;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import org.polyfrost.lint.annotations.AllowInjector;

@Mixin(ServerSelectionList.class)
public abstract class MixinServerSelectionList implements FeaturedServerListAccess {
    @Shadow @Final private JoinMultiplayerScreen parent;
    @Shadow @Final private List<ServerListEntryWidget> servers;
    @Shadow @Final private List<LanServerEntry> lanServers;
    @Shadow @Final private EntryListWidget.Entry scanningWidget;
    @Shadow private int currentServerIndex;

    @Unique
    private final List<EntryListWidget.Entry> vexmineplus$display = new ArrayList<>();

    @Unique
    private final List<EntryListWidget.Entry> vexmineplus$featured = new ArrayList<>();

    @Unique
    private final List<String> vexmineplus$folders = new ArrayList<>();

    @Unique
    private @Nullable Object vexmineplus$keptSelection;

    @Unique
    private boolean vexmineplus$keeping;

    @Inject(method = "setServers", at = @At("HEAD"))
    private void vexmineplus$rememberSelection(ServerList list, CallbackInfo ci) {
        vexmineplus$keptSelection = vexmineplus$keyOf(currentServerIndex);
        vexmineplus$keeping = true;
    }

    @Inject(method = "setServers", at = @At("RETURN"))
    private void vexmineplus$appendFeaturedEntries(ServerList list, CallbackInfo ci) {
        vexmineplus$rebuildFeaturedServers();
    }

    @AllowInjector.CancellableInject(reason = "Featured rows replace vanilla's entry list, so vanilla's lookup never applies")
    @Inject(method = "size", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$countEntries(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(vexmineplus$count());
    }

    @AllowInjector.CancellableInject(reason = "Featured rows replace vanilla's entry list, so vanilla's lookup never applies")
    @Inject(method = "getEntry", at = @At("HEAD"), cancellable = true)
    private void vexmineplus$displayEntry(int index, CallbackInfoReturnable<EntryListWidget.Entry> cir) {
        cir.setReturnValue(vexmineplus$entryAt(index));
    }

    @Unique
    private int vexmineplus$count() {
        return vexmineplus$display.size() + 1 + lanServers.size() + vexmineplus$featured.size();
    }

    @Unique
    private EntryListWidget.@Nullable Entry vexmineplus$entryAt(int index) {
        if (index < 0) return null;
        if (index < vexmineplus$display.size()) return vexmineplus$display.get(index);
        index -= vexmineplus$display.size();
        if (index == 0) return scanningWidget;
        index--;
        if (index < lanServers.size()) return lanServers.get(index);
        index -= lanServers.size();
        return index < vexmineplus$featured.size() ? vexmineplus$featured.get(index) : null;
    }

    @Unique
    private @Nullable Object vexmineplus$keyOf(int index) {
        var entry = vexmineplus$entryAt(index);
        if (entry == null) return null;
        if (entry instanceof FeaturedServerRowRegistry.FolderHeader header) return "folder:" + header.folder();
        if (entry instanceof ServerListEntryWidget widget) {
            var row = FeaturedServerRowRegistry.get(widget);
            if (row == null) return widget.fetchServer();
            return (row.promoted() ? "promoted:" : "sponsored:") + FeaturedServerModelsKt.normalizeServerAddress(row.data().ip);
        }
        return index - vexmineplus$display.size();
    }

    @Unique
    private int vexmineplus$indexOf(@Nullable Object key) {
        if (key == null) return -1;
        int count = vexmineplus$count();
        for (int index = 0; index < count; index++) {
            if (Objects.equals(key, vexmineplus$keyOf(index))) return index;
        }
        return -1;
    }

    @Override
    public List<String> vexmineplus$folders() {
        return vexmineplus$folders;
    }

    @Override
    public void vexmineplus$rebuildFeaturedServers() {
        var self = (ServerSelectionList) (Object) this;
        Object selection = vexmineplus$keeping ? vexmineplus$keptSelection : vexmineplus$keyOf(currentServerIndex);
        vexmineplus$keeping = false;
        vexmineplus$keptSelection = null;
        FeaturedServerRowRegistry.release(self);
        vexmineplus$display.clear();
        vexmineplus$featured.clear();
        vexmineplus$folders.clear();

        var groups = ServerFolders.layout(servers, entry -> entry.fetchServer().ip, entry -> Objects.toString(entry.fetchServer().name, ""));
        for (var group : groups) {
            if (group.folder != null) {
                vexmineplus$folders.add(group.folder);
                vexmineplus$display.add(new FeaturedServerRowRegistry.FolderHeader(self, parent, group.folder));
            }
            if (group.folder == null || !ServerFolders.isCollapsed(group.folder)) vexmineplus$display.addAll(group.items);
        }

        long now = System.currentTimeMillis();
        var snapshot = FeaturedServers.snapshot();
        var saved = new HashSet<String>();
        for (var entry : servers) saved.add(FeaturedServerModelsKt.normalizeServerAddress(entry.fetchServer().ip));

        for (var server : snapshot.featuredServers(now)) {
            if (!saved.contains(FeaturedServerModelsKt.normalizeServerAddress(server.getAddress()))) {
                vexmineplus$addRemote(server, true);
            }
        }
        boolean headerAdded = false;
        for (var server : snapshot.sponsoredServers(now)) {
            if (saved.contains(FeaturedServerModelsKt.normalizeServerAddress(server.getAddress()))) continue;
            if (!headerAdded) {
                vexmineplus$featured.add(new FeaturedServerRowRegistry.Header(self));
                headerAdded = true;
            }
            if (!ServerFolders.isSponsoredCollapsed()) vexmineplus$addRemote(server, false);
        }
        self.setCurrentServerIndex(vexmineplus$indexOf(selection));
    }

    @Unique
    private void vexmineplus$addRemote(FeaturedServer server, boolean promoted) {
        var data = new ServerData(server.getName(), server.getAddress(), false);
        var entry = new ServerListEntryWidget(parent, data);
        FeaturedServerRowRegistry.register(entry, (ServerSelectionList) (Object) this, parent, data, server, promoted);
        vexmineplus$featured.add(entry);
    }

    @Override
    public void vexmineplus$saveFeaturedServer(FeaturedServerRowRegistry.Row row) {
        ServerList list = parent.getServerList();
        var address = FeaturedServerModelsKt.normalizeServerAddress(row.data().ip);
        int index = -1;
        for (int i = 0; i < list.size(); i++) {
            if (FeaturedServerModelsKt.normalizeServerAddress(list.get(i).ip).equals(address)) {
                index = i;
                break;
            }
        }
        if (index < 0) {
            list.add(new ServerData(row.data().name, row.data().ip, false));
            index = list.size() - 1;
            if (row.promoted()) {
                for (int i = index; i > 0; i--) list.swap(i, i - 1);
                index = 0;
            }
            list.save();
        }
        ((ServerSelectionList) (Object) this).setServers(list);
        var data = list.get(index);
        int shown = vexmineplus$indexOf(data);
        var folder = ServerFolders.folderOf(data.ip);
        if (shown < 0 && folder != null && ServerFolders.isCollapsed(folder)) {
            ServerFolders.toggle(folder);
            vexmineplus$rebuildFeaturedServers();
            shown = vexmineplus$indexOf(data);
        }
        parent.moveToServer(shown);
    }
}
*///?}
