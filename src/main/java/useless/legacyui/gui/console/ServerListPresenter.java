package useless.legacyui.gui.console;

import net.minecraft.client.gui.server.ServerEntry;
import net.minecraft.client.gui.server.ServerManager;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;

import useless.legacyui.gui.elements.options.LegacyHeaderEntry;
import useless.legacyui.gui.elements.options.LegacyListItemEntry;
import useless.legacyui.gui.elements.options.LegacyOptionEntry;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Turns the game's server list into the rows the Play Game screen shows on its Join tab: the
 * add-server and direct-connect rows, then the favourites, history and LAN sections with their
 * motd/ping text. Row actions are passed in by the screen; the server screen and its manager stay
 * owned by the screen, reached here through the manager supplier.
 */
final class ServerListPresenter {
    /** The options row action: opening a server's dialog needs to know its section. */
    interface OptionsAction {
        void open(ServerEntry server, boolean favorite, boolean history);
    }

    private final Supplier<ServerManager> serverManager;

    ServerListPresenter(Supplier<ServerManager> serverManager) {
        this.serverManager = serverManager;
    }

    List<LegacyOptionEntry> buildServerEntries(
            Consumer<ServerEntry> joinServer,
            OptionsAction openServerOptions,
            Consumer<ServerEntry> openServerEditor,
            Runnable openDirectConnect) {
        ServerManager manager = this.serverManager.get();
        List<LegacyOptionEntry> entries = new ArrayList<>();
        entries.add(
                new LegacyListItemEntry(
                                () -> translate("gui.select_server.button.add_server"),
                                () -> translate("legacyui.menu.add_server.desc"),
                                null)
                        .withIcon(new ItemStack(Items.SIGN))
                        .onActivate(() -> openServerEditor.accept(null)));
        entries.add(
                new LegacyListItemEntry(
                                () -> translate("legacyui.menu.direct_connect"),
                                () -> translate("legacyui.menu.direct_connect.desc"),
                                null)
                        .withIcon(new ItemStack(Items.TOOL_COMPASS))
                        .onActivate(openDirectConnect));
        this.addServerSection(
                entries,
                translate("gui.select_server.page.favorites.title"),
                this.copyOf(manager.getFavorites()),
                true,
                false,
                joinServer,
                openServerOptions);
        this.addServerSection(
                entries,
                translate("gui.select_server.page.history.title"),
                this.copyOf(manager.getHistory()),
                false,
                true,
                joinServer,
                openServerOptions);
        this.addServerSection(
                entries,
                translate("gui.select_server.page.lan.title"),
                this.copyOf(manager.getLan()),
                false,
                false,
                joinServer,
                openServerOptions);
        return entries;
    }

    private void addServerSection(
            List<LegacyOptionEntry> entries,
            String title,
            List<ServerEntry> servers,
            boolean favorite,
            boolean history,
            Consumer<ServerEntry> joinServer,
            OptionsAction openServerOptions) {
        if (!servers.isEmpty()) {
            entries.add(new LegacyHeaderEntry(title).lightText());

            for (ServerEntry server : servers) {
                entries.add(
                        new LegacyListItemEntry(
                                        () -> server.getName(server.address),
                                        () -> this.serverLine1(server),
                                        () -> this.serverLine2(server))
                                .withIcon(new ItemStack(Blocks.GRASS))
                                .onActivate(() -> joinServer.accept(server))
                                .onSecondary(
                                        () -> openServerOptions.open(server, favorite, history)));
            }
        }
    }

    private List<ServerEntry> copyOf(Collection<ServerEntry> servers) {
        ServerManager manager = this.serverManager.get();
        manager.idToEntryLock.lock();

        ArrayList<ServerEntry> copy;
        try {
            copy = new ArrayList<>(servers);
        } finally {
            manager.idToEntryLock.unlock();
        }

        return copy;
    }

    int serverCount() {
        ServerManager manager = this.serverManager.get();
        return this.copyOf(manager.getFavorites()).size()
                + this.copyOf(manager.getHistory()).size()
                + this.copyOf(manager.getLan()).size();
    }

    private String serverLine1(ServerEntry server) {
        if (server.motd != null && !server.motd.isEmpty()) {
            return server.motd;
        } else {
            return server.showIp ? server.address : "";
        }
    }

    private String serverLine2(ServerEntry server) {
        if (!server.isUp) {
            return translate("legacyui.menu.server_pinging");
        } else {
            StringBuilder status = new StringBuilder();
            status.append(server.playerCount)
                    .append("/")
                    .append(server.playerCap)
                    .append(" | ")
                    .append(server.ping)
                    .append(" ms");
            if (server.version != null) {
                status.append(" | ").append(server.version);
            }

            if (server.showIp) {
                status.append(" | ").append(server.address);
            }

            return status.toString();
        }
    }

    private static String translate(String key) {
        return GuiConsolePanelScreen.translate(key);
    }
}
