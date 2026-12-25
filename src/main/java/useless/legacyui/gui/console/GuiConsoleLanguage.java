package useless.legacyui.gui.console;

import com.mojang.logging.LogUtils;

import net.minecraft.client.gui.Screen;
import net.minecraft.client.option.GameSettings;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;
import net.minecraft.core.lang.I18n;
import net.minecraft.core.lang.Language;
import net.minecraft.core.lang.LanguageSeeker;

import useless.legacyui.gui.elements.options.LegacyListItemEntry;
import useless.legacyui.gui.elements.options.LegacyOptionEntry;

import java.io.IOException;
import java.util.List;

public class GuiConsoleLanguage extends GuiConsolePanelScreen {
    public GuiConsoleLanguage(Screen parent) {
        super(parent);
    }

    @Override
    protected String getTitle() {
        return translate("gui.options.page.language_packs.title");
    }

    @Override
    protected int getRowPitch() {
        return 34;
    }

    @Override
    protected void buildEntries(List<LegacyOptionEntry> entries) {
        List<Language> languages;
        try {
            languages = LanguageSeeker.getAvailableLanguages();
        } catch (IOException var7) {
            LogUtils.getLogger().error("Exception while getting available languages!", var7);
            return;
        }

        for (Language language : languages) {
            String name =
                    (language.getName() != null ? language.getName() : "Unknown Language")
                            + (language.getRegion() != null
                                    ? " (" + language.getRegion() + ")"
                                    : "");
            String credits =
                    language.getCredits().isEmpty()
                            ? null
                            : String.join(", ", language.getCredits());
            entries.add(
                    new LegacyListItemEntry(() -> name, () -> credits, null)
                            .withIcon(new ItemStack(Items.BOOK))
                            .marked(
                                    () ->
                                            ((String) GameSettings.LANGUAGE.value)
                                                    .equals(language.getId()))
                            .onActivate(() -> this.selectLanguage(language)));
        }
    }

    private void selectLanguage(Language language) {
        GameSettings.LANGUAGE.set(language.getId());
        I18n.getInstance().reload(language.getId());
        GameSettings.saveOptions();
        this.init();
    }
}
