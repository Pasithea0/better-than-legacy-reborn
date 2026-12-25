package useless.legacyui.gui.console;

import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.options.ScreenOptions;
import net.minecraft.client.gui.options.components.OptionsComponent;
import net.minecraft.client.gui.options.data.OptionsPages;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.render.texturepack.TexturePack;
import net.minecraft.client.render.texturepack.TexturePackList;

import useless.legacyui.gui.Draw;
import useless.legacyui.gui.elements.options.LegacyHeaderEntry;
import useless.legacyui.gui.elements.options.LegacyListItemEntry;
import useless.legacyui.gui.elements.options.LegacyOptionEntry;

import java.util.ArrayList;
import java.util.List;

public class GuiConsolePacks extends GuiConsolePanelScreen {
    private static final int TAB_ACTIVE = 0;
    private static final int TAB_AVAILABLE = 1;
    private static final int TAB_OPTIONS = 2;
    private ConsoleOptionsAdapter.Result options;

    public GuiConsolePacks(Screen parent) {
        super(parent);
        this.setTabs(
                new String[] {
                    translate("legacyui.menu.packs.active"),
                    translate("legacyui.menu.packs.available"),
                    translate("legacyui.menu.packs.options")
                });
        this.packs().updateAvailableTexturePacks();
    }

    private TexturePackList packs() {
        return this.mc.texturePackList;
    }

    @Override
    protected boolean useRecessedList() {
        return this.currentTab != 2;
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
        return this.currentTab == 2 ? 22 : 34;
    }

    @Override
    protected void onTabChanged() {
        this.init();
    }

    @Override
    protected void addPrompts() {
        super.addPrompts();
        if (this.currentTab == 0) {
            this.addPrompt(translate("legacyui.prompt.move_up"), new int[] {2});
            this.addPrompt(translate("legacyui.prompt.move_down"), new int[] {3});
        }
    }

    @Override
    protected void buildEntries(List<LegacyOptionEntry> entries) {
        switch (this.currentTab) {
            case 0:
                entries.add(this.packEntry(this.packs().getDefaultTexturePack()));

                for (TexturePack packx : new ArrayList<TexturePack>(this.packs().selectedPacks)) {
                    entries.add(
                            this.packEntry(packx)
                                    .onActivate(
                                            () -> {
                                                this.packs().unsetTexturePack(packx);
                                                this.refreshEntries();
                                            }));
                }
                break;
            case 1:
                for (TexturePack pack : this.packs().availableTexturePacks()) {
                    if (!this.packs().selectedPacks.contains(pack)
                            && pack != this.packs().getDefaultTexturePack()) {
                        entries.add(
                                this.packEntry(pack)
                                        .onActivate(
                                                () -> {
                                                    this.packs().setTexturePack(pack);
                                                    this.refreshEntries();
                                                }));
                    }
                }

                if (entries.isEmpty()) {
                    entries.add(new LegacyHeaderEntry(translate("legacyui.menu.packs.none")));
                }
                break;
            case 2:
                if (this.options == null) {
                    OptionsPages.ASSET_PACKS.initComponents(this.mc);
                    this.options = ConsoleOptionsAdapter.convertSupported(OptionsPages.ASSET_PACKS);
                }

                entries.addAll(this.options.entries);
        }
    }

    private LegacyListItemEntry packEntry(TexturePack pack) {
        return new LegacyListItemEntry(
                        pack.manifest::getName,
                        pack.manifest::getDescriptionLine1,
                        pack.manifest::getDescriptionLine2)
                .withIcon(
                        (LegacyListItemEntry.IconRenderer)
                                ((entry, x, y, size) -> {
                                    pack.bindThumbnailTexture(this.mc);
                                    Draw.drawTexturedStretched(
                                            entry,
                                            (double) x,
                                            (double) y,
                                            (double) size,
                                            (double) size,
                                            0.0,
                                            0.0,
                                            1.0,
                                            1.0,
                                            1.0);
                                }));
    }

    private boolean movePack(LegacyOptionEntry focused, int direction) {
        if (this.currentTab != 0) {
            return false;
        } else {
            int index = this.list.entries.indexOf(focused) - 1;
            if (index >= 0 && index < this.packs().selectedPacks.size()) {
                int target = index + direction;
                if (target >= 0 && target < this.packs().selectedPacks.size()) {
                    this.packs()
                            .shiftPack(
                                    (TexturePack) this.packs().selectedPacks.get(index), direction);
                    this.refreshEntries();
                    this.list.setFocus(target + 1);
                    this.list.ensureFocusedVisible();
                    return true;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }
    }

    @Override
    protected boolean onButtonX(LegacyOptionEntry focused) {
        return this.movePack(focused, -1);
    }

    @Override
    protected boolean onButtonY(LegacyOptionEntry focused) {
        return this.movePack(focused, 1);
    }

    @Override
    public void removed() {
        super.removed();
        if (this.options != null) {
            for (OptionsComponent component : OptionsPages.ASSET_PACKS.getComponents()) {
                component.onClose();
            }
        }

        GameSettings.saveOptions();
        this.packs().refreshIfReady();
        if (ScreenOptions.queueReload) {
            this.mc.renderGlobal.allChanged();
            ScreenOptions.queueReload = false;
        }
    }
}
