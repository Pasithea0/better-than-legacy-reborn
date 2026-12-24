package useless.legacyui.settings;

import net.minecraft.client.input.controller.ControllerInput;
import net.minecraft.client.input.controller.IButton;
import net.minecraft.core.util.helper.ITranslatable;

/**
 * Controller buttons that can be bound to opening chat.
 * <p>
 * BTA has no controller path to chat at all, and every controller button already has an
 * in game action (see Minecraft.handleControllerInput), so this option is OFF by default
 * and the chosen button has to have its press cancelled for the frame chat opens, or its
 * default action would fire as well.
 * <p>
 * The display string is resolved by OptionEnum as "options.legacyui.controllerChatButton"
 * plus the lower case constant name, which is why this implements ITranslatable the same
 * way ControllerType does.
 */
public enum ControllerChatButton implements ITranslatable {
    OFF,
    BUTTON_A,
    BUTTON_B,
    BUTTON_X,
    BUTTON_Y,
    BUTTON_LEFT_SHOULDER,
    BUTTON_RIGHT_SHOULDER,
    BUTTON_LEFT_TRIGGER,
    BUTTON_RIGHT_TRIGGER,
    BUTTON_BACK,
    BUTTON_START,
    DIGITAL_UP,
    DIGITAL_DOWN,
    DIGITAL_LEFT,
    DIGITAL_RIGHT;

    public String getTranslationKey() {
        return this.name().toLowerCase();
    }

    /**
     * Returns the controller button this option is bound to, or null when the option is OFF
     * or no controller is connected.
     */
    public IButton getButton(ControllerInput controller) {
        if (controller == null) {
            return null;
        }
        switch (this) {
            case BUTTON_A:
                return controller.buttonA;
            case BUTTON_B:
                return controller.buttonB;
            case BUTTON_X:
                return controller.buttonX;
            case BUTTON_Y:
                return controller.buttonY;
            case BUTTON_LEFT_SHOULDER:
                return controller.buttonLeftShoulder;
            case BUTTON_RIGHT_SHOULDER:
                return controller.buttonRightShoulder;
            case BUTTON_LEFT_TRIGGER:
                return controller.buttonLeftTrigger;
            case BUTTON_RIGHT_TRIGGER:
                return controller.buttonRightTrigger;
            case BUTTON_BACK:
                return controller.buttonBack;
            case BUTTON_START:
                return controller.buttonStart;
            case DIGITAL_UP:
                return controller.digitalPad.up;
            case DIGITAL_DOWN:
                return controller.digitalPad.down;
            case DIGITAL_LEFT:
                return controller.digitalPad.left;
            case DIGITAL_RIGHT:
                return controller.digitalPad.right;
            case OFF:
            default:
                return null;
        }
    }
}
