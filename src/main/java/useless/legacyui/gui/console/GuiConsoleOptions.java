package useless.legacyui.gui.console;

import io.github.prospector.modmenu.gui.ModListScreen;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.ScreenPhotoMode;
import net.minecraft.client.gui.options.ScreenOptions;
import net.minecraft.client.gui.options.data.OptionsPage;
import net.minecraft.client.gui.options.data.OptionsPageRegistry;
import net.minecraft.client.gui.options.data.OptionsPages;

import useless.legacyui.gui.elements.options.LegacyButtonEntry;
import useless.legacyui.gui.elements.options.LegacyOptionEntry;

import java.util.List;

public class GuiConsoleOptions extends GuiConsolePanelScreen {
    private static final int VISIBLE_ROWS = 7;

    public GuiConsoleOptions(Screen parent) {
        super(parent);
    }

    @Override
    protected String getTitle() {
        return null;
    }

    @Override
    protected int getPreferredPanelWidth() {
        return 240;
    }

    @Override
    protected boolean centerOnScreen() {
        return true;
    }

    @Override
    protected int getMaxRows() {
        return 7;
    }

    @Override
    protected void buildEntries(List<LegacyOptionEntry> entries) {
        if (this.mc.currentWorld != null) {
            entries.add(
                    new LegacyButtonEntry(
                            translate("gui.ingame_menu.button.photo_mode"),
                            () -> this.mc.displayScreen(new ScreenPhotoMode())));
        }

        for (OptionsPage page : OptionsPageRegistry.getInstance().getPages()) {
            if (page != OptionsPages.SEARCH && page.isVisible(this.mc)) {
                entries.add(
                        new LegacyButtonEntry(
                                translate(page.getTranslationKey()),
                                () -> this.mc.displayScreen(new ScreenOptions(this, page))));
            }
        }

        if (FabricLoader.getInstance().isModLoaded("modmenu")) {
            entries.add(
                    new LegacyButtonEntry(
                            translate("legacyui.menu.mods"),
                            () -> this.mc.displayScreen(new ModListScreen(this))));
        }
    }
}
