package useless.legacyui.controller;

import net.minecraft.client.input.InputHandler;
import net.minecraft.client.input.controller.Button;
import net.minecraft.client.input.controller.ControllerInput;

/**
 * Decides whether the player's input recently came from a controller rather than the keyboard.
 *
 * <p>Remembers the last pressed controller button and whether the keyboard has been used at all.
 * The duplicate-input and controller-mode mixins read this to drop the key/mouse events a mapped
 * controller button generates, and to keep the controller highlights up while it is the active
 * device.
 */
public final class ControllerActivity {
    public static final int DUPLICATE_WINDOW = 400;
    private static long lastButtonTime = 0L;
    private static boolean keyboardUsed = false;

    private ControllerActivity() {}

    public static void update(ControllerInput controller) {
        if (controller != null) {
            for (Button button : controller.buttons) {
                if (button.isPressed()) {
                    lastButtonTime = System.currentTimeMillis();
                    return;
                }
            }
        }
    }

    public static void markActive() {
        lastButtonTime = System.currentTimeMillis();
    }

    public static void markKeyboardUsed() {
        keyboardUsed = true;
    }

    public static boolean isStartupControllerMode() {
        if (!keyboardUsed && InputHandler.controllers != null) {
            for (ControllerInput controller : InputHandler.controllers) {
                if (controller != null) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    public static boolean isRecent() {
        return System.currentTimeMillis() - lastButtonTime < DUPLICATE_WINDOW;
    }
}
