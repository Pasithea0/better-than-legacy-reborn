package useless.legacyui.settings;

import net.minecraft.client.input.InputHandler;
import net.minecraft.client.input.controller.ControllerInput;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.option.OptionBoolean;
import net.minecraft.client.option.OptionColor;
import net.minecraft.client.option.OptionEnum;
import net.minecraft.client.option.OptionFloat;
import net.minecraft.client.option.OptionRange;
import net.minecraft.core.player.gamemode.Gamemodes;
import net.minecraft.core.player.inventory.menu.MenuInventory;
import net.minecraft.core.util.helper.Color;

import useless.legacyui.input.ControllerMapping;

public final class LegacySettings {
    public static final OptionBoolean CRAFTING_HIDE_UNDISCOVERED_ITEMS =
            (OptionBoolean)
                    GameSettings.register(
                            new OptionBoolean("legacyui.craftingHideUndiscoveredItems", true));
    public static final OptionBoolean USE_LEGACY_SOUNDS =
            (OptionBoolean)
                    GameSettings.register(new OptionBoolean("legacyui.useLegacySounds", true));

    /**
     * Controller button that opens chat. OFF by default: every controller button already has an in
     * game action, so this binding is opt in.
     */
    public static final OptionEnum CONTROLLER_CHAT_BUTTON =
            (OptionEnum)
                    GameSettings.register(
                            new OptionEnum(
                                    "legacyui.controllerChatButton",
                                    ControllerChatButton.class,
                                    ControllerChatButton.OFF));

    public static final OptionBoolean HIDE_HOTBAR_IN_GUIS =
            (OptionBoolean)
                    GameSettings.register(new OptionBoolean("legacyui.hideHotbarInGUIs", true));
    public static final OptionBoolean ENABLE_LEGACY_CRAFTING =
            (OptionBoolean)
                    GameSettings.register(new OptionBoolean("legacyui.enableLegacyCrafting", true));
    public static final OptionBoolean ENABLE_LEGACY_INVENTORY_SURVIVAL =
            (OptionBoolean)
                    GameSettings.register(
                            (OptionBoolean)
                                    new OptionBoolean(
                                                    "legacyui.enableLegacyInventorySurvival", true)
                                            .addOnChangeCallback(
                                                    (mc, option) -> {
                                                        if (mc.thePlayer != null
                                                                && mc.thePlayer.getGamemode()
                                                                        == Gamemodes.SURVIVAL) {
                                                            MenuInventory newContainer =
                                                                    Gamemodes.SURVIVAL
                                                                            .getInventoryMenu(
                                                                                    mc.thePlayer
                                                                                            .inventory);
                                                            if (mc.thePlayer.containerMenu
                                                                    == mc.thePlayer.inventoryMenu) {
                                                                mc.thePlayer.containerMenu =
                                                                        newContainer;
                                                            }

                                                            mc.thePlayer.inventoryMenu =
                                                                    newContainer;
                                                        }
                                                    }));
    public static final OptionBoolean ENABLE_LEGACY_INVENTORY_CREATIVE =
            (OptionBoolean)
                    GameSettings.register(
                            (OptionBoolean)
                                    new OptionBoolean(
                                                    "legacyui.enableLegacyInventoryCreative", true)
                                            .addOnChangeCallback(
                                                    (mc, option) -> {
                                                        if (mc.thePlayer != null
                                                                && mc.thePlayer.getGamemode()
                                                                        == Gamemodes.CREATIVE) {
                                                            MenuInventory newContainer =
                                                                    Gamemodes.CREATIVE
                                                                            .getInventoryMenu(
                                                                                    mc.thePlayer
                                                                                            .inventory);
                                                            if (mc.thePlayer.containerMenu
                                                                    == mc.thePlayer.inventoryMenu) {
                                                                mc.thePlayer.containerMenu =
                                                                        newContainer;
                                                            }

                                                            mc.thePlayer.inventoryMenu =
                                                                    newContainer;
                                                        }
                                                    }));
    public static final OptionBoolean ENABLE_LEGACY_FLAG =
            (OptionBoolean)
                    GameSettings.register(new OptionBoolean("legacyui.enableLegacyFlag", true));
    public static final OptionBoolean ENABLE_LEGACY_DARK_MODE =
            (OptionBoolean)
                    GameSettings.register(
                            new OptionBoolean("legacyui.enableLegacyDarkMode", false));
    public static final OptionBoolean SHOW_CRAFTING_ITEM_NAME_PREVIEW =
            (OptionBoolean)
                    GameSettings.register(
                            new OptionBoolean("legacyui.showCraftingItemNamePreview", true));
    public static final OptionBoolean USE_RANDOM_PITCH =
            (OptionBoolean)
                    GameSettings.register(new OptionBoolean("legacyui.useRandomPitch", false));
    public static final OptionColor GUI_PROMPT_COLOR =
            (OptionColor)
                    GameSettings.register(
                            new OptionColor(
                                    "legacyui.guiPromptColor", new Color().setARGB(16777215)));
    public static final OptionColor HIGHLIGHT_COLOR =
            (OptionColor)
                    GameSettings.register(
                            new OptionColor(
                                    "legacyui.highlightColor", new Color().setARGB(16711680)));
    public static final OptionColor GUI_BACKGROUND_COLOR =
            (OptionColor)
                    GameSettings.register(
                            new OptionColor(
                                    "legacyui.guiBackgroundColor",
                                    new Color().setARGB(-1877995504)));
    public static final OptionEnum<ControllerType> GUI_CONTROLLER_TYPE =
            (OptionEnum<ControllerType>)
                    GameSettings.register(
                            new OptionEnum(
                                    "legacyui.guiControllerType",
                                    ControllerType.class,
                                    ControllerType.GENERIC));
    public static final OptionBoolean ENABLE_PANORAMA =
            (OptionBoolean)
                    GameSettings.register(new OptionBoolean("legacyui.enablePanorama", true));
    public static final OptionEnum<PanoramaSource> PANORAMA_SOURCE =
            (OptionEnum<PanoramaSource>)
                    GameSettings.register(
                            new OptionEnum(
                                    "legacyui.panoramaSource",
                                    PanoramaSource.class,
                                    PanoramaSource.LEGACY));
    public static final OptionEnum<LegacyPanoramaVersion> LEGACY_PANORAMA_VERSION =
            (OptionEnum<LegacyPanoramaVersion>)
                    GameSettings.register(
                            new OptionEnum(
                                    "legacyui.legacyPanoramaVersion",
                                    LegacyPanoramaVersion.class,
                                    LegacyPanoramaVersion.RANDOM));
    public static final OptionEnum<PanoramaTime> LEGACY_PANORAMA_TIME =
            (OptionEnum<PanoramaTime>)
                    GameSettings.register(
                            new OptionEnum(
                                    "legacyui.legacyPanoramaTime",
                                    PanoramaTime.class,
                                    PanoramaTime.RANDOM));
    public static final OptionRange PANORAMA_SCROLL_LENGTH =
            (OptionRange)
                    GameSettings.register(
                            (OptionRange)
                                    new OptionRange("legacyui.panoramaSpeed", 3, 12)
                                            .withDisplayStringProvider(
                                                    (mc, i18n, option) ->
                                                            ((Integer) option.value + 1) * 15
                                                                    + " "
                                                                    + i18n.translateKey(
                                                                            "options.legacyui.panoramaSpeed.unit")));
    public static final OptionFloat MAIN_MENU_BRIGHTNESS =
            (OptionFloat)
                    GameSettings.register(new OptionFloat("legacyui.mainMenuBrightness", 1.0F));
    public static final OptionBoolean COORDS_ON_MAPS =
            (OptionBoolean) GameSettings.register(new OptionBoolean("legacyui.coordsOnMaps", true));
    public static final OptionBoolean SORT_CRAFTABLE_FIRST =
            (OptionBoolean)
                    GameSettings.register(new OptionBoolean("legacyui.sortCraftableFirst", true));
    public static final OptionBoolean FORCE_BUTTON_PROMPTS =
            (OptionBoolean)
                    GameSettings.register(new OptionBoolean("legacyui.forceButtonPrompts", false));
    public static final OptionFloat MENU_SCALE =
            (OptionFloat)
                    GameSettings.register(
                            (OptionFloat)
                                    new OptionFloat("legacyui.menuScale", 0.5F)
                                            .withDisplayStringProvider(
                                                    (mc, i18n, option) ->
                                                            Math.round(getMenuScale() * 100.0F)
                                                                    + "%"));
    public static final OptionFloat CONTAINER_SCALE =
            (OptionFloat)
                    GameSettings.register(
                            (OptionFloat)
                                    new OptionFloat("legacyui.containerScale", 0.5F)
                                            .withDisplayStringProvider(
                                                    (mc, i18n, option) ->
                                                            Math.round(getContainerScale() * 100.0F)
                                                                    + "%"));
    public static final OptionFloat LOGO_SCALE =
            (OptionFloat)
                    GameSettings.register(
                            (OptionFloat)
                                    new OptionFloat("legacyui.logoScale", 0.5F)
                                            .withDisplayStringProvider(
                                                    (mc, i18n, option) ->
                                                            Math.round(getLogoScale() * 100.0F)
                                                                    + "%"));
    public static final OptionBoolean HIDE_TOASTS =
            (OptionBoolean) GameSettings.register(new OptionBoolean("legacyui.hideToasts", true));
    public static final OptionBoolean ENABLE_LEGACY_INTRO =
            (OptionBoolean)
                    GameSettings.register(new OptionBoolean("legacyui.enableLegacyIntro", true));
    public static final OptionBoolean ENABLE_INTRO_MUSIC =
            (OptionBoolean)
                    GameSettings.register(new OptionBoolean("legacyui.enableIntroMusic", true));
    public static final OptionEnum<IntroSong> INTRO_SONG =
            (OptionEnum<IntroSong>)
                    GameSettings.register(
                            new OptionEnum(
                                    "legacyui.introSong", IntroSong.class, IntroSong.MOOG_CITY_2));
    public static final OptionBoolean ENABLE_CONSOLE_MENUS =
            (OptionBoolean)
                    GameSettings.register(new OptionBoolean("legacyui.enableConsoleMenus", true));
    public static final OptionBoolean SHOW_MAIN_MENU_EXTRAS =
            (OptionBoolean)
                    GameSettings.register(new OptionBoolean("legacyui.showMainMenuExtras", false));
    public static final OptionBoolean FORCE_LEGACY_TOOLTIP =
            (OptionBoolean)
                    GameSettings.register(new OptionBoolean("legacyui.forceLegacyTooltip", false));
    public static final OptionBoolean ENABLE_PAPER_DOLL =
            (OptionBoolean)
                    GameSettings.register(new OptionBoolean("legacyui.enablePaperDoll", false));
    public static final OptionBoolean PAPER_DOLL_NO_PITCH =
            (OptionBoolean)
                    GameSettings.register(new OptionBoolean("legacyui.paperDollNoPitch", false));
    public static final OptionFloat PAPER_DOLL_SIZE =
            (OptionFloat)
                    GameSettings.register(
                            (OptionFloat)
                                    new OptionFloat("legacyui.paperDollSize", 0.5F)
                                            .withDisplayStringProvider(
                                                    (mc, i18n, option) ->
                                                            Math.round(getPaperDollScale() * 100.0F)
                                                                    + "%"));
    public static final OptionFloat PAPER_DOLL_LINGER =
            (OptionFloat)
                    GameSettings.register(
                            (OptionFloat)
                                    new OptionFloat("legacyui.paperDollLinger", 0.25F)
                                            .withDisplayStringProvider(
                                                    (mc, i18n, option) ->
                                                            String.format(
                                                                            "%.1f",
                                                                            getPaperDollLingerSeconds())
                                                                    + " "
                                                                    + i18n.translateKey(
                                                                            "options.legacyui.hudFadeout.unit")));
    public static final OptionBoolean DOUBLE_JUMP_FLY =
            (OptionBoolean)
                    GameSettings.register(new OptionBoolean("legacyui.doubleJumpFly", true));
    public static final OptionBoolean ENABLE_HUD_FADEOUT =
            (OptionBoolean)
                    GameSettings.register(new OptionBoolean("legacyui.enableHUDFadeout", true));
    public static final OptionFloat HUD_FADEOUT_DELAY =
            (OptionFloat)
                    GameSettings.register(
                            (OptionFloat)
                                    new OptionFloat("legacyui.hudFadeoutDelay", 0.5F)
                                            .withDisplayStringProvider(
                                                    (mc, i18n, option) ->
                                                            String.format(
                                                                            "%.1f",
                                                                            (Float) option.value
                                                                                    * 10.0F)
                                                                    + " "
                                                                    + i18n.translateKey(
                                                                            "options.legacyui.hudFadeout.unit")));
    public static final OptionFloat HUD_FADEOUT_ALPHA =
            (OptionFloat) GameSettings.register(new OptionFloat("legacyui.hudFadeoutAlpha", 0.2F));

    public static float getMenuScale() {
        return 0.7F + 0.3F * (float) Math.round((Float) MENU_SCALE.value * 20.0F) / 20.0F;
    }

    public static float getContainerScale() {
        return 0.5F + (float) Math.round((Float) CONTAINER_SCALE.value * 20.0F) / 20.0F;
    }

    public static float getLogoScale() {
        return 0.5F + (float) Math.round((Float) LOGO_SCALE.value * 20.0F) / 20.0F;
    }

    public static float getPaperDollScale() {
        return 0.5F + (float) Math.round((Float) PAPER_DOLL_SIZE.value * 20.0F) / 20.0F;
    }

    public static float getPaperDollLingerSeconds() {
        return (float) Math.round((Float) PAPER_DOLL_LINGER.value * 20.0F) / 10.0F;
    }

    private LegacySettings() {}

    public static String guiTexture(String baseName) {
        String suffix = (Boolean) ENABLE_LEGACY_DARK_MODE.value ? "_dark" : "";
        return "/assets/legacyui/textures/gui/" + baseName + suffix + ".png";
    }

    public static int guiTextColor() {
        return (Boolean) ENABLE_LEGACY_DARK_MODE.value ? 12632256 : 4210752;
    }

    public static void init() {
        ControllerMapping.init();
        GameSettings.CONTROLLER_SWAP_AB.addOnChangeCallback((mc, option) -> applyControllerSwaps());
        GameSettings.CONTROLLER_SWAP_XY.addOnChangeCallback((mc, option) -> applyControllerSwaps());
        MENU_SCALE.addOnChangeCallback(
                (mc, option) -> {
                    if (mc.currentScreen != null) {
                        mc.resize();
                    }
                });
        CONTAINER_SCALE.addOnChangeCallback(
                (mc, option) -> {
                    if (mc.currentScreen != null) {
                        mc.resize();
                    }
                });
        LOGO_SCALE.addOnChangeCallback(
                (mc, option) -> {
                    if (mc.currentScreen != null) {
                        mc.resize();
                    }
                });
    }

    private static void applyControllerSwaps() {
        if (InputHandler.controllers != null) {
            boolean swapAB = (Boolean) GameSettings.CONTROLLER_SWAP_AB.value;
            boolean swapXY = (Boolean) GameSettings.CONTROLLER_SWAP_XY.value;

            for (ControllerInput controller : InputHandler.controllers) {
                if (controller != null) {
                    controller.buttonA.button = swapAB ? 1 : 0;
                    controller.buttonB.button = swapAB ? 0 : 1;
                    controller.buttonX.button = swapXY ? 3 : 2;
                    controller.buttonY.button = swapXY ? 2 : 3;
                }
            }
        }
    }
}
