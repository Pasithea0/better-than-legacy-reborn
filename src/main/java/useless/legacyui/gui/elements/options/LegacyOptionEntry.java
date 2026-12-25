package useless.legacyui.gui.elements.options;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.render.font.FontRenderer;
import net.minecraft.client.render.renderer.BlendFactor;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.State;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;

import useless.legacyui.gui.Draw;
import useless.legacyui.settings.LegacySettings;

public abstract class LegacyOptionEntry extends Gui {
    public static final int HEIGHT = 20;
    public static final double TEX_SCALE = 0.00390625;
    public static final int INSET_U = 32;
    public static final int BUTTON_U = 48;
    public static final int BUTTON_HOVER_U = 64;
    public static final int CHECK_U = 80;
    public static final int FOCUS_U = 96;
    public static final String BUTTON = "minecraft:gui/widgets/button/button";
    public static final String BUTTON_HIGHLIGHTED =
            "minecraft:gui/widgets/button/button_highlighted";
    public static final String BUTTON_DISABLED = "minecraft:gui/widgets/button/button_disabled";
    public static final String SLIDER_BACKGROUND = "minecraft:gui/widgets/slider/slider_background";
    public static final String SLIDER = "minecraft:gui/widgets/slider/slider";
    public static final String SLIDER_HIGHLIGHTED =
            "minecraft:gui/widgets/slider/slider_highlighted";
    public static final String SLIDER_DISABLED = "minecraft:gui/widgets/slider/slider_disabled";
    protected final Minecraft mc = Minecraft.getMinecraft();
    public int x;
    public int y;
    public int width;
    public int height = 20;
    public int indent = 0;

    public static void bindTexture() {
        Minecraft.getMinecraft()
                .textureManager
                .loadTexture(LegacySettings.guiTexture("legacysettings"))
                .bind();
        GLRenderer.enableState(State.BLEND);
        GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA);
        GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public boolean isFocusable() {
        return true;
    }

    public boolean isEnabled() {
        return true;
    }

    public boolean isHovered(int mouseX, int mouseY) {
        return mouseX >= this.x
                && mouseX < this.x + this.width
                && mouseY >= this.y
                && mouseY < this.y + this.height;
    }

    public abstract void render(int var1, int var2, boolean var3);

    public boolean activate() {
        return false;
    }

    public boolean adjust(int direction) {
        return false;
    }

    public boolean mouseClicked(int mouseX, int mouseY) {
        return this.activate();
    }

    public boolean isDraggable() {
        return false;
    }

    public void mouseDragged(int mouseX, int mouseY) {}

    public void onFocusLost() {}

    public boolean secondaryAction() {
        return false;
    }

    protected FontRenderer font() {
        return this.mc.font;
    }

    protected void drawWidget(
            String sprite, int widgetX, int widgetY, int widgetWidth, int widgetHeight) {
        GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.drawGuiIcon(
                widgetX, widgetY, widgetWidth, widgetHeight, TextureRegistry.getTexture(sprite));
    }

    protected void drawButtonBackground(boolean focused) {
        this.drawWidget(
                !this.isEnabled()
                        ? "minecraft:gui/widgets/button/button_disabled"
                        : (focused
                                ? "minecraft:gui/widgets/button/button_highlighted"
                                : "minecraft:gui/widgets/button/button"),
                this.x,
                this.y,
                this.width,
                this.height);
    }

    protected int textColor(boolean focused) {
        return !this.isEnabled() ? 10526880 : (focused ? 16777120 : 14737632);
    }

    protected void drawFocusFrame() {
        bindTexture();
        Draw.drawNineSlice(
                this,
                this.x - 2,
                this.y - 2,
                this.width + 4,
                this.height + 4,
                96,
                0,
                16,
                16,
                2,
                0.00390625);
    }
}
