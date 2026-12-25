package useless.legacyui.gui.console;

import com.mojang.nbt.tags.CompoundTag;
import com.mojang.nbt.tags.IntTag;
import com.mojang.nbt.tags.StringTag;
import com.mojang.nbt.tags.Tag;

import net.minecraft.client.gui.ItemElement;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.server.ScreenSelectServer;
import net.minecraft.client.gui.server.ServerEntry;
import net.minecraft.client.gui.server.ServerManager;
import net.minecraft.client.player.controller.PlayerControllerSP;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.texture.TextureBuffered;
import net.minecraft.client.util.helper.FileOpener;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;
import net.minecraft.core.lang.I18n;
import net.minecraft.core.net.ServerAddress;
import net.minecraft.core.net.command.TextFormatting;
import net.minecraft.core.player.gamemode.Gamemode;
import net.minecraft.core.player.gamemode.Gamemodes;
import net.minecraft.core.world.save.DimensionData;
import net.minecraft.core.world.save.ISaveFormat;
import net.minecraft.core.world.save.LevelData;
import net.minecraft.core.world.save.LevelStorage;
import net.minecraft.core.world.save.SaveFile;
import net.minecraft.core.world.type.WorldType;

import useless.legacyui.LegacyUI;
import useless.legacyui.gui.Draw;
import useless.legacyui.gui.elements.options.LegacyButtonEntry;
import useless.legacyui.gui.elements.options.LegacyHeaderEntry;
import useless.legacyui.gui.elements.options.LegacyListItemEntry;
import useless.legacyui.gui.elements.options.LegacyOptionEntry;
import useless.legacyui.gui.elements.options.LegacyTextFieldEntry;
import useless.legacyui.gui.elements.options.LegacyTickBoxEntry;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class GuiConsolePlayGame extends GuiConsolePanelScreen {
    public static final int TAB_LOAD = 0;
    public static final int TAB_CREATE = 1;
    public static final int TAB_JOIN = 2;
    private static final int LAN_CHECK_INTERVAL = 1000;
    private final DateFormat dateFormat = new SimpleDateFormat();
    private ItemElement itemRenderer;
    private List<SaveFile> saves = null;
    private final Map<SaveFile, CompoundTag> playerTags = new HashMap<>();
    private boolean startingWorld = false;
    private ScreenSelectServer serverScreen;
    private int lastServerCount = -1;
    private long lastServerCheck = 0L;
    private static final String TUTORIAL_FOLDER = "legacyui_tutorial";

    public GuiConsolePlayGame(Screen parent, int tab, ScreenSelectServer serverScreen) {
        super(parent);
        this.serverScreen = serverScreen;
        this.setTabs(
                new String[] {
                    translate("legacyui.menu.load"),
                    translate("legacyui.menu.create"),
                    translate("legacyui.menu.join")
                });
        this.currentTab = this.isTabEnabled(tab) ? tab : 0;
    }

    @Override
    protected boolean useRecessedList() {
        return true;
    }

    @Override
    protected int getFixedListHeight() {
        return 170;
    }

    @Override
    protected String getTitle() {
        return null;
    }

    @Override
    protected int getPreferredPanelWidth() {
        return 300;
    }

    @Override
    protected int getRowPitch() {
        return 34;
    }

    @Override
    protected boolean isTabEnabled(int tab) {
        return tab != 2 || this.mc.session != null;
    }

    @Override
    protected void addPrompts() {
        super.addPrompts();
        this.addPrompt(translate("legacyui.prompt.options"), new int[] {2});
    }

    @Override
    protected void buildEntries(List<LegacyOptionEntry> entries) {
        switch (this.currentTab) {
            case 0:
                this.buildSaveEntries(entries);
                break;
            case 1:
                entries.add(
                        new LegacyListItemEntry(
                                        () -> translate("legacyui.menu.create_world"),
                                        () -> translate("legacyui.menu.create_world.desc"),
                                        null)
                                .withIcon(new ItemStack(Blocks.SAPLING_OAK))
                                .onActivate(
                                        () -> {
                                            this.freeServerScreen();
                                            this.mc.displayScreen(new GuiConsoleCreateWorld(this));
                                        }));
                entries.add(
                        new LegacyListItemEntry(
                                        () -> translate("legacyui.menu.play_tutorial"),
                                        () -> translate("legacyui.menu.play_tutorial.desc"),
                                        null)
                                .withIcon(new ItemStack(Blocks.WORKBENCH))
                                .onActivate(this::playTutorial));
                break;
            case 2:
                this.buildServerEntries(entries);
        }
    }

    @Override
    protected void goBack() {
        this.freeServerScreen();
        super.goBack();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.currentTab == 2
                && !this.hasDialog()
                && System.currentTimeMillis() - this.lastServerCheck > 1000L) {
            this.lastServerCheck = System.currentTimeMillis();
            if (this.serverCount() != this.lastServerCount) {
                this.refreshEntries();
            }
        }
    }

    private ISaveFormat saveFormat() {
        return this.mc.getSaveFormat();
    }

    private void loadSaves() {
        this.saves = new ArrayList<>(this.saveFormat().getSaveFileList());
        this.saves.removeIf(save -> "legacyui_tutorial".equals(save.getFileName()));
        this.playerTags.clear();

        for (SaveFile file : this.saves) {
            try {
                LevelStorage storage = this.saveFormat().getLevelStorage(file.getFileName(), false);
                LevelData data = storage.getLevelData();
                if (data != null && data.getLastPlayerUUID() != null) {
                    this.playerTags.put(
                            file, storage.getPlayerData(null, data.getLastPlayerUUID()));
                } else if (this.mc.session != null) {
                    this.playerTags.put(
                            file,
                            storage.getPlayerData(this.mc.session.username, this.mc.session.uuid));
                }
            } catch (RuntimeException var5) {
            }
        }

        Collections.sort(this.saves);
    }

    private void buildSaveEntries(List<LegacyOptionEntry> entries) {
        if (this.saves == null) {
            this.loadSaves();
        }

        if (this.saves.isEmpty()) {
            entries.add(new LegacyHeaderEntry(translate("legacyui.menu.no_worlds")).lightText());
        } else {
            for (int i = 0; i < this.saves.size(); i++) {
                SaveFile save = this.saves.get(i);
                int index = i;
                String name = this.worldName(index);
                String line1 =
                        save.getFileName()
                                + " ("
                                + this.dateFormat.format(new Date(save.getLastTimePlayed()))
                                + ", "
                                + (float) (save.getSizeOnDisk() / 1024L * 100L / 1024L) / 100.0F
                                + " MB)";
                String line2 = this.worldDescription(save);
                ItemStack fallbackIcon =
                        new ItemStack(
                                this.gamemodeOf(save) == Gamemodes.CREATIVE
                                        ? Blocks.GRASS_RETRO
                                        : Blocks.GRASS);
                entries.add(
                        new LegacyListItemEntry(() -> name, () -> line1, () -> line2)
                                .withIcon(
                                        (LegacyListItemEntry.IconRenderer)
                                                ((entry, x, y, size) ->
                                                        this.drawWorldPicture(
                                                                entry,
                                                                save.getFileName(),
                                                                fallbackIcon,
                                                                x,
                                                                y,
                                                                size)))
                                .onActivate(() -> this.playWorld(save))
                                .onSecondary(() -> this.openWorldOptions(index)));
            }
        }
    }

    private void drawWorldPicture(
            LegacyListItemEntry entry,
            String fileName,
            ItemStack fallback,
            int x,
            int y,
            int size) {
        TextureBuffered texture = WorldThumbnails.textureFor(this.mc, fileName);
        if (texture != null && texture.bind()) {
            GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            double squareWidth = 0.5625;
            Draw.drawTexturedStretched(
                    entry,
                    (double) x,
                    (double) y,
                    (double) size,
                    (double) size,
                    0.21875,
                    0.0,
                    0.5625,
                    1.0,
                    1.0);
        } else {
            if (this.itemRenderer == null) {
                this.itemRenderer = new ItemElement(this.mc);
            }

            this.itemRenderer.render(fallback, x + (size - 16) / 2, y + (size - 16) / 2);
        }
    }

    @Override
    public void removed() {
        super.removed();
        WorldThumbnails.freeTextures();
    }

    private String worldName(int index) {
        SaveFile save = this.saves.get(index);
        String name = save.getDisplayName();
        if (name == null || name.isEmpty()) {
            name =
                    I18n.getInstance()
                            .translateKeyAndFormat(
                                    "gui.select_world.label.world", new Object[] {index + 1});
        }

        return save.isCorrupted() ? TextFormatting.RED + name : name;
    }

    private Gamemode gamemodeOf(SaveFile save) {
        CompoundTag tag = this.playerTags.get(save);
        if (tag != null) {
            Tag<?> gamemodeTag = tag.getTag("Gamemode");
            if (gamemodeTag instanceof StringTag) {
                Gamemode gamemode =
                        (Gamemode)
                                Registries.GAMEMODES.getItem(
                                        (String) ((StringTag) gamemodeTag).getValue());
                if (gamemode != null) {
                    return gamemode;
                }
            } else if (gamemodeTag instanceof IntTag) {
                Gamemode gamemode =
                        Gamemodes.getGamemodeByLegacyId(
                                (Integer) ((IntTag) gamemodeTag).getValue());
                if (gamemode != null) {
                    return gamemode;
                }
            }
        }

        return Gamemodes.SURVIVAL;
    }

    private String worldDescription(SaveFile save) {
        I18n i18n = I18n.getInstance();
        if (save.getNeedsConversion()) {
            return i18n.translateKey("gui.select_world.label.must_be_converted");
        } else {
            DimensionData dimension = (DimensionData) save.getDimensionData().get(0);
            if (dimension == null) {
                return TextFormatting.RED
                        + i18n.translateKey("gui.select_world.label.dimension_corrupted");
            } else {
                StringBuilder description =
                        new StringBuilder(
                                i18n.translateKey(
                                        this.gamemodeOf(save).getLanguageKey() + ".name"));
                LevelData data = save.getLevelData();
                if (data != null && data.getCheatsEnabled()) {
                    description
                            .append(" | ")
                            .append(i18n.translateKey("gui.select_world.label.cheats"));
                }

                WorldType worldType = dimension.getWorldType();
                description
                        .append(" | ")
                        .append(
                                worldType != null
                                        ? i18n.translateKey(worldType.getLanguageKey() + ".name")
                                        : i18n.translateKey("gui.select_world.label.unknown"));
                return description.toString();
            }
        }
    }

    private void playTutorial() {
        if (!this.startingWorld) {
            File folder =
                    new File(new File(this.mc.getMinecraftDir(), "saves"), "legacyui_tutorial");

            try {
                deleteFolder(folder);
                unpackTutorial(folder);
            } catch (IOException var3) {
                LegacyUI.LOGGER.error("Could not unpack the tutorial world", var3);
                return;
            }

            this.startingWorld = true;
            this.freeServerScreen();
            this.mc.displayScreen(null);
            this.mc.playerController = new PlayerControllerSP(this.mc);
            this.mc.startWorld("legacyui_tutorial");
            this.mc.displayScreen(null);
        }
    }

    private static void deleteFolder(File file) {
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) {
                deleteFolder(child);
            }
        }

        file.delete();
    }

    private static void unpackTutorial(File folder) throws IOException {
        InputStream stream =
                GuiConsolePlayGame.class.getResourceAsStream(
                        "/assets/legacyui/tutorial/tutorial_world.zip");
        if (stream == null) {
            throw new FileNotFoundException("tutorial_world.zip");
        } else {
            String root = folder.getCanonicalPath() + File.separator;

            ZipEntry entry;
            try (ZipInputStream zip = new ZipInputStream(stream)) {
                while ((entry = zip.getNextEntry()) != null) {
                    File target = new File(folder, entry.getName());
                    if (target.getCanonicalPath().startsWith(root)) {
                        if (entry.isDirectory()) {
                            target.mkdirs();
                        } else {
                            target.getParentFile().mkdirs();
                            Files.copy(zip, target.toPath(), StandardCopyOption.REPLACE_EXISTING);
                        }
                    }
                }
            }
        }
    }

    private void playWorld(SaveFile save) {
        if (!save.isCorrupted() && !this.startingWorld) {
            this.startingWorld = true;
            this.freeServerScreen();
            this.mc.displayScreen(null);
            this.mc.playerController = new PlayerControllerSP(this.mc);
            this.mc.startWorld(save.getFileName());
            this.mc.displayScreen(null);
        }
    }

    private void openWorldOptions(int index) {
        SaveFile save = this.saves.get(index);
        List<LegacyOptionEntry> entries = new ArrayList<>();
        if (!save.isCorrupted()) {
            entries.add(
                    new LegacyButtonEntry(
                            translate("legacyui.menu.play"),
                            () -> {
                                this.closeDialog();
                                this.playWorld(save);
                            }));
            entries.add(
                    new LegacyButtonEntry(
                            translate("gui.select_world.button.rename"),
                            () -> this.openRename(index)));
        }

        entries.add(
                new LegacyButtonEntry(
                        translate("gui.select_world.button.delete"),
                        () ->
                                this.openConfirm(
                                        translate("gui.select_world.label.delete_confirm.1")
                                                + "\n"
                                                + I18n.getInstance()
                                                        .translateKeyAndFormat(
                                                                "gui.select_world.label.delete_confirm.2",
                                                                new Object[] {
                                                                    this.worldName(index)
                                                                }),
                                        translate("gui.select_world.button.delete"),
                                        () -> {
                                            this.saveFormat().flushCache();
                                            this.saveFormat().deleteSave(save.getFileName());
                                            this.reloadSaves();
                                        })));
        entries.add(
                new LegacyButtonEntry(
                        translate("legacyui.menu.open_folder"),
                        () -> {
                            this.closeDialog();
                            FileOpener.open(
                                    new File(
                                            new File(this.mc.getMinecraftDir(), "saves"),
                                            save.getFileName()));
                        }));
        entries.add(
                new LegacyButtonEntry(translate("legacyui.options.reset.no"), this::closeDialog));
        this.openDialog(this.worldName(index), Collections.emptyList(), entries);
    }

    private void openRename(int index) {
        SaveFile save = this.saves.get(index);
        String[] newName = new String[] {save.getDisplayName()};
        List<LegacyOptionEntry> entries = new ArrayList<>();
        entries.add(
                new LegacyTextFieldEntry(this, "", newName[0], "", 32, text -> newName[0] = text));
        entries.add(
                new LegacyButtonEntry(
                        translate("gui.select_world.button.rename"),
                        () -> {
                            this.closeDialog();
                            this.saveFormat().renameWorld(save.getFileName(), newName[0]);
                            this.reloadSaves();
                        }));
        entries.add(
                new LegacyButtonEntry(translate("legacyui.options.reset.no"), this::closeDialog));
        this.openDialog(
                translate("gui.select_world.label.rename_title"), Collections.emptyList(), entries);
    }

    private void reloadSaves() {
        this.loadSaves();
        this.refreshEntries();
    }

    private ScreenSelectServer serverScreen() {
        if (this.serverScreen == null) {
            this.serverScreen = new ScreenSelectServer(this);
        }

        return this.serverScreen;
    }

    private void freeServerScreen() {
        if (this.serverScreen != null) {
            ServerManager.saveServerManager(this.serverScreen.serverManager);
            this.serverScreen.freeResources();
            this.serverScreen = null;
        }
    }

    private List<ServerEntry> copyOf(Collection<ServerEntry> servers) {
        ServerManager manager = this.serverScreen().serverManager;
        manager.idToEntryLock.lock();

        ArrayList var3;
        try {
            var3 = new ArrayList<>(servers);
        } finally {
            manager.idToEntryLock.unlock();
        }

        return var3;
    }

    private int serverCount() {
        ServerManager manager = this.serverScreen().serverManager;
        return this.copyOf(manager.getFavorites()).size()
                + this.copyOf(manager.getHistory()).size()
                + this.copyOf(manager.getLan()).size();
    }

    private void buildServerEntries(List<LegacyOptionEntry> entries) {
        ServerManager manager = this.serverScreen().serverManager;
        this.lastServerCount = this.serverCount();
        entries.add(
                new LegacyListItemEntry(
                                () -> translate("gui.select_server.button.add_server"),
                                () -> translate("legacyui.menu.add_server.desc"),
                                null)
                        .withIcon(new ItemStack(Items.SIGN))
                        .onActivate(() -> this.openServerEditor(null)));
        entries.add(
                new LegacyListItemEntry(
                                () -> translate("legacyui.menu.direct_connect"),
                                () -> translate("legacyui.menu.direct_connect.desc"),
                                null)
                        .withIcon(new ItemStack(Items.TOOL_COMPASS))
                        .onActivate(this::openDirectConnect));
        this.addServerSection(
                entries,
                translate("gui.select_server.page.favorites.title"),
                this.copyOf(manager.getFavorites()),
                true,
                false);
        this.addServerSection(
                entries,
                translate("gui.select_server.page.history.title"),
                this.copyOf(manager.getHistory()),
                false,
                true);
        this.addServerSection(
                entries,
                translate("gui.select_server.page.lan.title"),
                this.copyOf(manager.getLan()),
                false,
                false);
    }

    private void addServerSection(
            List<LegacyOptionEntry> entries,
            String title,
            List<ServerEntry> servers,
            boolean favorite,
            boolean history) {
        if (!servers.isEmpty()) {
            entries.add(new LegacyHeaderEntry(title).lightText());

            for (ServerEntry server : servers) {
                entries.add(
                        new LegacyListItemEntry(
                                        () -> server.getName(server.address),
                                        () -> this.serverLine1(server),
                                        () -> this.serverLine2(server))
                                .withIcon(new ItemStack(Blocks.GRASS))
                                .onActivate(() -> this.joinServer(server))
                                .onSecondary(
                                        () -> this.openServerOptions(server, favorite, history)));
            }
        }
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

    private void joinServer(ServerEntry server) {
        ScreenSelectServer screen = this.serverScreen();
        ServerManager.saveServerManager(screen.serverManager);
        this.serverScreen = null;
        screen.joinEntry(server);
    }

    private void openServerOptions(ServerEntry server, boolean favorite, boolean history) {
        List<LegacyOptionEntry> entries = new ArrayList<>();
        entries.add(
                new LegacyButtonEntry(
                        translate("gui.select_server.button.join_server"),
                        () -> {
                            this.closeDialog();
                            this.joinServer(server);
                        }));
        entries.add(
                new LegacyButtonEntry(
                        translate("gui.select_server.button.edit"),
                        () -> this.openServerEditor(server)));
        if (favorite || history) {
            entries.add(
                    new LegacyButtonEntry(
                            translate("gui.select_server.button.delete"),
                            () -> {
                                this.closeDialog();
                                ServerManager manager = this.serverScreen().serverManager;
                                if (favorite) {
                                    manager.removeFavorite(server);
                                } else {
                                    manager.removeHistory(server);
                                }

                                ServerManager.saveServerManager(manager);
                                this.refreshEntries();
                            }));
        }

        entries.add(
                new LegacyButtonEntry(translate("legacyui.options.reset.no"), this::closeDialog));
        this.openDialog(server.getName(server.address), Collections.emptyList(), entries);
    }

    private void openServerEditor(ServerEntry server) {
        String[] name =
                new String[] {
                    server != null && server.overrideName != null ? server.overrideName : ""
                };
        String[] address = new String[] {server == null ? "" : server.address};
        boolean[] showIp = new boolean[] {server == null || server.showIp};
        List<LegacyOptionEntry> entries = new ArrayList<>();
        entries.add(
                new LegacyTextFieldEntry(
                        this,
                        translate("legacyui.menu.server_name"),
                        name[0],
                        "",
                        64,
                        text -> name[0] = text));
        entries.add(
                new LegacyTextFieldEntry(
                        this,
                        translate("legacyui.menu.server_address"),
                        address[0],
                        "",
                        128,
                        text -> address[0] = text));
        entries.add(
                new LegacyTickBoxEntry(
                        translate("legacyui.menu.server_show_ip"),
                        () -> showIp[0],
                        value -> showIp[0] = value));
        entries.add(
                new LegacyButtonEntry(
                        translate("gui.select_server.popup.add.button.save"),
                        () -> {
                            if (!address[0].trim().isEmpty()) {
                                this.closeDialog();
                                ServerManager manager = this.serverScreen().serverManager;
                                ServerEntry entry =
                                        server != null
                                                ? server
                                                : new ServerEntry(
                                                        UUID.randomUUID(), address[0].trim());
                                entry.overrideName = name[0].isEmpty() ? null : name[0];
                                entry.address = address[0].trim();
                                entry.addressResolved = null;
                                entry.showIp = showIp[0];
                                entry.dirty = true;
                                entry.requestIcon = true;
                                if (server == null) {
                                    manager.addEntry(entry);
                                    manager.addFavorite(entry);
                                }

                                ServerManager.saveServerManager(manager);
                                this.refreshEntries();
                            }
                        }));
        entries.add(
                new LegacyButtonEntry(translate("legacyui.options.reset.no"), this::closeDialog));
        this.openDialog(
                translate(
                        server == null
                                ? "gui.select_server.button.add_server"
                                : "gui.select_server.button.edit"),
                Collections.emptyList(),
                entries);
    }

    private void openDirectConnect() {
        String[] address = new String[] {""};
        List<LegacyOptionEntry> entries = new ArrayList<>();
        entries.add(
                new LegacyTextFieldEntry(
                        this,
                        translate("legacyui.menu.server_address"),
                        "",
                        "",
                        128,
                        text -> address[0] = text));
        entries.add(
                new LegacyButtonEntry(
                        translate("gui.select_server.button.join_server"),
                        () -> {
                            if (!address[0].trim().isEmpty()) {
                                this.closeDialog();
                                ScreenSelectServer screen = this.serverScreen();
                                ServerManager.saveServerManager(screen.serverManager);
                                this.serverScreen = null;
                                screen.joinServer(ServerAddress.resolveServerIP(address[0].trim()));
                            }
                        }));
        entries.add(
                new LegacyButtonEntry(translate("legacyui.options.reset.no"), this::closeDialog));
        this.openDialog(
                translate("legacyui.menu.direct_connect"), Collections.emptyList(), entries);
    }
}
