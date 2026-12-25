package useless.legacyui.gui.screens;

import net.minecraft.client.gui.ButtonElement;
import net.minecraft.client.gui.DrawableSurfaceElement;
import net.minecraft.client.gui.container.ScreenContainerAbstract;
import net.minecraft.client.gui.drawing.DrawableEditor;
import net.minecraft.client.gui.drawing.IDrawableSurface;
import net.minecraft.client.input.InputType;
import net.minecraft.client.input.controller.ControllerInput;
import net.minecraft.client.option.GameSettings;
import net.minecraft.core.block.entity.TileEntityFlag;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.core.util.helper.MathHelper;

import org.lwjgl.input.Keyboard;

import useless.legacyui.LegacySounds;
import useless.legacyui.gui.ControllerNavigable;
import useless.legacyui.gui.containers.LegacyContainerFlag;
import useless.legacyui.gui.elements.GuiButtonPrompt;
import useless.legacyui.gui.elements.GuiRegion;
import useless.legacyui.helper.ArrayHelper;
import useless.legacyui.helper.KeyboardHelper;
import useless.legacyui.helper.RepeatInputHandler;

public class GuiLegacyFlag extends ScreenContainerAbstract
        implements IDrawableSurface<Byte>, ControllerNavigable {
    private final TileEntityFlag tileEntity;
    private final FlagCanvas canvas;
    private final FlagToolStrip toolStrip;
    private final DrawableEditor<Byte> flagSurfaceEditor;
    private final DrawableEditor<Byte> drawOverlaySurfaceEditor;
    private int activeTool = 0;
    DrawableSurfaceElement flagSurface;
    DrawableSurfaceElement drawOverlaySurface;
    private final LegacyContainerFlag containerFlag;
    private int GUIx;
    private int GUIy;
    protected GuiRegion flagRegion;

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
        this.canvas =
                new FlagCanvas(this, flagTileEntity, this.flagSurface, this.drawOverlaySurface);
        this.toolStrip = new FlagToolStrip(this);
    }

    public void init() {
        this.GUIx = (this.width - this.xSize) / 2;
        this.GUIy = (this.height - this.ySize) / 2;
        this.canvas.canvasX = this.GUIx + 20;
        this.canvas.canvasY = this.GUIy + 66;
        super.init();
        this.buttons.clear();
        this.buttons.addAll(this.toolStrip.initWidgets(this.GUIx, this.GUIy, this.activeTool));
        this.flagRegion =
                new GuiRegion(
                        200,
                        this.canvas.canvasX - 4,
                        this.canvas.canvasY - 4,
                        24 * 4 + 2 * 4,
                        16 * 4 + 2 * 4);
        this.toolStrip.buildPrompts();
        this.setSlots();
    }

    public void mouseClicked(int x, int y, int mouseButton) {
        super.mouseClicked(x, y, mouseButton);
        if (this.mc.inputType != InputType.CONTROLLER
                || !this.mc.controllerInput.buttonY.isPressed()) {
            if (this.tileEntity.getItem(36 + FlagUiState.get().getSelectedColor()) != null
                    || FlagUiState.get().getSelectedColor() == 3) {
                if (this.activeTool >= 0 && this.activeTool < 3) {
                    if (!this.canvas.isDrawing) {
                        int xInCanvas = (x - this.canvas.canvasX) / 4;
                        int yInCanvas = (y - this.canvas.canvasY) / 4;
                        if (xInCanvas >= 0 && xInCanvas < 24 && yInCanvas >= 0 && yInCanvas < 16) {
                            this.canvas.isDrawing = true;
                            this.canvas.xLast = xInCanvas;
                            this.canvas.yLast = yInCanvas;
                            this.canvas.mouseButton = mouseButton;
                            byte color = 0;
                            if (this.canvas.mouseButton == 0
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
                    if (!this.canvas.isDrawing) {
                        int xInCanvas = (x - this.canvas.canvasX) / 4;
                        int yInCanvas = (y - this.canvas.canvasY) / 4;
                        if (xInCanvas >= 0 && xInCanvas < 24 && yInCanvas >= 0 && yInCanvas < 16) {
                            this.canvas.isDrawing = true;
                            this.canvas.mouseButton = mouseButton;
                            byte color = 0;
                            if (this.canvas.mouseButton == 0
                                    && FlagUiState.get().getSelectedColor() != 3) {
                                color = (byte) (FlagUiState.get().getSelectedColor() + 1);
                            }

                            this.flagSurfaceEditor.floodFill(xInCanvas, yInCanvas, color);
                        }
                    }
                } else if ((this.activeTool == 4 || this.activeTool == 5)
                        && !this.canvas.isDrawing) {
                    int xInCanvas = (x - this.canvas.canvasX) / 4;
                    int yInCanvas = (y - this.canvas.canvasY) / 4;
                    if (xInCanvas >= 0 && xInCanvas < 24 && yInCanvas >= 0 && yInCanvas < 16) {
                        this.canvas.isDrawing = true;
                        this.canvas.mouseButton = mouseButton;
                        this.canvas.xLast = xInCanvas;
                        this.canvas.yLast = yInCanvas;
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

        if (guibutton == this.toolStrip.eraseButton) {
            this.selectColor(3);
        }

        for (int i = 0; i < this.toolStrip.dyeButtons.length; i++) {
            if (guibutton == this.toolStrip.dyeButtons[i]) {
                this.selectDye(i);
            }
        }

        if (guibutton == this.toolStrip.buttonRight) {
            this.selectDyeOffset(FlagUiState.get().getDyeScroll() + 1);
        }

        if (guibutton == this.toolStrip.buttonLeft) {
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
                if (this.canvas.isDrawing && mouseButton != -1) {
                    this.canvas.isDrawing = false;
                    this.canvas.mouseButton = -1;
                } else if (this.canvas.isDrawing) {
                    int xInCanvas = (mx - this.canvas.canvasX) / 4;
                    int yInCanvas = (my - this.canvas.canvasY) / 4;
                    byte color = 0;
                    if (this.canvas.mouseButton == 0 && FlagUiState.get().getSelectedColor() != 3) {
                        color = (byte) (FlagUiState.get().getSelectedColor() + 1);
                    }

                    if (MathHelper.abs((float) (this.canvas.xLast - xInCanvas)) <= 1.0F
                            && MathHelper.abs((float) (this.canvas.yLast - yInCanvas)) <= 1.0F) {
                        this.flagSurfaceEditor.drawLine(
                                xInCanvas,
                                yInCanvas,
                                xInCanvas,
                                yInCanvas,
                                color,
                                this.activeTool + 1);
                    } else {
                        this.flagSurfaceEditor.drawLine(
                                this.canvas.xLast,
                                this.canvas.yLast,
                                xInCanvas,
                                yInCanvas,
                                color,
                                this.activeTool + 1);
                    }

                    this.canvas.xLast = xInCanvas;
                    this.canvas.yLast = yInCanvas;
                }
            } else if (this.activeTool == 3) {
                if (this.canvas.isDrawing && mouseButton != -1) {
                    this.canvas.isDrawing = false;
                    this.canvas.mouseButton = -1;
                }
            } else if (this.activeTool == 4) {
                if (this.canvas.isDrawing && mouseButton != -1) {
                    this.canvas.isDrawing = false;
                    int xInCanvasx = (mx - this.canvas.canvasX) / 4;
                    int yInCanvasx = (my - this.canvas.canvasY) / 4;
                    byte colorx = 0;
                    if (this.canvas.mouseButton == 0 && FlagUiState.get().getSelectedColor() != 3) {
                        colorx = (byte) (FlagUiState.get().getSelectedColor() + 1);
                    }

                    this.flagSurfaceEditor.drawRectangle(
                            this.canvas.xLast, this.canvas.yLast, xInCanvasx, yInCanvasx, colorx);
                    this.canvas.mouseButton = -1;
                }
            } else if (this.activeTool == 5 && this.canvas.isDrawing && mouseButton != -1) {
                this.canvas.isDrawing = false;
                int xInCanvasx = (mx - this.canvas.canvasX) / 4;
                int yInCanvasx = (my - this.canvas.canvasY) / 4;
                byte colorx = 0;
                if (this.canvas.mouseButton == 0 && FlagUiState.get().getSelectedColor() != 3) {
                    colorx = (byte) (FlagUiState.get().getSelectedColor() + 1);
                }

                this.flagSurfaceEditor.drawEllipse(
                        this.canvas.xLast, this.canvas.yLast, xInCanvasx, yInCanvasx, colorx);
                this.canvas.mouseButton = -1;
            }
        }
    }

    protected void drawGuiContainerForegroundLayer() {
        this.toolStrip.drawSelectionCursor();
    }

    protected void drawGuiContainerBackgroundLayer(float f) {
        this.toolStrip.drawBackground(this.GUIx, this.GUIy);
    }

    public void render(int mx, int my, float renderPartialTicks) {
        this.handleInputs();
        super.render(mx, my, renderPartialTicks);
        this.drawOverlaySurface.clear();
        int xInCanvas = (mx - this.canvas.canvasX) / 4;
        int yInCanvas = (my - this.canvas.canvasY) / 4;
        byte color = (byte) (FlagUiState.get().getSelectedColor() + 1);
        if (this.canvas.mouseButton == 1) {
            color = 4;
        }

        if (this.activeTool >= 0 && this.activeTool < 3) {
            this.drawOverlaySurfaceEditor.drawLine(
                    xInCanvas, yInCanvas, xInCanvas, yInCanvas, color, this.activeTool + 1);
        } else if (this.activeTool == 3) {
            this.drawOverlaySurfaceEditor.drawLine(
                    xInCanvas, yInCanvas, xInCanvas, yInCanvas, color, 1);
        } else if (this.activeTool == 4) {
            if (this.canvas.isDrawing) {
                this.drawOverlaySurfaceEditor.drawRectangle(
                        this.canvas.xLast, this.canvas.yLast, xInCanvas, yInCanvas, color);
            } else {
                this.drawOverlaySurfaceEditor.drawLine(
                        xInCanvas, yInCanvas, xInCanvas, yInCanvas, color, 1);
            }
        } else if (this.activeTool == 5) {
            if (this.canvas.isDrawing) {
                this.drawOverlaySurfaceEditor.drawEllipse(
                        this.canvas.xLast, this.canvas.yLast, xInCanvas, yInCanvas, color);
            } else {
                this.drawOverlaySurfaceEditor.drawLine(
                        xInCanvas, yInCanvas, xInCanvas, yInCanvas, color, 1);
            }
        }

        this.canvas.renderCanvas();
        int regionX = mx;
        int regionY = my;
        if (this.mc.inputType == InputType.CONTROLLER) {
            regionX = (int) this.mc.controllerInput.cursorX;
            regionY = (int) this.mc.controllerInput.cursorY;
        }

        if (this.flagRegion.isHovered(regionX, regionY)) {
            for (GuiButtonPrompt prompt : this.toolStrip.promptsDraw) {
                prompt.drawPrompt(this.mc, mx, my);
            }
        } else {
            for (GuiButtonPrompt prompt : this.toolStrip.promptsSelect) {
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
        this.toolStrip.buttonLeft.enabled = LegacyContainerFlag.dyesMetaAtSlot.size() > 6;
        this.toolStrip.buttonRight.enabled = LegacyContainerFlag.dyesMetaAtSlot.size() > 6;

        for (int i = 0; i < this.toolStrip.dyeButtons.length; i++) {
            this.toolStrip.dyeButtons[i].enabled = i < LegacyContainerFlag.dyesMetaAtSlot.size();
        }
    }

    private void setActiveTool(int value) {
        LegacySounds.focus(true);
        this.toolStrip.toolBtns[this.activeTool].enabled = true;
        this.activeTool = ArrayHelper.wrapAroundIndex(value, 6);
        this.toolStrip.toolBtns[this.activeTool].enabled = false;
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

        this.toolStrip.eraseButton.enabled = state.getSelectedColor() != 3;
    }

    public int getWidth() {
        return 24;
    }

    public int getHeight() {
        return 16;
    }

    public Byte getPixelValue(int x, int y) {
        return this.canvas.getPixelValue(x, y);
    }

    public boolean setPixelValue(int x, int y, Byte value) {
        return this.canvas.setPixelValue(x, y, value);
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
                this.canvas.snapToPixel(1, 0);
            }

            if (controllerInput.digitalPad.left.pressedThisFrame()
                    || controllerInput.digitalPad.left.isPressed()
                            && RepeatInputHandler.doRepeatInput(-1, 66)) {
                RepeatInputHandler.manualSuccess(-1);
                this.canvas.snapToPixel(-1, 0);
            }

            if (controllerInput.digitalPad.up.pressedThisFrame()
                    || controllerInput.digitalPad.up.isPressed()
                            && RepeatInputHandler.doRepeatInput(-1, 66)) {
                RepeatInputHandler.manualSuccess(-1);
                this.canvas.snapToPixel(0, -1);
            }

            if (controllerInput.digitalPad.down.pressedThisFrame()
                    || controllerInput.digitalPad.down.isPressed()
                            && RepeatInputHandler.doRepeatInput(-1, 66)) {
                RepeatInputHandler.manualSuccess(-1);
                this.canvas.snapToPixel(0, 1);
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
                controllerInput.cursorX =
                        (double) (this.canvas.canvasX + this.canvas.pixelX * 4) + 4.0 / 2.0;
                controllerInput.cursorY =
                        (double) (this.canvas.canvasY + this.canvas.pixelY * 4) + 4.0 / 2.0;
            }

            if (controllerInput.buttonA.pressedThisFrame()) {
                this.selectDye(FlagUiState.get().getCursorX());
            }
        }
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
