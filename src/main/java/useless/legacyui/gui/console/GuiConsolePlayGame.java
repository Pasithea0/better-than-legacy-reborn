package useless.legacyui.gui.console;

import com.mojang.nbt.tags.CompoundTag;

import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.server.ScreenSelectServer;
import net.minecraft.client.gui.server.ServerEntry;
import net.minecraft.client.gui.server.ServerManager;
import net.minecraft.client.player.controller.PlayerControllerSP;
import net.minecraft.client.util.helper.FileOpener;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.lang.I18n;
import net.minecraft.core.net.ServerAddress;
import net.minecraft.core.world.save.ISaveFormat;
import net.minecraft.core.world.save.LevelData;
import net.minecraft.core.world.save.LevelStorage;
import net.minecraft.core.world.save.SaveFile;

import useless.legacyui.LegacyUI;
import useless.legacyui.gui.elements.options.LegacyButtonEntry;
import useless.legacyui.gui.elements.options.LegacyListItemEntry;
import useless.legacyui.gui.elements.options.LegacyOptionEntry;
import useless.legacyui.gui.elements.options.LegacyTextFieldEntry;
import useless.legacyui.gui.elements.options.LegacyTickBoxEntry;

import java.io.File;
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class GuiConsolePlayGame extends GuiConsolePanelScreen {
    public static final int TAB_LOAD = 0;
    public static final int TAB_CREATE = 1;
    public static final int TAB_JOIN = 2;
    private static final int LAN_CHECK_INTERVAL = 1000;
    private final DateFormat dateFormat = new SimpleDateFormat();
    private final Map<SaveFile, CompoundTag> playerTags = new HashMap<>();
    private final WorldListPresenter worldList =
            new WorldListPresenter(this, this.dateFormat, () -> this.saves, this.playerTags);
    private final ServerListPresenter serverList =
            new ServerListPresenter(() -> this.serverScreen().serverManager);
    private List<SaveFile> saves = null;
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
            if (this.serverList.serverCount() != this.lastServerCount) {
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

        entries.addAll(this.worldList.buildSaveEntries(this::playWorld, this::openWorldOptions));
    }

    @Override
    public void removed() {
        super.removed();
        WorldThumbnails.freeTextures();
    }

    private void playTutorial() {
        if (!this.startingWorld) {
            File folder =
                    new File(new File(this.mc.getMinecraftDir(), "saves"), "legacyui_tutorial");

            try {
                TutorialInstaller.deleteFolder(folder);
                TutorialInstaller.unpackTutorial(folder);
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
                                                                    this.worldList.worldName(index)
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
        this.openDialog(this.worldList.worldName(index), Collections.emptyList(), entries);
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

    private void buildServerEntries(List<LegacyOptionEntry> entries) {
        this.lastServerCount = this.serverList.serverCount();
        entries.addAll(
                this.serverList.buildServerEntries(
                        this::joinServer,
                        this::openServerOptions,
                        this::openServerEditor,
                        this::openDirectConnect));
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
