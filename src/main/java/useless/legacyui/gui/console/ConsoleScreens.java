package useless.legacyui.gui.console;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ButtonElement;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.render.renderer.BlendFactor;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.State;

import org.lwjgl.opengl.GL11;

import useless.legacyui.gui.Draw;
import useless.legacyui.gui.Panorama;
import useless.legacyui.settings.LegacySettings;

import java.util.List;

public final class ConsoleScreens {
    public static final int BUTTON_WIDTH = 225;
    public static final int BUTTON_HEIGHT = 20;
    public static final int BUTTON_PITCH = 24;
    public static final int PROMPT_AREA = 34;
    public static final String LOGO_TEXTURE =
            "/assets/legacyui/textures/gui/title/betterthanlegacy.png";
    public static final int LOGO_Y = 23;

    private ConsoleScreens() {}

    public static int logoWidth() {
        return Math.round(256.0F * LegacySettings.getLogoScale());
    }

    public static int logoHeight() {
        return Math.round((float) logoWidth() * 139.0F / 569.0F);
    }

    public static int logoBottom() {
        return 23 + logoHeight() + 6;
    }

    public static void renderMenuBackground(Screen screen) {
        if (screen.mc.currentWorld == null
                && (Boolean) LegacySettings.ENABLE_PANORAMA.value
                && Panorama.currentPano != null
                && !(Boolean) GameSettings.ALPHA_MENU.value) {
            Panorama.drawPanorama(screen);
        } else if (screen.mc.currentWorld == null
                && !(Boolean) GameSettings.ALPHA_MENU.value
                && screen.mc.mainMenuBackground.isEnabled()) {
            Panorama.drawMainMenuBackground(screen);
        } else {
            screen.renderBackground();
        }
    }

    public static void drawLogo(Gui gui, int centerX, int y) {
        Minecraft.getMinecraft()
                .textureManager
                .loadTexture("/assets/legacyui/textures/gui/title/betterthanlegacy.png")
                .bind();
        GL11.glTexParameteri(3553, 10242, 33071);
        GL11.glTexParameteri(3553, 10243, 33071);
        GLRenderer.enableState(State.BLEND);
        GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA);
        GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        Draw.drawTexturedStretched(
                gui,
                (double) centerX - (double) logoWidth() / 2.0,
                (double) y,
                (double) logoWidth(),
                (double) logoHeight(),
                0.0,
                0.0,
                1.0,
                1.0,
                1.0);
    }

    public static ButtonElement findButton(Screen screen, int id) {
        for (ButtonElement button : screen.buttons) {
            if (button.id == id) {
                return button;
            }
        }

        return null;
    }

    public static void layoutColumn(
            Screen screen, List<ButtonElement> column, int preferredTop, int minTop) {
        int pitch = 24;
        int available = screen.height - 34 - minTop;
        if (column.size() * pitch > available) {
            pitch = Math.max(21, available / Math.max(1, column.size()));
        }

        int top =
                Math.max(
                        minTop, Math.min(preferredTop, screen.height - 34 - column.size() * pitch));
        int width = Math.min(225, screen.width - 16);

        for (int i = 0; i < column.size(); i++) {
            ButtonElement button = column.get(i);
            button.xPosition = (screen.width - width) / 2;
            button.yPosition = top + i * pitch;
            button.width = width;
            button.height = 20;
        }
    }
}
