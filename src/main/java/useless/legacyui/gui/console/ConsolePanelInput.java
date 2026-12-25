package useless.legacyui.gui.console;

import net.minecraft.client.input.controller.ControllerInput;
import net.minecraft.client.input.glfw.GlfwGamepad;

import org.jetbrains.annotations.NotNull;

import useless.legacyui.LegacySounds;
import useless.legacyui.input.ControllerMapping;

/**
 * Turns controller input into navigation on a {@link GuiConsolePanelScreen}: the d-pad and left
 * stick move or adjust the focused entry, the right stick scrolls, A activates, B goes back, and
 * the face and shoulder buttons run the screen's own hooks.
 */
final class ConsolePanelInput {
    private final GuiConsolePanelScreen screen;
    private final ConsoleRepeat repeat = new ConsoleRepeat(3);
    private final boolean[] physicalDown = new boolean[ControllerMapping.Physical.values().length];
    private boolean aPressedHere = false;

    ConsolePanelInput(GuiConsolePanelScreen screen) {
        this.screen = screen;
    }

    void handle(@NotNull ControllerInput controller) {
        int vertical =
                this.repeat.next(
                        0,
                        ConsoleNavigator.axisDirection(
                                controller.digitalPad.up.isPressed(),
                                controller.digitalPad.down.isPressed(),
                                controller.joyLeft.getY()));
        int horizontal =
                this.repeat.next(
                        1,
                        ConsoleNavigator.axisDirection(
                                controller.digitalPad.left.isPressed(),
                                controller.digitalPad.right.isPressed(),
                                controller.joyLeft.getX()));
        int scroll =
                this.repeat.next(
                        2,
                        ConsoleNavigator.axisDirection(false, false, controller.joyRight.getY()));
        GlfwGamepad pad = controller.getController();
        ControllerMapping.Physical pressed = null;

        for (ControllerMapping.Physical physical : ControllerMapping.Physical.values()) {
            boolean down = pad != null && physical.read(pad);
            if (down && !this.physicalDown[physical.ordinal()] && pressed == null) {
                pressed = physical;
            }

            this.physicalDown[physical.ordinal()] = down;
        }

        ControllerMapping.setCapturing(this.screen.waitingKeyEntry != null);
        if (this.screen.waitingKeyEntry != null) {
            if (pressed != null) {
                this.screen.waitingKeyEntry.bindController(pressed);
                this.screen.waitingKeyEntry = null;
                ControllerMapping.setCapturing(false);
                LegacySounds.press(true);
                controller.cancelButtonPresses();
            }
        } else {
            ConsoleEntryList target = this.screen.activeList();
            if (vertical != 0) {
                this.screen.move(target, vertical);
            }

            if (horizontal != 0) {
                this.screen.adjust(target, horizontal);
            }

            if (scroll != 0) {
                target.scroll(scroll);
            }

            if (controller.buttonA.pressedThisFrame()) {
                this.aPressedHere = true;
            } else if (this.aPressedHere && controller.buttonA.releasedThisFrame()) {
                this.aPressedHere = false;
                this.screen.activate(target);
            } else if (!controller.buttonA.isPressed()) {
                this.aPressedHere = false;
            }

            if (controller.buttonB.pressedThisFrame()) {
                this.screen.back();
            }

            if (!this.screen.hasDialog()) {
                if (controller.buttonX.pressedThisFrame()
                        && this.screen.onButtonX(this.screen.list.focused())) {
                    LegacySounds.press(true);
                }

                if (controller.buttonY.pressedThisFrame()
                        && this.screen.onButtonY(this.screen.list.focused())) {
                    LegacySounds.press(true);
                }

                if (controller.buttonStart.pressedThisFrame()) {
                    this.screen.goBack();
                }

                if (controller.buttonRightShoulder.pressedThisFrame()) {
                    this.screen.selectTab(this.screen.currentTab + 1, true);
                }

                if (controller.buttonLeftShoulder.pressedThisFrame()) {
                    this.screen.selectTab(this.screen.currentTab - 1, true);
                }
            }
        }
    }
}
