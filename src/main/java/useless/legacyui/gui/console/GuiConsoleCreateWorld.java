package useless.legacyui.gui.console;

import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.ScreenCreateWorld;
import net.minecraft.core.lang.I18n;
import net.minecraft.core.player.gamemode.Gamemode;
import net.minecraft.core.player.gamemode.Gamemodes;
import net.minecraft.core.world.settings.WorldConfiguration;

import useless.legacyui.gui.elements.options.LegacyButtonEntry;
import useless.legacyui.gui.elements.options.LegacyOptionEntry;
import useless.legacyui.gui.elements.options.LegacySliderEntry;
import useless.legacyui.gui.elements.options.LegacyTextFieldEntry;
import useless.legacyui.gui.elements.options.LegacyTickBoxEntry;

import java.util.List;

public class GuiConsoleCreateWorld extends GuiConsolePanelScreen {
    private final WorldConfiguration configuration = new WorldConfiguration();
    private LegacyTextFieldEntry nameField;
    private LegacyTextFieldEntry seedField;
    private boolean created = false;

    public GuiConsoleCreateWorld(Screen parent) {
        super(parent);
    }

    @Override
    protected String getTitle() {
        return translate("gui.create_world.label.title");
    }

    @Override
    protected int getPreferredPanelWidth() {
        return 260;
    }

    @Override
    protected int getRowPitch() {
        return 24;
    }

    @Override
    protected void addPrompts() {
        super.addPrompts();
        this.addPrompt(translate("legacyui.prompt.random"), new int[] {3});
    }

    @Override
    protected void buildEntries(List<LegacyOptionEntry> entries) {
        I18n i18n = I18n.getInstance();
        this.nameField =
                new LegacyTextFieldEntry(
                        this,
                        i18n.translateKey("gui.create_world.label.world_name"),
                        this.configuration.getWorldName(),
                        i18n.translateKey("gui.create_world.label.new_world"),
                        32,
                        this.configuration::setWorldName);
        this.seedField =
                new LegacyTextFieldEntry(
                        this,
                        i18n.translateKey("gui.create_world.label.seed"),
                        this.configuration.getStringSeed(),
                        Long.toString(this.configuration.getNumericSeed()),
                        64,
                        this.configuration::setStringSeed);
        entries.add(this.nameField);
        entries.add(this.seedField);
        entries.add(new GuiConsoleCreateWorld.GamemodeSlider());
        entries.add(
                new LegacyTickBoxEntry(
                        i18n.translateKey("gui.select_world.label.cheats"),
                        this.configuration::getCheatsEnabled,
                        this.configuration::setCheatsEnabled));
        entries.add(
                new LegacyButtonEntry(
                        i18n.translateKey("gui.create_world.button.world_settings"),
                        () ->
                                this.mc.displayScreen(
                                        new GuiConsoleWorldSettings(this, this.configuration))));
        entries.add(
                new LegacyButtonEntry(
                        i18n.translateKey("gui.create_world.button.create_new_world"),
                        this::createWorld));
    }

    @Override
    protected boolean onButtonY(LegacyOptionEntry focused) {
        if (focused == this.seedField) {
            this.configuration.regenNumericSeed();
            this.seedField.setText("");
            this.seedField.setPlaceholder(Long.toString(this.configuration.getNumericSeed()));
        } else {
            this.nameField.setText(I18n.getInstance().getCurrentLanguage().getRandomWorldName());
        }

        return true;
    }

    private void createWorld() {
        if (!this.created) {
            this.created = true;
            this.mc.displayScreen(null);
            this.mc.createAndStartWorld(this.configuration);
            this.mc.displayScreen(null);
        }
    }

    private class GamemodeSlider extends LegacySliderEntry {
        private final List<Gamemode> gamemodes = ScreenCreateWorld.GAMEMODES;

        @Override
        protected int getSteps() {
            return this.gamemodes.size();
        }

        @Override
        protected double getProgress() {
            int index =
                    Math.max(
                            0,
                            this.gamemodes.indexOf(
                                    GuiConsoleCreateWorld.this.configuration.getGamemode()));
            return this.gamemodes.size() > 1
                    ? (double) index / (double) (this.gamemodes.size() - 1)
                    : 0.0;
        }

        @Override
        protected void setProgress(double progress) {
            Gamemode gamemode =
                    this.gamemodes.get(
                            (int)
                                    Math.round(
                                            clamp(progress)
                                                    * (double) (this.gamemodes.size() - 1)));
            GuiConsoleCreateWorld.this.configuration.setGamemode(gamemode);
            GuiConsoleCreateWorld.this.configuration.setCheatsEnabled(
                    gamemode == Gamemodes.CREATIVE);
        }

        @Override
        protected String getMessage() {
            I18n i18n = I18n.getInstance();
            return i18n.translateKeyAndFormat(
                    "gui.create_world.button.gamemode",
                    new Object[] {
                        i18n.translateKey(
                                GuiConsoleCreateWorld.this
                                                .configuration
                                                .getGamemode()
                                                .getLanguageKey()
                                        + ".name")
                    });
        }
    }
}
