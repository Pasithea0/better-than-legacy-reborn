package useless.legacyui.gui.console;

import net.minecraft.client.gui.Screen;
import net.minecraft.client.input.controller.ControllerInput;
import net.minecraft.client.input.glfw.GlfwGamepad;

import org.jetbrains.annotations.NotNull;
import org.lwjgl.input.Keyboard;

import useless.legacyui.LegacySounds;
import useless.legacyui.gui.elements.options.LegacyButtonEntry;
import useless.legacyui.gui.elements.options.LegacyControllerMappingEntry;
import useless.legacyui.gui.elements.options.LegacyOptionEntry;
import useless.legacyui.input.ControllerMapping;

import java.util.List;

public class GuiControllerMapping extends GuiConsolePanelScreen {
    private final boolean[] wasDown = new boolean[ControllerMapping.Physical.values().length];

    public GuiControllerMapping(Screen parent) {
        super(parent);
    }

    @Override
    protected String getTitle() {
        return translate("legacyui.controllerMapping.title");
    }

    @Override
    protected int getPreferredPanelWidth() {
        return 260;
    }

    @Override
    protected void buildEntries(List<LegacyOptionEntry> entries) {
        for (ControllerMapping.Physical button : ControllerMapping.Physical.values()) {
            entries.add(new LegacyControllerMappingEntry(button));
        }

        entries.add(
                new LegacyButtonEntry(
                        translate("legacyui.controllerMapping.reset_all"),
                        ControllerMapping::resetAll));
    }

    @Override
    protected void addPrompts() {
        this.addPrompt(translate("legacyui.prompt.select"), new int[] {0});
        this.addPrompt(translate("legacyui.prompt.back"), new int[] {1});
        this.addPrompt(translate("legacyui.controllerMapping.reset"), new int[] {2});
    }

    private LegacyControllerMappingEntry waitingEntry() {
        for (LegacyOptionEntry entry : this.list.entries) {
            if (entry instanceof LegacyControllerMappingEntry
                    && ((LegacyControllerMappingEntry) entry).waiting) {
                return (LegacyControllerMappingEntry) entry;
            }
        }

        return null;
    }

    private void finishWaiting(LegacyControllerMappingEntry entry, int target) {
        entry.waiting = false;
        ControllerMapping.setCapturing(false);
        if (target != Integer.MIN_VALUE) {
            ControllerMapping.setTarget(entry.button, target);
            LegacySounds.press(true);
        } else {
            LegacySounds.back(true);
        }
    }

    @Override
    public void guiSpecificControllerInput(@NotNull ControllerInput controller) {
        LegacyControllerMappingEntry waiting = this.waitingEntry();
        ControllerMapping.setCapturing(waiting != null);
        GlfwGamepad pad = controller.getController();
        ControllerMapping.Physical pressed = null;

        for (ControllerMapping.Physical physical : ControllerMapping.Physical.values()) {
            boolean down = pad != null && physical.read(pad);
            if (down && !this.wasDown[physical.ordinal()] && pressed == null) {
                pressed = physical;
            }

            this.wasDown[physical.ordinal()] = down;
        }

        if (waiting == null) {
            super.guiSpecificControllerInput(controller);
        } else {
            ConsoleNavigator.lockCursor(controller);
            if (pressed != null) {
                this.finishWaiting(waiting, pressed.ordinal());
                controller.cancelButtonPresses();
            }
        }
    }

    @Override
    public void keyPressed(char eventCharacter, int eventKey, int mx, int my) {
        LegacyControllerMappingEntry waiting = this.waitingEntry();
        if (waiting == null) {
            super.keyPressed(eventCharacter, eventKey, mx, my);
        } else if (!Keyboard.isRepeatEvent() && eventKey != 0) {
            if (eventKey == Keyboard.KEY_ESCAPE) {
                this.finishWaiting(waiting, Integer.MIN_VALUE);
            } else if (eventKey == Keyboard.KEY_BACK) {
                this.finishWaiting(waiting, -1);
            } else {
                this.finishWaiting(waiting, 1000 + eventKey);
            }
        }
    }

    @Override
    public void mouseClicked(int mx, int my, int buttonNum) {
        LegacyControllerMappingEntry waiting = this.waitingEntry();
        if (waiting != null) {
            this.finishWaiting(waiting, Integer.MIN_VALUE);
        } else {
            super.mouseClicked(mx, my, buttonNum);
        }
    }

    @Override
    protected void renderPanelExtras(int mx, int my) {
        super.renderPanelExtras(mx, my);
        if (this.waitingEntry() != null) {
            this.drawStringCenteredShadow(
                    this.fontRenderer,
                    translate("legacyui.controllerMapping.waiting"),
                    this.width / 2,
                    this.panelY + this.panelHeight + 4,
                    16777045);
        }
    }

    @Override
    public void removed() {
        super.removed();
        ControllerMapping.setCapturing(false);
    }
}
