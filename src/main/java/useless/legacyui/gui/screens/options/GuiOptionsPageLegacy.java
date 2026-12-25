package useless.legacyui.gui.screens.options;

import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.options.ScreenOptions;
import net.minecraft.client.gui.options.components.BooleanOptionComponent;
import net.minecraft.client.gui.options.components.FloatOptionComponent;
import net.minecraft.client.gui.options.components.OptionsCategory;
import net.minecraft.client.gui.options.components.ToggleableOptionComponent;
import net.minecraft.client.gui.options.data.OptionsPage;
import net.minecraft.client.gui.options.data.OptionsPages;
import net.minecraft.core.item.Items;

import turniplabs.halplibe.util.ClientStartEntrypoint;

import useless.legacyui.settings.LegacySettings;

public class GuiOptionsPageLegacy implements ClientStartEntrypoint {
    public static final OptionsPage LegacyUIPage =
            OptionsPages.register(
                    new OptionsPage("legacyui.options.title", Items.MAP.getDefaultStack())
                            .withComponent(
                                    new OptionsCategory("legacyui.options.gameplay")
                                            .withComponent(
                                                    new BooleanOptionComponent(
                                                            LegacySettings.COORDS_ON_MAPS))
                                            .withComponent(
                                                    new BooleanOptionComponent(
                                                            LegacySettings.SORT_CRAFTABLE_FIRST)))
                            .withComponent(
                                    new OptionsCategory("legacyui.options.hud")
                                            .withComponent(
                                                    new BooleanOptionComponent(
                                                            LegacySettings.HIDE_TOASTS))
                                            .withComponent(
                                                    new BooleanOptionComponent(
                                                            LegacySettings.HIDE_HOTBAR_IN_GUIS))
                                            .withComponent(
                                                    new BooleanOptionComponent(
                                                            LegacySettings.ENABLE_PAPER_DOLL))
                                            .withComponent(
                                                    new BooleanOptionComponent(
                                                            LegacySettings.PAPER_DOLL_NO_PITCH))
                                            .withComponent(
                                                    new FloatOptionComponent(
                                                            LegacySettings.PAPER_DOLL_SIZE))
                                            .withComponent(
                                                    new FloatOptionComponent(
                                                            LegacySettings.PAPER_DOLL_LINGER))
                                            .withComponent(
                                                    new BooleanOptionComponent(
                                                            LegacySettings.ENABLE_HUD_FADEOUT))
                                            .withComponent(
                                                    new FloatOptionComponent(
                                                            LegacySettings.HUD_FADEOUT_DELAY))
                                            .withComponent(
                                                    new FloatOptionComponent(
                                                            LegacySettings.HUD_FADEOUT_ALPHA)))
                            .withComponent(
                                    new OptionsCategory("legacyui.options.gui")
                                            .withComponent(
                                                    new FloatOptionComponent(
                                                            LegacySettings.MENU_SCALE))
                                            .withComponent(
                                                    new FloatOptionComponent(
                                                            LegacySettings.CONTAINER_SCALE))
                                            .withComponent(
                                                    new FloatOptionComponent(
                                                            LegacySettings.LOGO_SCALE))
                                            .withComponent(
                                                    new BooleanOptionComponent(
                                                            LegacySettings.ENABLE_CONSOLE_MENUS))
                                            .withComponent(
                                                    new BooleanOptionComponent(
                                                            LegacySettings.SHOW_MAIN_MENU_EXTRAS))
                                            .withComponent(
                                                    new BooleanOptionComponent(
                                                            LegacySettings.ENABLE_LEGACY_INTRO))
                                            .withComponent(
                                                    new BooleanOptionComponent(
                                                            LegacySettings.ENABLE_INTRO_MUSIC))
                                            .withComponent(
                                                    new ToggleableOptionComponent(
                                                            LegacySettings.INTRO_SONG))
                                            .withComponent(
                                                    new BooleanOptionComponent(
                                                            LegacySettings
                                                                    .ENABLE_LEGACY_INVENTORY_SURVIVAL))
                                            .withComponent(
                                                    new BooleanOptionComponent(
                                                            LegacySettings.ENABLE_LEGACY_CRAFTING))
                                            .withComponent(
                                                    new BooleanOptionComponent(
                                                            LegacySettings
                                                                    .ENABLE_LEGACY_INVENTORY_CREATIVE))
                                            .withComponent(
                                                    new BooleanOptionComponent(
                                                            LegacySettings.ENABLE_LEGACY_FLAG))
                                            .withComponent(
                                                    new BooleanOptionComponent(
                                                            LegacySettings.ENABLE_LEGACY_DARK_MODE))
                                            .withComponent(
                                                    new ToggleableOptionComponent(
                                                            LegacySettings.GUI_CONTROLLER_TYPE))
                                            .withComponent(
                                                    new ToggleableOptionComponent(
                                                            LegacySettings.CONTROLLER_CHAT_BUTTON))
                                            .withComponent(
                                                    new BooleanOptionComponent(
                                                            LegacySettings
                                                                    .SHOW_CRAFTING_ITEM_NAME_PREVIEW))
                                            .withComponent(
                                                    new BooleanOptionComponent(
                                                            LegacySettings
                                                                    .CRAFTING_HIDE_UNDISCOVERED_ITEMS))
                                            .withComponent(
                                                    new BooleanOptionComponent(
                                                            LegacySettings.FORCE_BUTTON_PROMPTS))
                                            .withComponent(
                                                    new BooleanOptionComponent(
                                                            LegacySettings.FORCE_LEGACY_TOOLTIP)))
                            .withComponent(
                                    new OptionsCategory("legacyui.options.panorama")
                                            .withComponent(
                                                    new BooleanOptionComponent(
                                                            LegacySettings.ENABLE_PANORAMA))
                                            .withComponent(
                                                    new ToggleableOptionComponent(
                                                            LegacySettings.PANORAMA_SOURCE))
                                            .withComponent(
                                                    new ToggleableOptionComponent(
                                                            LegacySettings.LEGACY_PANORAMA_VERSION))
                                            .withComponent(
                                                    new ToggleableOptionComponent(
                                                            LegacySettings.LEGACY_PANORAMA_TIME))
                                            .withComponent(
                                                    new ToggleableOptionComponent(
                                                            LegacySettings.PANORAMA_SCROLL_LENGTH))
                                            .withComponent(
                                                    new FloatOptionComponent(
                                                            LegacySettings.MAIN_MENU_BRIGHTNESS)))
                            .withComponent(
                                    new OptionsCategory("legacyui.options.sound")
                                            .withComponent(
                                                    new BooleanOptionComponent(
                                                            LegacySettings.USE_LEGACY_SOUNDS))
                                            .withComponent(
                                                    new BooleanOptionComponent(
                                                            LegacySettings.USE_RANDOM_PITCH))));

    public static ScreenOptions legacyOptionsScreen(Screen parent) {
        return new ScreenOptions(parent, LegacyUIPage);
    }

    public void beforeClientStart() {}

    public void afterClientStart() {}
}
