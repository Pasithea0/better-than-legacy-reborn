package useless.legacyui.gui;

import useless.legacyui.settings.LegacySettings;

/**
 * Shared dark-mode theming helpers for the vanilla container screens.
 *
 * <p>Every dark-mode mixin delegates here so the asset root, the setting read and the label colour
 * live in one place instead of being copy-pasted per screen.
 */
public final class LegacyTheme {
    public static final String GUI_ASSET_ROOT = "/assets/legacyui/textures/gui/";
    public static final String DARK_GUI_ASSET_ROOT = "/assets/legacyui/textures/gui/vanilla_dark/";

    private LegacyTheme() {}

    public static boolean darkMode() {
        return (Boolean) LegacySettings.ENABLE_LEGACY_DARK_MODE.value;
    }

    public static String darkGuiTexture(String name) {
        return DARK_GUI_ASSET_ROOT + name + ".png";
    }

    public static int textColor() {
        return LegacySettings.guiTextColor();
    }
}
