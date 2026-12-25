package useless.legacyui.gui.console;

import net.minecraft.client.gui.options.data.OptionsPage;

public interface IConsoleScreenOptions {
    boolean legacyui$isOverview();

    void legacyui$setClassic();

    boolean legacyui$isClassic();

    OptionsPage legacyui$getSelectedPage();
}
