package useless.legacyui.gui.screens;

import net.minecraft.client.gui.ButtonElement;
import net.minecraft.client.gui.DrawableSurfaceElement;
import net.minecraft.client.gui.TexturedButtonElement;
import net.minecraft.client.gui.container.ScreenContainerAbstract;
import net.minecraft.client.gui.drawing.DrawableEditor;
import net.minecraft.client.gui.drawing.IDrawableSurface;
import net.minecraft.client.input.InputType;
import net.minecraft.client.input.controller.ControllerInput;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.util.helper.Colors;
import net.minecraft.core.block.entity.TileEntityFlag;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;
import net.minecraft.core.lang.I18n;
import net.minecraft.core.net.command.TextFormatting;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.core.util.helper.MathHelper;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import useless.legacyui.LegacySounds;
import useless.legacyui.gui.ControllerNavigable;
import useless.legacyui.gui.containers.LegacyContainerFlag;
import useless.legacyui.gui.elements.GuiButtonPrompt;
import useless.legacyui.gui.elements.GuiRegion;
import useless.legacyui.helper.ArrayHelper;
import useless.legacyui.helper.KeyboardHelper;
import useless.legacyui.helper.RepeatInputHandler;
import useless.legacyui.settings.LegacySettings;

import java.util.ArrayList;
import java.util.List;

public class GuiLegacyFlag extends ScreenContainerAbstract
        implements IDrawableSurface<Byte>, ControllerNavigable {
    private final TileEntityFlag tileEntity;
    private final int CANVAS_SCALE = 4;
    private final int CANVAS_WIDTH = 24;
    private final int CANVAS_HEIGHT = 16;
    private int xLast = 0;
    private int yLast = 0;
    private int mouseButton;
    private boolean isDrawing = false;
    private int canvasX = 0;
    private int canvasY = 0;
    private final DrawableEditor<Byte> flagSurfaceEditor;
    private final DrawableEditor<Byte> drawOverlaySurfaceEditor;
    private TexturedButtonElement[] toolBtns;
    private TexturedButtonElement eraseButton;
    private ButtonElement buttonRight;
    private ButtonElement buttonLeft;
    private int activeTool = 0;
    DrawableSurfaceElement flagSurface;
    DrawableSurfaceElement drawOverlaySurface;
    private final LegacyContainerFlag containerFlag;
    private int GUIx;
    private int GUIy;
    protected ButtonElement[] dyeButtons;
    protected GuiRegion flagRegion;
    private int pixelX = 0;
    private int pixelY = 0;
    public List<GuiButtonPrompt> promptsDraw = new ArrayList<>();
    public List<GuiButtonPrompt> promptsSelect = new ArrayList<>();
    public I18n translator = I18n.getInstance();

    public GuiLegacyFlag(Player player, TileEntityFlag flagTileEntity) {
        super(new LegacyContainerFlag(player.inventory, flagTileEntity));
        this.containerFlag = (LegacyContainerFlag) this.inventorySlots;
        this.tileEntity = flagTileEntity;
        this.xSize = 159;
        this.ySize = 148;
        flagTileEntity.owner = player.uuid;
        this.flagSurface = new DrawableSurfaceElement(24, 16, 4, flagTileEntity.flagColors);
        this.flagSurfaceEditor = new DrawableEditor(this.flagSurface);
        this.drawOverlaySurface = new DrawableSurfaceElement(24, 16, 4);
        this.drawOverlaySurfaceEditor = new DrawableEditor(this.drawOverlaySurface);
    }

    public void init() {
        this.GUIx = (this.width - this.xSize) / 2;
        this.GUIy = (this.height - this.ySize) / 2;
        this.canvasX = this.GUIx + 20;
        this.canvasY = this.GUIy + 66;
        super.init();
        this.buttons.clear();
        this.toolBtns = new TexturedButtonElement[6];

        for (int i = 0; i < 6; i++) {
            this.toolBtns[i] =
                    new TexturedButtonElement(
                            i,
                            LegacySettings.guiTexture("legacyflag"),
                            this.GUIx + 12 + 23 * i,
                            this.GUIy + 12,
                            20 * i,
                            196,
                            20,
                            20);
            this.toolBtns[i].mute();
            if (i == this.activeTool) {
                this.toolBtns[i].enabled = false;
            }

            this.buttons.add(this.toolBtns[i]);
        }

        this.eraseButton =
                new TexturedButtonElement(
                        6,
                        LegacySettings.guiTexture("legacyflag"),
                        this.GUIx + 128,
                        this.GUIy + 118,
                        120,
                        196,
                        18,
                        18);
        this.eraseButton.mute();
        this.buttons.add(this.eraseButton);
        this.dyeButtons = new ButtonElement[6];

        for (int i = 0; i < this.dyeButtons.length; i++) {
            this.dyeButtons[i] =
                    new ButtonElement(10 + i, this.GUIx + 14 + 18 * i, this.GUIy + 37, 18, 18, "");
            this.dyeButtons[i].mute();
            this.dyeButtons[i].visible = false;
            this.buttons.add(this.dyeButtons[i]);
        }

        this.buttonRight = new ButtonElement(30, this.GUIx + 122, this.GUIy + 37, 11, 18, "");
        this.buttonRight.visible = false;
        this.buttons.add(this.buttonRight);
        this.buttonLeft = new ButtonElement(31, this.GUIx + 3, this.GUIy + 37, 11, 18, "");
        this.buttonLeft.visible = false;
        this.buttons.add(this.buttonLeft);
        this.flagRegion =
                new GuiRegion(
                        200, this.canvasX - 4, this.canvasY - 4, 24 * 4 + 2 * 4, 16 * 4 + 2 * 4);
        this.promptsDraw.clear();
        this.promptsDraw.add(
                new GuiButtonPrompt(
                        101,
                        50,
                        this.height - 30,
                        3,
                        this.translator.translateKey("legacyui.prompt.draw"),
                        new int[] {0}));
        this.promptsDraw.add(
                new GuiButtonPrompt(
                        102,
                        this.promptsDraw.get(0).xPosition + this.promptsDraw.get(0).width + 3,
                        this.height - 30,
                        3,
                        this.translator.translateKey("legacyui.prompt.back"),
                        new int[] {1}));
        this.promptsDraw.add(
                new GuiButtonPrompt(
                        103,
                        this.promptsDraw.get(1).xPosition + this.promptsDraw.get(1).width + 3,
                        this.height - 30,
                        3,
                        this.translator.translateKey("legacyui.prompt.pickcolor"),
                        new int[] {3}));
        this.promptsDraw.add(
                new GuiButtonPrompt(
                        104,
                        this.promptsDraw.get(2).xPosition + this.promptsDraw.get(2).width + 3,
                        this.height - 30,
                        3,
                        this.translator.translateKey("legacyui.prompt.colorselect"),
                        new int[] {9, 10}));
        this.promptsDraw.add(
                new GuiButtonPrompt(
                        105,
                        this.promptsDraw.get(3).xPosition + this.promptsDraw.get(3).width + 3,
                        this.height - 30,
                        3,
                        this.translator.translateKey("legacyui.prompt.toolselect"),
                        new int[] {11, 12}));
        this.promptsSelect.clear();
        this.promptsSelect.add(
                new GuiButtonPrompt(
                        101,
                        50,
                        this.height - 30,
                        3,
                        this.translator.translateKey("legacyui.prompt.select"),
                        new int[] {0}));
        this.promptsSelect.add(
                new GuiButtonPrompt(
                        102,
                        this.promptsSelect.get(0).xPosition + this.promptsSelect.get(0).width + 3,
                        this.height - 30,
                        3,
                        this.translator.translateKey("legacyui.prompt.back"),
                        new int[] {1}));
        this.promptsSelect.add(
                new GuiButtonPrompt(
                        103,
                        this.promptsSelect.get(1).xPosition + this.promptsSelect.get(1).width + 3,
                        this.height - 30,
                        3,
                        this.translator.translateKey("legacyui.prompt.pickdraw"),
                        new int[] {3}));
        this.promptsSelect.add(
                new GuiButtonPrompt(
                        104,
                        this.promptsSelect.get(2).xPosition + this.promptsSelect.get(2).width + 3,
                        this.height - 30,
                        3,
                        this.translator.translateKey("legacyui.prompt.colorselect"),
                        new int[] {9, 10}));
        this.promptsSelect.add(
                new GuiButtonPrompt(
                        105,
                        this.promptsSelect.get(3).xPosition + this.promptsSelect.get(3).width + 3,
                        this.height - 30,
                        3,
                        this.translator.translateKey("legacyui.prompt.toolselect"),
                        new int[] {11, 12}));
        this.setSlots();
    }

    private void renderCanvas() {
        int[] colors = new int[5];

        for (int i = 1; i < 4; i++) {
            ItemStack stack = this.tileEntity.getItem(35 + i);
            if (stack != null && stack.getItem() == Items.DYE) {
                colors[i] =
                        Colors.allFlagColors[TextFormatting.get(15 - stack.getMetadata()).id]
                                .getARGB();
            }
        }

        colors[4] = -1;
        this.flagSurface.colors = colors;
        this.drawOverlaySurface.colors = colors;
        GL11.glEnable(3042);
        GL11.glBlendFunc(769, 768);
        this.flagSurface.render(this.canvasX, this.canvasY);
        GL11.glDisable(3042);
        this.drawOverlaySurface.render(this.canvasX, this.canvasY);
    }

    public void mouseClicked(int x, int y, int mouseButton) {
        super.mouseClicked(x, y, mouseButton);
        if (this.mc.inputType != InputType.CONTROLLER
                || !this.mc.controllerInput.buttonY.isPressed()) {
            if (this.tileEntity.getItem(36 + FlagUiState.get().getSelectedColor()) != null
                    || FlagUiState.get().getSelectedColor() == 3) {
                if (this.activeTool >= 0 && this.activeTool < 3) {
                    if (!this.isDrawing) {
                        int xInCanvas = (x - this.canvasX) / 4;
                        int yInCanvas = (y - this.canvasY) / 4;
                        if (xInCanvas >= 0 && xInCanvas < 24 && yInCanvas >= 0 && yInCanvas < 16) {
                            this.isDrawing = true;
                            this.xLast = xInCanvas;
                            this.yLast = yInCanvas;
                            this.mouseButton = mouseButton;
                            byte color = 0;
                            if (this.mouseButton == 0
                                    && FlagUiState.get().getSelectedColor() != 3) {
                                color = (byte) (FlagUiState.get().getSelectedColor() + 1);
                            }

                            this.flagSurfaceEditor.drawLine(
                                    xInCanvas,
                                    yInCanvas,
                                    xInCanvas,
                                    yInCanvas,
                                    color,
                                    this.activeTool + 1);
                        }
                    }
                } else if (this.activeTool == 3) {
                    if (!this.isDrawing) {
                        int xInCanvas = (x - this.canvasX) / 4;
                        int yInCanvas = (y - this.canvasY) / 4;
                        if (xInCanvas >= 0 && xInCanvas < 24 && yInCanvas >= 0 && yInCanvas < 16) {
                            this.isDrawing = true;
                            this.mouseButton = mouseButton;
                            byte color = 0;
                            if (this.mouseButton == 0
                                    && FlagUiState.get().getSelectedColor() != 3) {
                                color = (byte) (FlagUiState.get().getSelectedColor() + 1);
                            }

                            this.flagSurfaceEditor.floodFill(xInCanvas, yInCanvas, color);
                        }
                    }
                } else if ((this.activeTool == 4 || this.activeTool == 5) && !this.isDrawing) {
                    int xInCanvas = (x - this.canvasX) / 4;
                    int yInCanvas = (y - this.canvasY) / 4;
                    if (xInCanvas >= 0 && xInCanvas < 24 && yInCanvas >= 0 && yInCanvas < 16) {
                        this.isDrawing = true;
                        this.mouseButton = mouseButton;
                        this.xLast = xInCanvas;
                        this.yLast = yInCanvas;
                    }
                }
            }
        }
    }

    protected void buttonClicked(ButtonElement guibutton) {
        super.buttonClicked(guibutton);
        if (guibutton.id >= 0 && guibutton.id < 6) {
            this.setActiveTool(guibutton.id);
        }

        if (guibutton == this.eraseButton) {
            this.selectColor(3);
        }

        for (int i = 0; i < this.dyeButtons.length; i++) {
            if (guibutton == this.dyeButtons[i]) {
                this.selectDye(i);
            }
        }

        if (guibutton == this.buttonRight) {
            this.selectDyeOffset(FlagUiState.get().getDyeScroll() + 1);
        }

        if (guibutton == this.buttonLeft) {
            this.selectDyeOffset(FlagUiState.get().getDyeScroll() - 1);
        }
    }

    public void handleInputs() {
        boolean shifted = Keyboard.isKeyDown(Keyboard.KEY_LSHIFT);
        if (KeyboardHelper.repeatInput(GameSettings.KEY_RIGHT.getKeyCode(), 166, 150)
                || KeyboardHelper.repeatInput(GameSettings.KEY_LOOK_RIGHT.getKeyCode(), 166, 150)) {
            if (shifted) {
                this.setActiveTool(this.activeTool + 1);
            } else {
                this.setCursorX(FlagUiState.get().getCursorX() + 1);
            }
        }

        if (KeyboardHelper.repeatInput(GameSettings.KEY_LEFT.getKeyCode(), 166, 150)
                || KeyboardHelper.repeatInput(GameSettings.KEY_LOOK_LEFT.getKeyCode(), 166, 150)) {
            if (shifted) {
                this.setActiveTool(this.activeTool - 1);
            } else {
                this.setCursorX(FlagUiState.get().getCursorX() - 1);
            }
        }

        if (KeyboardHelper.repeatInput(GameSettings.KEY_FORWARD.getKeyCode(), 166, 150)
                || KeyboardHelper.repeatInput(GameSettings.KEY_LOOK_UP.getKeyCode(), 166, 150)) {
            this.selectColor(FlagUiState.get().getSelectedColor() - 1);
        }

        if (KeyboardHelper.repeatInput(GameSettings.KEY_BACK.getKeyCode(), 166, 150)
                || KeyboardHelper.repeatInput(GameSettings.KEY_LOOK_DOWN.getKeyCode(), 166, 150)) {
            this.selectColor(FlagUiState.get().getSelectedColor() + 1);
        }

        if (KeyboardHelper.isKeyPressedThisFrame(GameSettings.KEY_JUMP.getKeyCode())) {
            this.selectDye(FlagUiState.get().getCursorX());
        }
    }

    public void mouseReleased(int mx, int my, int mouseButton) {
        super.mouseReleased(mx, my, mouseButton);
        if (this.mc.inputType != InputType.CONTROLLER
                || !this.mc.controllerInput.buttonY.isPressed()) {
            if (this.activeTool >= 0 && this.activeTool < 3) {
                if (this.isDrawing && mouseButton != -1) {
                    this.isDrawing = false;
                    this.mouseButton = -1;
                } else if (this.isDrawing) {
                    int xInCanvas = (mx - this.canvasX) / 4;
                    int yInCanvas = (my - this.canvasY) / 4;
                    byte color = 0;
                    if (this.mouseButton == 0 && FlagUiState.get().getSelectedColor() != 3) {
                        color = (byte) (FlagUiState.get().getSelectedColor() + 1);
                    }

                    if (MathHelper.abs((float) (this.xLast - xInCanvas)) <= 1.0F
                            && MathHelper.abs((float) (this.yLast - yInCanvas)) <= 1.0F) {
                        this.flagSurfaceEditor.drawLine(
                                xInCanvas,
                                yInCanvas,
                                xInCanvas,
                                yInCanvas,
                                color,
                                this.activeTool + 1);
                    } else {
                        this.flagSurfaceEditor.drawLine(
                                this.xLast,
                                this.yLast,
                                xInCanvas,
                                yInCanvas,
                                color,
                                this.activeTool + 1);
                    }

                    this.xLast = xInCanvas;
                    this.yLast = yInCanvas;
                }
            } else if (this.activeTool == 3) {
                if (this.isDrawing && mouseButton != -1) {
                    this.isDrawing = false;
                    this.mouseButton = -1;
                }
            } else if (this.activeTool == 4) {
                if (this.isDrawing && mouseButton != -1) {
                    this.isDrawing = false;
                    int xInCanvasx = (mx - this.canvasX) / 4;
                    int yInCanvasx = (my - this.canvasY) / 4;
                    byte colorx = 0;
                    if (this.mouseButton == 0 && FlagUiState.get().getSelectedColor() != 3) {
                        colorx = (byte) (FlagUiState.get().getSelectedColor() + 1);
                    }

                    this.flagSurfaceEditor.drawRectangle(
                            this.xLast, this.yLast, xInCanvasx, yInCanvasx, colorx);
                    this.mouseButton = -1;
                }
            } else if (this.activeTool == 5 && this.isDrawing && mouseButton != -1) {
                this.isDrawing = false;
                int xInCanvasx = (mx - this.canvasX) / 4;
                int yInCanvasx = (my - this.canvasY) / 4;
                byte colorx = 0;
                if (this.mouseButton == 0 && FlagUiState.get().getSelectedColor() != 3) {
                    colorx = (byte) (FlagUiState.get().getSelectedColor() + 1);
                }

                this.flagSurfaceEditor.drawEllipse(
                        this.xLast, this.yLast, xInCanvasx, yInCanvasx, colorx);
                this.mouseButton = -1;
            }
        }
    }

    protected void drawGuiContainerForegroundLayer() {
        this.mc.textureManager.loadTexture(LegacySettings.guiTexture("legacyflag")).bind();
        GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.drawTexturedModalRect(11 + 18 * FlagUiState.get().getCursorX(), 34, 138, 232, 24, 24);
    }

    protected void drawGuiContainerBackgroundLayer(float f) {
        this.mc.textureManager.loadTexture(LegacySettings.guiTexture("legacyflag")).bind();
        GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.drawTexturedModalRect(this.GUIx, this.GUIy, 0, 0, this.xSize, this.ySize);
        if (LegacyContainerFlag.dyesMetaAtSlot.size() > 6) {
            this.drawTexturedModalRect(this.GUIx + 124, this.GUIy + 42, 143, 196, 5, 9);
            this.drawTexturedModalRect(this.GUIx + 7, this.GUIy + 42, 138, 196, 5, 9);
        }

        int textX = 148;
        if (FlagUiState.get().getSelectedColor() == 0) {
            this.drawStringShadow(this.fontRenderer, "1", this.GUIx + 148, this.GUIy + 66, -1);
        } else {
            this.drawStringNoShadow(
                    this.fontRenderer, "1", this.GUIx + 148, this.GUIy + 66, -8421505);
        }

        if (FlagUiState.get().getSelectedColor() == 1) {
            this.drawStringShadow(this.fontRenderer, "2", this.GUIx + 148, this.GUIy + 85, -1);
        } else {
            this.drawStringNoShadow(
                    this.fontRenderer, "2", this.GUIx + 148, this.GUIy + 85, -8421505);
        }

        if (FlagUiState.get().getSelectedColor() == 2) {
            this.drawStringShadow(this.fontRenderer, "3", this.GUIx + 148, this.GUIy + 104, -1);
        } else {
            this.drawStringNoShadow(
                    this.fontRenderer, "3", this.GUIx + 148, this.GUIy + 104, -8421505);
        }

        if (FlagUiState.get().getSelectedColor() == 3) {
            this.drawStringShadow(this.fontRenderer, "4", this.GUIx + 148, this.GUIy + 123, -1);
        } else {
            this.drawStringNoShadow(
                    this.fontRenderer, "4", this.GUIx + 148, this.GUIy + 123, -8421505);
        }
    }

    public void render(int mx, int my, float renderPartialTicks) {
        this.handleInputs();
        super.render(mx, my, renderPartialTicks);
        this.drawOverlaySurface.clear();
        int xInCanvas = (mx - this.canvasX) / 4;
        int yInCanvas = (my - this.canvasY) / 4;
        byte color = (byte) (FlagUiState.get().getSelectedColor() + 1);
        if (this.mouseButton == 1) {
            color = 4;
        }

        if (this.activeTool >= 0 && this.activeTool < 3) {
            this.drawOverlaySurfaceEditor.drawLine(
                    xInCanvas, yInCanvas, xInCanvas, yInCanvas, color, this.activeTool + 1);
        } else if (this.activeTool == 3) {
            this.drawOverlaySurfaceEditor.drawLine(
                    xInCanvas, yInCanvas, xInCanvas, yInCanvas, color, 1);
        } else if (this.activeTool == 4) {
            if (this.isDrawing) {
                this.drawOverlaySurfaceEditor.drawRectangle(
                        this.xLast, this.yLast, xInCanvas, yInCanvas, color);
            } else {
                this.drawOverlaySurfaceEditor.drawLine(
                        xInCanvas, yInCanvas, xInCanvas, yInCanvas, color, 1);
            }
        } else if (this.activeTool == 5) {
            if (this.isDrawing) {
                this.drawOverlaySurfaceEditor.drawEllipse(
                        this.xLast, this.yLast, xInCanvas, yInCanvas, color);
            } else {
                this.drawOverlaySurfaceEditor.drawLine(
                        xInCanvas, yInCanvas, xInCanvas, yInCanvas, color, 1);
            }
        }

        this.renderCanvas();
        int regionX = mx;
        int regionY = my;
        if (this.mc.inputType == InputType.CONTROLLER) {
            regionX = (int) this.mc.controllerInput.cursorX;
            regionY = (int) this.mc.controllerInput.cursorY;
        }

        if (this.flagRegion.isHovered(regionX, regionY)) {
            for (GuiButtonPrompt prompt : this.promptsDraw) {
                prompt.drawPrompt(this.mc, mx, my);
            }
        } else {
            for (GuiButtonPrompt prompt : this.promptsSelect) {
                prompt.drawPrompt(this.mc, mx, my);
            }
        }
    }

    public void keyPressed(char eventCharacter, int eventKey, int mx, int my) {
        super.keyPressed(eventCharacter, eventKey, mx, my);
        if (eventKey == Keyboard.KEY_ESCAPE
                || GameSettings.KEY_INVENTORY.isKeyboardKey(eventKey)
                || eventKey == Keyboard.KEY_BACK) {
            this.mc.thePlayer.closeScreen();
        }

        if (eventKey == Keyboard.KEY_1) {
            this.selectColor(0);
        }

        if (eventKey == Keyboard.KEY_2) {
            this.selectColor(1);
        }

        if (eventKey == Keyboard.KEY_3) {
            this.selectColor(2);
        }

        if (eventKey == Keyboard.KEY_4) {
            this.selectColor(3);
        }
    }

    private void selectDye(int index) {
        if (index < LegacyContainerFlag.dyesMetaAtSlot.size()) {
            int dye =
                    ArrayHelper.wrapAroundIndex(
                            index + FlagUiState.get().getDyeScroll(),
                            LegacyContainerFlag.dyesMetaAtSlot.size());
            this.containerFlag.swapDye(dye);
            LegacySounds.craft(false);
        }
    }

    private void selectDyeOffset(int newDyeScroll) {
        FlagUiState state = FlagUiState.get();
        if (newDyeScroll != state.getDyeScroll()) {
            LegacySounds.scroll(true);
        }

        if (LegacyContainerFlag.dyesMetaAtSlot.size() > 6) {
            state.setDyeScroll(newDyeScroll);
            if (state.getDyeScroll() >= LegacyContainerFlag.dyesMetaAtSlot.size()) {
                state.setDyeScroll(
                        state.getDyeScroll() - LegacyContainerFlag.dyesMetaAtSlot.size());
            } else if (state.getDyeScroll() < 0) {
                state.setDyeScroll(
                        state.getDyeScroll() + LegacyContainerFlag.dyesMetaAtSlot.size());
            }

            this.setSlots();
        }
    }

    private void setSlots() {
        this.containerFlag.setSlots();
        this.buttonLeft.enabled = LegacyContainerFlag.dyesMetaAtSlot.size() > 6;
        this.buttonRight.enabled = LegacyContainerFlag.dyesMetaAtSlot.size() > 6;

        for (int i = 0; i < this.dyeButtons.length; i++) {
            this.dyeButtons[i].enabled = i < LegacyContainerFlag.dyesMetaAtSlot.size();
        }
    }

    private void setActiveTool(int value) {
        LegacySounds.focus(true);
        this.toolBtns[this.activeTool].enabled = true;
        this.activeTool = ArrayHelper.wrapAroundIndex(value, 6);
        this.toolBtns[this.activeTool].enabled = false;
    }

    private void setCursorX(int value) {
        FlagUiState state = FlagUiState.get();
        state.setCursorX(value);
        if (state.getCursorX() > 5) {
            state.setCursorX(5);
            this.selectDyeOffset(state.getDyeScroll() + 1);
        } else if (state.getCursorX() < 0) {
            state.setCursorX(0);
            this.selectDyeOffset(state.getDyeScroll() - 1);
        }

        if (value == state.getCursorX()) {
            LegacySounds.scroll(true);
        }

        if (this.mc.inputType == InputType.CONTROLLER) {
            this.mc.controllerInput.snapToSlot(this, 39 + state.getCursorX());
        }
    }

    private void selectColor(int color) {
        FlagUiState state = FlagUiState.get();
        if (color != state.getSelectedColor()) {
            LegacySounds.focus(true);
        }

        state.setSelectedColor(color);
        if (state.getSelectedColor() > 3) {
            state.setSelectedColor(state.getSelectedColor() - 4);
        } else if (state.getSelectedColor() < 0) {
            state.setSelectedColor(state.getSelectedColor() + 4);
        }

        this.eraseButton.enabled = state.getSelectedColor() != 3;
    }

    public int getWidth() {
        return 24;
    }

    public int getHeight() {
        return 16;
    }

    public Byte getPixelValue(int x, int y) {
        if (x < 0 || x >= 24) {
            return (byte) 0;
        } else {
            return y >= 0 && y < 16 ? this.tileEntity.flagColors[x + 24 * y] : (byte) 0;
        }
    }

    public boolean setPixelValue(int x, int y, Byte value) {
        if (x < 0 || x >= 24) {
            return false;
        } else if (y >= 0 && y < 16) {
            this.tileEntity.flagColors[x + 24 * y] = value;
            return true;
        } else {
            return false;
        }
    }

    public void removed() {
        if (this.mc.currentWorld.isClientSide) {
            this.mc
                    .getSendQueue()
                    .addToSendQueue(
                            new PacketCustomPayload("BTA|Flag", this.tileEntity.flagColors));
        }
    }

    public void guiSpecificControllerInput(ControllerInput controllerInput) {
        super.guiSpecificControllerInput(controllerInput);
        int dpadDelay = 66;
        int dyeSelectDelay = 142;
        int toolDelay = 166;
        if (controllerInput.buttonLeftTrigger.pressedThisFrame()
                || controllerInput.buttonLeftTrigger.isPressed()
                        && RepeatInputHandler.doRepeatInput(-2, 166)
                        && controllerInput.buttonLeftTrigger.getHoldTime() > 3) {
            RepeatInputHandler.manualSuccess(-2);
            this.setActiveTool(this.activeTool - 1);
        }

        if (controllerInput.buttonRightTrigger.pressedThisFrame()
                || controllerInput.buttonRightTrigger.isPressed()
                        && RepeatInputHandler.doRepeatInput(-2, 166)
                        && controllerInput.buttonRightTrigger.getHoldTime() > 3) {
            RepeatInputHandler.manualSuccess(-2);
            this.setActiveTool(this.activeTool + 1);
        }

        if (controllerInput.buttonLeftShoulder.pressedThisFrame()
                || controllerInput.buttonLeftShoulder.isPressed()
                        && RepeatInputHandler.doRepeatInput(-2, 166)
                        && controllerInput.buttonLeftShoulder.getHoldTime() > 3) {
            RepeatInputHandler.manualSuccess(-2);
            this.selectColor(FlagUiState.get().getSelectedColor() - 1);
        }

        if (controllerInput.buttonRightShoulder.pressedThisFrame()
                || controllerInput.buttonRightShoulder.isPressed()
                        && RepeatInputHandler.doRepeatInput(-2, 166)
                        && controllerInput.buttonRightShoulder.getHoldTime() > 3) {
            RepeatInputHandler.manualSuccess(-2);
            this.selectColor(FlagUiState.get().getSelectedColor() + 1);
        }

        if (this.flagRegion.isHovered(
                (int) this.mc.controllerInput.cursorX, (int) this.mc.controllerInput.cursorY)) {
            if (controllerInput.digitalPad.right.pressedThisFrame()
                    || controllerInput.digitalPad.right.isPressed()
                            && RepeatInputHandler.doRepeatInput(-1, 66)) {
                RepeatInputHandler.manualSuccess(-1);
                this.snapToPixel(1, 0);
            }

            if (controllerInput.digitalPad.left.pressedThisFrame()
                    || controllerInput.digitalPad.left.isPressed()
                            && RepeatInputHandler.doRepeatInput(-1, 66)) {
                RepeatInputHandler.manualSuccess(-1);
                this.snapToPixel(-1, 0);
            }

            if (controllerInput.digitalPad.up.pressedThisFrame()
                    || controllerInput.digitalPad.up.isPressed()
                            && RepeatInputHandler.doRepeatInput(-1, 66)) {
                RepeatInputHandler.manualSuccess(-1);
                this.snapToPixel(0, -1);
            }

            if (controllerInput.digitalPad.down.pressedThisFrame()
                    || controllerInput.digitalPad.down.isPressed()
                            && RepeatInputHandler.doRepeatInput(-1, 66)) {
                RepeatInputHandler.manualSuccess(-1);
                this.snapToPixel(0, 1);
            }

            if (controllerInput.buttonA.isPressed()) {
                this.mouseReleased(
                        (int) controllerInput.cursorX, (int) controllerInput.cursorY, -1);
            }

            if (controllerInput.buttonY.pressedThisFrame()) {
                controllerInput.snapToSlot(this, 39 + FlagUiState.get().getCursorX());
            }
        } else {
            if (controllerInput.digitalPad.right.pressedThisFrame()
                    || controllerInput.digitalPad.right.isPressed()
                            && RepeatInputHandler.doRepeatInput(-1, 142)) {
                RepeatInputHandler.manualSuccess(-1);
                this.setCursorX(FlagUiState.get().getCursorX() + 1);
            }

            if (controllerInput.digitalPad.left.pressedThisFrame()
                    || controllerInput.digitalPad.left.isPressed()
                            && RepeatInputHandler.doRepeatInput(-1, 142)) {
                RepeatInputHandler.manualSuccess(-1);
                this.setCursorX(FlagUiState.get().getCursorX() - 1);
            }

            if (controllerInput.digitalPad.up.pressedThisFrame()
                    || controllerInput.digitalPad.up.isPressed()
                            && RepeatInputHandler.doRepeatInput(-1, 166)) {
                RepeatInputHandler.manualSuccess(-1);
                this.selectColor(FlagUiState.get().getSelectedColor() - 1);
            }

            if (controllerInput.digitalPad.down.pressedThisFrame()
                    || controllerInput.digitalPad.down.isPressed()
                            && RepeatInputHandler.doRepeatInput(-1, 166)) {
                RepeatInputHandler.manualSuccess(-1);
                this.selectColor(FlagUiState.get().getSelectedColor() + 1);
            }

            if (controllerInput.buttonY.pressedThisFrame()) {
                controllerInput.cursorX = (double) (this.canvasX + this.pixelX * 4) + 4.0 / 2.0;
                controllerInput.cursorY = (double) (this.canvasY + this.pixelY * 4) + 4.0 / 2.0;
            }

            if (controllerInput.buttonA.pressedThisFrame()) {
                this.selectDye(FlagUiState.get().getCursorX());
            }
        }
    }

    private void snapToPixel(int x, int y) {
        this.pixelX = (int) ((this.mc.controllerInput.cursorX - (double) this.canvasX) / 4.0);
        this.pixelY = (int) ((this.mc.controllerInput.cursorY - (double) this.canvasY) / 4.0);
        this.pixelX += x;
        this.pixelY += y;
        if (this.pixelX > 24 - 1) {
            this.pixelX -= 24;
        } else if (this.pixelX < 0) {
            this.pixelX += 24;
        }

        if (this.pixelY > 16 - 1) {
            this.pixelY -= 16;
        } else if (this.pixelY < 0) {
            this.pixelY += 16;
        }

        this.mc.controllerInput.cursorX = (double) (this.canvasX + this.pixelX * 4) + 4.0 / 2.0;
        this.mc.controllerInput.cursorY = (double) (this.canvasY + this.pixelY * 4) + 4.0 / 2.0;
    }

    @Override
    public boolean playDefaultPressSound() {
        return false;
    }

    @Override
    public boolean enableDefaultSnapping() {
        return false;
    }
}
