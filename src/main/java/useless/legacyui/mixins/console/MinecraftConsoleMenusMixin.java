package useless.legacyui.mixins.console;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.ScreenCreateWorld;
import net.minecraft.client.gui.ScreenPause;
import net.minecraft.client.gui.ScreenSelectWorld;
import net.minecraft.client.gui.ScreenStats;
import net.minecraft.client.gui.achievements.ScreenAchievements;
import net.minecraft.client.gui.options.ScreenOptions;
import net.minecraft.client.gui.options.data.OptionsPage;
import net.minecraft.client.gui.options.data.OptionsPages;
import net.minecraft.client.gui.server.ScreenSelectServer;
import net.minecraft.client.input.controller.Button;
import net.minecraft.client.input.controller.ControllerInput;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.gui.console.ConsoleNavigator;
import useless.legacyui.gui.console.ConsoleOptionsAdapter;
import useless.legacyui.gui.console.GuiConsoleAchievements;
import useless.legacyui.gui.console.GuiConsoleCreateWorld;
import useless.legacyui.gui.console.GuiConsoleLanguage;
import useless.legacyui.gui.console.GuiConsoleOptions;
import useless.legacyui.gui.console.GuiConsoleOptionsPage;
import useless.legacyui.gui.console.GuiConsolePacks;
import useless.legacyui.gui.console.GuiConsolePlayGame;
import useless.legacyui.gui.console.GuiConsoleStats;
import useless.legacyui.gui.console.IConsoleScreenOptions;
import useless.legacyui.gui.console.WorldThumbnails;
import useless.legacyui.settings.LegacySettings;

@Mixin(
        value = {Minecraft.class},
        remap = false)
public class MinecraftConsoleMenusMixin {
    @Shadow public ControllerInput controllerInput;

    @Inject(
            method = {"displayScreen"},
            at = {@At("HEAD")})
    private void legacyui$releaseCursor(Screen screen, CallbackInfo ci) {
        ConsoleNavigator.releaseCursor(this.controllerInput);
        if (screen == null && this.controllerInput != null) {
            for (Button button : this.controllerInput.buttons) {
                if (button.isPressed()) {
                    button.cancelButtonPress();
                }
            }
        }

        Minecraft mc = (Minecraft) (Object) this;
        if (screen instanceof ScreenPause && mc.currentScreen == null && mc.currentWorld != null) {
            WorldThumbnails.requestCapture();
        }
    }

    @ModifyVariable(
            method = {"displayScreen"},
            at = @At("HEAD"),
            argsOnly = true)
    private Screen legacyui$useConsoleMenus(Screen screen) {
        if (screen == null || !(Boolean) LegacySettings.ENABLE_CONSOLE_MENUS.value) {
            return screen;
        } else if (screen instanceof ScreenOptions) {
            return legacyui$consoleOptions((ScreenOptions) screen);
        } else if (screen instanceof ScreenSelectWorld) {
            return new GuiConsolePlayGame(screen.getParentScreen(), 0, null);
        } else if (screen instanceof ScreenSelectServer) {
            return new GuiConsolePlayGame(screen.getParentScreen(), 2, (ScreenSelectServer) screen);
        } else if (screen instanceof ScreenAchievements) {
            return new GuiConsoleAchievements(
                    ((ScreenAchievementsAccessor) screen).legacyui$getAchievementsParent(),
                    ((Minecraft) (Object) this).statsCounter);
        } else if (screen instanceof ScreenStats) {
            return new GuiConsoleStats(
                    ((ScreenStatsAccessor) screen).legacyui$getStatsParent(),
                    ((Minecraft) (Object) this).statsCounter);
        } else {
            return (Screen)
                    (screen instanceof ScreenCreateWorld
                            ? new GuiConsoleCreateWorld(screen.getParentScreen())
                            : screen);
        }
    }

    private static Screen legacyui$consoleOptions(ScreenOptions screen) {
        IConsoleScreenOptions options = (IConsoleScreenOptions) screen;
        if (options.legacyui$isClassic()) {
            return screen;
        } else if (options.legacyui$isOverview()) {
            return new GuiConsoleOptions(screen.getParentScreen());
        } else {
            OptionsPage page = options.legacyui$getSelectedPage();
            if (page == OptionsPages.LANGUAGE) {
                return new GuiConsoleLanguage(screen.getParentScreen());
            } else if (page == OptionsPages.ASSET_PACKS) {
                return new GuiConsolePacks(screen.getParentScreen());
            } else {
                return (Screen)
                        (page != null && ConsoleOptionsAdapter.isConvertible(page)
                                ? new GuiConsoleOptionsPage(screen.getParentScreen(), page)
                                : screen);
            }
        }
    }
}
