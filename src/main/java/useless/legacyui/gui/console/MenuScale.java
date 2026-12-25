package useless.legacyui.gui.console;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.ScreenMainMenu;
import net.minecraft.client.gui.ScreenPause;
import net.minecraft.client.gui.container.ScreenContainerAbstract;

import useless.legacyui.settings.LegacySettings;

public final class MenuScale {
    private MenuScale() {}

    public static float get() {
        return LegacySettings.getMenuScale();
    }

    public static float get(Screen screen) {
        return screen instanceof ScreenContainerAbstract
                ? LegacySettings.getContainerScale()
                : get();
    }

    public static boolean isScaled(Screen screen) {
        if (screen == null || Math.abs(get(screen) - 1.0F) < 0.001F) {
            return false;
        } else {
            return !(screen instanceof GuiConsolePanelScreen)
                            && !(screen instanceof GuiConsoleOptions)
                            && !(screen instanceof ScreenContainerAbstract)
                    ? (Boolean) LegacySettings.ENABLE_CONSOLE_MENUS.value
                            && (screen instanceof ScreenMainMenu || screen instanceof ScreenPause)
                    : true;
        }
    }

    public static boolean isCurrentScaled() {
        return isScaled(Minecraft.getMinecraft().currentScreen);
    }

    public static int toVirtual(Screen screen, int size) {
        return Math.round((float) size / get(screen));
    }
}
