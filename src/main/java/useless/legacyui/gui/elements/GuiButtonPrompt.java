package useless.legacyui.gui.elements;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.input.InputType;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.render.font.FontRenderer;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.core.util.helper.Color;

import useless.legacyui.controller.ControllerActivity;
import useless.legacyui.gui.Draw;
import useless.legacyui.settings.ControllerType;
import useless.legacyui.settings.LegacySettings;

public class GuiButtonPrompt extends GuiRegion implements GuiElement {
    public static final int A = 0;
    public static final int B = 1;
    public static final int X = 2;
    public static final int Y = 3;
    public static final int SELECT = 4;
    public static final int HOME = 5;
    public static final int START = 6;
    public static final int STICK_LEFT = 7;
    public static final int STICK_RIGHT = 8;
    public static final int LEFT_BUMPER = 9;
    public static final int RIGHT_BUMPER = 10;
    public static final int LEFT_TRIGGER = 11;
    public static final int RIGHT_TRIGGER = 12;
    public static final int DPAD_UP = 13;
    public static final int DPAD_DOWN = 14;
    public static final int DPAD_LEFT = 15;
    public static final int DPAD_RIGHT = 16;
    public static final int TOUCHPAD = 17;
    private static final int buttonAtlasWidth = 256;
    private final FontRenderer fontRenderer = Minecraft.getMinecraft().font;
    public String prompt;
    public int[] buttonCoordinates;
    public int spacing;

    public GuiButtonPrompt(
            int id,
            int xPosition,
            int yPosition,
            int spacing,
            String prompt,
            int[] buttonCoordinates) {
        super(id, xPosition, yPosition, 0, 0);
        this.prompt = prompt;
        this.buttonCoordinates = buttonCoordinates;
        this.spacing = spacing;
        this.width =
                buttonCoordinates.length * 13
                        + spacing * buttonCoordinates.length
                        + this.fontRenderer.stringWidth(prompt);
        this.height = 13;
    }

    private static int physicalButton(int button) {
        if ((Boolean) GameSettings.CONTROLLER_SWAP_AB.value) {
            if (button == 0) {
                return 1;
            }

            if (button == 1) {
                return 0;
            }
        }

        if ((Boolean) GameSettings.CONTROLLER_SWAP_XY.value) {
            if (button == 2) {
                return 3;
            }

            if (button == 3) {
                return 2;
            }
        }

        return button;
    }

    public void drawPrompt(Minecraft minecraft, int mouseX, int mouseY) {
        if ((Boolean) LegacySettings.FORCE_BUTTON_PROMPTS.value
                || minecraft.inputType == InputType.CONTROLLER
                || ControllerActivity.isStartupControllerMode()) {
            GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            minecraft
                    .textureManager
                    .loadTexture("/assets/legacyui/textures/gui/controller/buttons.png")
                    .bind();
            int v = ((ControllerType) LegacySettings.GUI_CONTROLLER_TYPE.value).index() * 13;

            for (int i = 0; i < this.buttonCoordinates.length; i++) {
                int u = physicalButton(this.buttonCoordinates[i]) * 13;
                Draw.drawTexturedModalRect(
                        this,
                        (double) (this.xPosition + (13 + this.spacing) * i),
                        (double) this.yPosition,
                        (double) u,
                        (double) v,
                        13.0,
                        13.0,
                        0.00390625);
            }

            this.fontRenderer
                    .render(
                            this.prompt,
                            this.xPosition + (13 + this.spacing) * this.buttonCoordinates.length,
                            this.yPosition + 2)
                    .setColor(((Color) LegacySettings.GUI_PROMPT_COLOR.value).value)
                    .call();
        }
    }
}
