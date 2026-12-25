package useless.legacyui.gui.screens;

import net.minecraft.client.gui.ButtonElement;
import net.minecraft.client.gui.TexturedButtonElement;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.core.lang.I18n;

import useless.legacyui.gui.containers.LegacyContainerFlag;
import useless.legacyui.gui.elements.GuiButtonPrompt;
import useless.legacyui.settings.LegacySettings;

import java.util.ArrayList;
import java.util.List;

/**
 * Palette and tool strip of the legacy flag editor: the dye button row with its page buttons, the
 * tool buttons, and the drawing of the strip, the colour slots and the dye selection cursor.
 *
 * <p>The widgets stay reachable from {@link GuiLegacyFlag} because the screen dispatches clicks and
 * toggles their enabled state.
 */
public class FlagToolStrip {
    private final GuiLegacyFlag screen;
    TexturedButtonElement[] toolBtns;
    TexturedButtonElement eraseButton;
    ButtonElement buttonRight;
    ButtonElement buttonLeft;
    ButtonElement[] dyeButtons;
    public List<GuiButtonPrompt> promptsDraw = new ArrayList<>();
    public List<GuiButtonPrompt> promptsSelect = new ArrayList<>();
    public I18n translator = I18n.getInstance();

    public FlagToolStrip(GuiLegacyFlag screen) {
        this.screen = screen;
    }

    public List<ButtonElement> initWidgets(int GUIx, int GUIy, int activeTool) {
        List<ButtonElement> buttons = new ArrayList<>();
        this.toolBtns = new TexturedButtonElement[6];

        for (int i = 0; i < 6; i++) {
            this.toolBtns[i] =
                    new TexturedButtonElement(
                            i,
                            LegacySettings.guiTexture("legacyflag"),
                            GUIx + 12 + 23 * i,
                            GUIy + 12,
                            20 * i,
                            196,
                            20,
                            20);
            this.toolBtns[i].mute();
            if (i == activeTool) {
                this.toolBtns[i].enabled = false;
            }

            buttons.add(this.toolBtns[i]);
        }

        this.eraseButton =
                new TexturedButtonElement(
                        6,
                        LegacySettings.guiTexture("legacyflag"),
                        GUIx + 128,
                        GUIy + 118,
                        120,
                        196,
                        18,
                        18);
        this.eraseButton.mute();
        buttons.add(this.eraseButton);
        this.dyeButtons = new ButtonElement[6];

        for (int i = 0; i < this.dyeButtons.length; i++) {
            this.dyeButtons[i] =
                    new ButtonElement(10 + i, GUIx + 14 + 18 * i, GUIy + 37, 18, 18, "");
            this.dyeButtons[i].mute();
            this.dyeButtons[i].visible = false;
            buttons.add(this.dyeButtons[i]);
        }

        this.buttonRight = new ButtonElement(30, GUIx + 122, GUIy + 37, 11, 18, "");
        this.buttonRight.visible = false;
        buttons.add(this.buttonRight);
        this.buttonLeft = new ButtonElement(31, GUIx + 3, GUIy + 37, 11, 18, "");
        this.buttonLeft.visible = false;
        buttons.add(this.buttonLeft);
        return buttons;
    }

    public void buildPrompts() {
        this.promptsDraw.clear();
        this.promptsDraw.add(
                new GuiButtonPrompt(
                        101,
                        50,
                        this.screen.height - 30,
                        3,
                        this.translator.translateKey("legacyui.prompt.draw"),
                        new int[] {0}));
        this.promptsDraw.add(
                new GuiButtonPrompt(
                        102,
                        this.promptsDraw.get(0).xPosition + this.promptsDraw.get(0).width + 3,
                        this.screen.height - 30,
                        3,
                        this.translator.translateKey("legacyui.prompt.back"),
                        new int[] {1}));
        this.promptsDraw.add(
                new GuiButtonPrompt(
                        103,
                        this.promptsDraw.get(1).xPosition + this.promptsDraw.get(1).width + 3,
                        this.screen.height - 30,
                        3,
                        this.translator.translateKey("legacyui.prompt.pickcolor"),
                        new int[] {3}));
        this.promptsDraw.add(
                new GuiButtonPrompt(
                        104,
                        this.promptsDraw.get(2).xPosition + this.promptsDraw.get(2).width + 3,
                        this.screen.height - 30,
                        3,
                        this.translator.translateKey("legacyui.prompt.colorselect"),
                        new int[] {9, 10}));
        this.promptsDraw.add(
                new GuiButtonPrompt(
                        105,
                        this.promptsDraw.get(3).xPosition + this.promptsDraw.get(3).width + 3,
                        this.screen.height - 30,
                        3,
                        this.translator.translateKey("legacyui.prompt.toolselect"),
                        new int[] {11, 12}));
        this.promptsSelect.clear();
        this.promptsSelect.add(
                new GuiButtonPrompt(
                        101,
                        50,
                        this.screen.height - 30,
                        3,
                        this.translator.translateKey("legacyui.prompt.select"),
                        new int[] {0}));
        this.promptsSelect.add(
                new GuiButtonPrompt(
                        102,
                        this.promptsSelect.get(0).xPosition + this.promptsSelect.get(0).width + 3,
                        this.screen.height - 30,
                        3,
                        this.translator.translateKey("legacyui.prompt.back"),
                        new int[] {1}));
        this.promptsSelect.add(
                new GuiButtonPrompt(
                        103,
                        this.promptsSelect.get(1).xPosition + this.promptsSelect.get(1).width + 3,
                        this.screen.height - 30,
                        3,
                        this.translator.translateKey("legacyui.prompt.pickdraw"),
                        new int[] {3}));
        this.promptsSelect.add(
                new GuiButtonPrompt(
                        104,
                        this.promptsSelect.get(2).xPosition + this.promptsSelect.get(2).width + 3,
                        this.screen.height - 30,
                        3,
                        this.translator.translateKey("legacyui.prompt.colorselect"),
                        new int[] {9, 10}));
        this.promptsSelect.add(
                new GuiButtonPrompt(
                        105,
                        this.promptsSelect.get(3).xPosition + this.promptsSelect.get(3).width + 3,
                        this.screen.height - 30,
                        3,
                        this.translator.translateKey("legacyui.prompt.toolselect"),
                        new int[] {11, 12}));
    }

    public void drawBackground(int GUIx, int GUIy) {
        this.screen.mc.textureManager.loadTexture(LegacySettings.guiTexture("legacyflag")).bind();
        GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.screen.drawTexturedModalRect(GUIx, GUIy, 0, 0, this.screen.xSize, this.screen.ySize);
        if (LegacyContainerFlag.dyesMetaAtSlot.size() > 6) {
            this.screen.drawTexturedModalRect(GUIx + 124, GUIy + 42, 143, 196, 5, 9);
            this.screen.drawTexturedModalRect(GUIx + 7, GUIy + 42, 138, 196, 5, 9);
        }

        int textX = 148;
        if (FlagUiState.get().getSelectedColor() == 0) {
            this.screen.drawStringShadow(this.screen.fontRenderer, "1", GUIx + 148, GUIy + 66, -1);
        } else {
            this.screen.drawStringNoShadow(
                    this.screen.fontRenderer, "1", GUIx + 148, GUIy + 66, -8421505);
        }

        if (FlagUiState.get().getSelectedColor() == 1) {
            this.screen.drawStringShadow(this.screen.fontRenderer, "2", GUIx + 148, GUIy + 85, -1);
        } else {
            this.screen.drawStringNoShadow(
                    this.screen.fontRenderer, "2", GUIx + 148, GUIy + 85, -8421505);
        }

        if (FlagUiState.get().getSelectedColor() == 2) {
            this.screen.drawStringShadow(this.screen.fontRenderer, "3", GUIx + 148, GUIy + 104, -1);
        } else {
            this.screen.drawStringNoShadow(
                    this.screen.fontRenderer, "3", GUIx + 148, GUIy + 104, -8421505);
        }

        if (FlagUiState.get().getSelectedColor() == 3) {
            this.screen.drawStringShadow(this.screen.fontRenderer, "4", GUIx + 148, GUIy + 123, -1);
        } else {
            this.screen.drawStringNoShadow(
                    this.screen.fontRenderer, "4", GUIx + 148, GUIy + 123, -8421505);
        }
    }

    public void drawSelectionCursor() {
        this.screen.mc.textureManager.loadTexture(LegacySettings.guiTexture("legacyflag")).bind();
        GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.screen.drawTexturedModalRect(
                11 + 18 * FlagUiState.get().getCursorX(), 34, 138, 232, 24, 24);
    }
}
