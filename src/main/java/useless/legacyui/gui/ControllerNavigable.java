package useless.legacyui.gui;

/**
 * A screen that decides for itself whether the controller layer plays its default press sound and
 * snaps the cursor to slots.
 */
public interface ControllerNavigable {
    /**
     * @return true to let the controller layer play its default press sound on this screen
     */
    boolean playDefaultPressSound();

    /**
     * @return true to let the controller layer snap the cursor to slots on this screen
     */
    boolean enableDefaultSnapping();
}
