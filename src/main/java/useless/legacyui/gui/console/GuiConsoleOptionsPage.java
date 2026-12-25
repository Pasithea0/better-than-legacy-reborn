package useless.legacyui.gui.console;

import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.options.ScreenOptions;
import net.minecraft.client.gui.options.components.ButtonComponent;
import net.minecraft.client.gui.options.components.OptionsComponent;
import net.minecraft.client.gui.options.data.OptionsPage;
import net.minecraft.client.option.GameSettings;

import useless.legacyui.gui.elements.options.LegacyButtonEntry;
import useless.legacyui.gui.elements.options.LegacyKeyBindingEntry;
import useless.legacyui.gui.elements.options.LegacyOptionEntry;

import java.util.List;

public class GuiConsoleOptionsPage extends GuiConsolePanelScreen {
    private final OptionsPage page;
    private final ConsoleOptionsAdapter.Result converted;

    public GuiConsoleOptionsPage(Screen parent, OptionsPage page) {
        super(parent);
        this.page = page;
        page.initComponents(this.mc);
        this.converted = ConsoleOptionsAdapter.convert(page);
    }

    @Override
    protected String getTitle() {
        return translate(this.page.getTranslationKey());
    }

    @Override
    protected void buildEntries(List<LegacyOptionEntry> entries) {
        entries.addAll(this.converted.entries);
        entries.add(
                new LegacyButtonEntry(
                        translate("legacyui.menu.classic_view"), this::openClassicView));
        if (!this.converted.resettable.isEmpty()) {
            entries.add(
                    new LegacyButtonEntry(translate("legacyui.options.reset"), this::confirmReset));
        }
    }

    @Override
    protected void addPrompts() {
        this.addPrompt(translate("legacyui.prompt.select"), new int[] {0});
        this.addPrompt(translate("legacyui.prompt.change"), new int[] {15, 16});
        this.addPrompt(translate("legacyui.prompt.back"), new int[] {1});
        if (!this.converted.resettable.isEmpty()) {
            this.addPrompt(translate("legacyui.prompt.reset"), new int[] {3});
        }

        for (LegacyOptionEntry entry : this.converted.entries) {
            if (entry instanceof LegacyKeyBindingEntry) {
                this.addPrompt(translate("legacyui.prompt.remove_controller"), new int[] {2});
                break;
            }
        }
    }

    @Override
    protected boolean onButtonY(LegacyOptionEntry focused) {
        if (this.converted.resettable.isEmpty()) {
            return false;
        } else {
            this.confirmReset();
            return true;
        }
    }

    private void confirmReset() {
        this.openConfirm(
                translate("legacyui.options.reset.confirm"),
                translate("legacyui.options.reset.yes"),
                () -> {
                    for (ButtonComponent component : this.converted.resettable) {
                        component.resetValue();
                    }
                });
    }

    private void openClassicView() {
        ScreenOptions classic = new ScreenOptions(this, this.page);
        ((IConsoleScreenOptions) classic).legacyui$setClassic();
        this.mc.displayScreen(classic);
    }

    @Override
    public void tick() {
        super.tick();

        for (OptionsComponent component : this.page.getComponents()) {
            component.tick();
        }
    }

    @Override
    public void removed() {
        super.removed();

        for (OptionsComponent component : this.page.getComponents()) {
            component.onClose();
        }

        GameSettings.saveOptions();
        this.mc.texturePackList.refreshIfReady();
        if (ScreenOptions.queueReload) {
            this.mc.renderGlobal.allChanged();
            ScreenOptions.queueReload = false;
        }
    }
}
