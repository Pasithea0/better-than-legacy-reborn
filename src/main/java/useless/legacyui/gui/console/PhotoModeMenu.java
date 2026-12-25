package useless.legacyui.gui.console;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ButtonElement;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.SliderElement;
import net.minecraft.client.input.InputType;
import net.minecraft.client.input.controller.ControllerInput;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.core.lang.I18n;

import org.lwjgl.input.Mouse;

import useless.legacyui.LegacySounds;
import useless.legacyui.gui.Draw;
import useless.legacyui.gui.elements.GuiButtonPrompt;
import useless.legacyui.gui.elements.options.LegacyButtonEntry;
import useless.legacyui.gui.elements.options.LegacyOptionEntry;
import useless.legacyui.gui.elements.options.LegacySliderEntry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;

public class PhotoModeMenu extends Gui {
    private static final int PANEL_X = 6;
    private static final int PANEL_Y = 6;
    private static final int PANEL_WIDTH = 180;
    private static final int PADDING = 8;
    private static final int ROW_PITCH = 22;
    private static final int REPEAT_INITIAL_DELAY = 350;
    private static final int REPEAT_DELAY = 100;
    private final Minecraft mc = Minecraft.getMinecraft();
    private final ConsoleEntryList list = new ConsoleEntryList();
    private final List<SliderElement> sliders = new ArrayList<>();
    private final Map<SliderElement, Double> pendingValues = new HashMap<>();
    private final List<GuiButtonPrompt> prompts = new ArrayList<>();
    private final Consumer<ButtonElement> clickButton;
    private final Runnable exit;
    private final Runnable screenshot;
    private boolean hidden = false;
    private boolean aPressedHere = false;
    private LegacyOptionEntry draggedEntry = null;
    private int panelHeight;
    private final int[] heldDirection = new int[2];
    private final long[] nextRepeatTime = new long[2];

    public PhotoModeMenu(Consumer<ButtonElement> clickButton, Runnable exit, Runnable screenshot) {
        this.clickButton = clickButton;
        this.exit = exit;
        this.screenshot = screenshot;
    }

    public void addButton(ButtonElement button) {
        this.list.entries.add(
                new LegacyButtonEntry(
                                () -> button.displayString, () -> this.clickButton.accept(button))
                        .withEnabled(() -> button.enabled));
    }

    public void addAction(String label, Runnable action) {
        this.list.entries.add(new LegacyButtonEntry(label, action));
    }

    public void addSlider(SliderElement slider) {
        this.sliders.add(slider);
        this.list.entries.add(
                new LegacySliderEntry() {
                    @Override
                    public boolean isEnabled() {
                        return slider.enabled;
                    }

                    @Override
                    protected double getProgress() {
                        return slider.sliderValue;
                    }

                    @Override
                    protected void setProgress(double progress) {
                        slider.sliderValue = clamp(progress);
                        PhotoModeMenu.this.pendingValues.put(slider, slider.sliderValue);
                        slider.dragging = true;
                    }

                    @Override
                    protected String getMessage() {
                        return slider.displayString;
                    }
                });
    }

    public void finish(int screenWidth, int screenHeight) {
        this.list.setEntries(new ArrayList<>(this.list.entries));
        int rows = Math.min(this.list.entries.size(), Math.max(1, (screenHeight - 50 - 16) / 22));
        this.list.setBounds(14, 14, 164, rows, 22);
        this.panelHeight = rows * 22 + 16;
        I18n translator = I18n.getInstance();
        this.prompts.clear();
        this.addPrompt(screenHeight, translator.translateKey("legacyui.prompt.select"), 0);
        this.addPrompt(screenHeight, translator.translateKey("legacyui.prompt.back"), 1);
        this.addPrompt(screenHeight, translator.translateKey("legacyui.prompt.photo"), 2);
        this.addPrompt(screenHeight, translator.translateKey("legacyui.prompt.hide_menu"), 3);
        this.addPrompt(screenHeight, translator.translateKey("legacyui.prompt.rotate"), 11, 12);
        this.addPrompt(screenHeight, translator.translateKey("legacyui.prompt.zoom"), 8);
    }

    private void addPrompt(int screenHeight, String text, int... buttons) {
        int x =
                this.prompts.isEmpty()
                        ? 20
                        : this.prompts.get(this.prompts.size() - 1).xPosition
                                + this.prompts.get(this.prompts.size() - 1).width
                                + 3;
        this.prompts.add(
                new GuiButtonPrompt(
                        200 + this.prompts.size(), x, screenHeight - 18, 3, text, buttons));
    }

    public boolean isHidden() {
        return this.hidden;
    }

    public boolean contains(int mx, int my) {
        return !this.hidden && mx >= 6 && mx < 186 && my >= 6 && my < 6 + this.panelHeight;
    }

    private int repeat(int axis, int direction) {
        long now = System.currentTimeMillis();
        if (direction == 0) {
            this.heldDirection[axis] = 0;
            return 0;
        } else if (direction != this.heldDirection[axis]) {
            this.heldDirection[axis] = direction;
            this.nextRepeatTime[axis] = now + 350L;
            return direction;
        } else if (now >= this.nextRepeatTime[axis]) {
            this.nextRepeatTime[axis] = now + 100L;
            return direction;
        } else {
            return 0;
        }
    }

    public void controllerInput(ControllerInput controller) {
        ConsoleNavigator.lockCursor(controller);
        if (!controller.buttonB.pressedThisFrame() && !controller.buttonStart.pressedThisFrame()) {
            if (controller.buttonX.pressedThisFrame()) {
                LegacySounds.press(true);
                this.screenshot.run();
            }

            if (controller.buttonY.pressedThisFrame()) {
                this.hidden = !this.hidden;
                LegacySounds.focus(true);
            }

            if (!this.hidden) {
                int vertical =
                        this.repeat(
                                0,
                                ConsoleNavigator.axisDirection(
                                        controller.digitalPad.up.isPressed(),
                                        controller.digitalPad.down.isPressed(),
                                        controller.joyLeft.getY()));
                int horizontal =
                        this.repeat(
                                1,
                                ConsoleNavigator.axisDirection(
                                        controller.digitalPad.left.isPressed(),
                                        controller.digitalPad.right.isPressed(),
                                        controller.joyLeft.getX()));
                if (vertical != 0 && this.list.moveFocus(vertical)) {
                    LegacySounds.focus(true);
                }

                if (horizontal != 0) {
                    LegacyOptionEntry focused = this.list.focused();
                    if (focused != null && focused.adjust(horizontal)) {
                        LegacySounds.scroll(true);
                    }
                }

                if (controller.buttonA.pressedThisFrame()) {
                    this.aPressedHere = true;
                } else if (this.aPressedHere && controller.buttonA.releasedThisFrame()) {
                    this.aPressedHere = false;
                    LegacyOptionEntry focused = this.list.focused();
                    if (focused != null && ConsoleNavigator.tryActivate() && focused.activate()) {
                        LegacySounds.press(true);
                    }
                } else if (!controller.buttonA.isPressed()) {
                    this.aPressedHere = false;
                }
            }
        } else {
            LegacySounds.back(true);
            this.exit.run();
        }
    }

    public void mouseClicked(int mx, int my) {
        this.list.layout();
        LegacyOptionEntry entry = this.list.focusableAt(mx, my);
        if (entry != null) {
            this.list.setFocus(this.list.entries.indexOf(entry));
            if (entry.isDraggable()) {
                this.draggedEntry = entry;
            }

            if (entry.mouseClicked(mx, my)) {
                LegacySounds.press(true);
            }
        }
    }

    public void mouseReleased() {
        this.draggedEntry = null;
    }

    public void render(int mx, int my) {
        if (!this.hidden) {
            boolean mouse = this.mc.inputType != InputType.CONTROLLER;
            this.list.layout();
            if (mouse) {
                if (this.draggedEntry != null && Mouse.isButtonDown(0)) {
                    this.draggedEntry.mouseDragged(mx, my);
                }

                LegacyOptionEntry hovered = this.list.focusableAt(mx, my);
                if (hovered != null && this.draggedEntry == null) {
                    this.list.setFocus(this.list.entries.indexOf(hovered));
                }
            }

            LegacyOptionEntry.bindTexture();
            Draw.drawNineSlice(this, 6, 6, 180, this.panelHeight, 0, 0, 32, 32, 6, 0.00390625);
            this.list.render(mouse ? mx : -1, mouse ? my : -1, true);
            this.list.renderScrollBar(this);
        }

        for (GuiButtonPrompt prompt : this.prompts) {
            prompt.drawPrompt(this.mc, mx, my);
        }

        GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public void restoreSliderValues() {
        for (Entry<SliderElement, Double> entry : this.pendingValues.entrySet()) {
            entry.getKey().sliderValue = entry.getValue();
        }
    }

    public void endFrame() {
        boolean mouseDragging = this.draggedEntry != null && Mouse.isButtonDown(0);

        for (SliderElement slider : this.sliders) {
            if (!mouseDragging) {
                slider.dragging = false;
            }
        }

        if (!mouseDragging) {
            this.pendingValues.clear();
        }
    }
}
