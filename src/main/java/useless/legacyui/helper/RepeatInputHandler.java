package useless.legacyui.helper;

import net.minecraft.client.input.controller.IButton;

import java.util.HashMap;

public class RepeatInputHandler {
    /** GUI key-repeat delays in milliseconds (tab scrolling, list scrolling, crafting). */
    public static final int tabScrollRepeatDelay = 166;

    public static final int tabScrollInitialDelay = 150;
    public static final int verticalScrollRepeatDelay = 166;
    public static final int verticalScrollInitialDelay = 150;
    public static final int repeatCraftDelay = 100;
    public static final int initialCraftDelay = 300;
    public static HashMap<Integer, Long> timeMap = new HashMap<>();

    /**
     * Hold-to-repeat test for a controller button: true on the frame the button goes down, then
     * true again every {@code delayMillis} once it has been held past {@code minHoldTicks}.
     *
     * <p>The clauses must stay in this order. {@link #doRepeatInput(int, int)} records the repeat
     * time as a side effect, so it may only run once the button is known to be held; testing the
     * hold time first would change the repeat cadence. Callers still call {@link
     * #manualSuccess(int)} inside the branch, exactly as the hand-written conditions did.
     */
    public static boolean held(IButton button, int code, int delayMillis, int minHoldTicks) {
        return button.pressedThisFrame()
                || button.isPressed()
                        && doRepeatInput(code, delayMillis)
                        && button.getHoldTime() > minHoldTicks;
    }

    /** {@link #held(IButton, int, int, int)} for callers with no hold-time threshold. */
    public static boolean held(IButton button, int code, int delayMillis) {
        return held(button, code, delayMillis, Integer.MIN_VALUE);
    }

    public static boolean doRepeatInput(int code, int delay) {
        long delta = System.currentTimeMillis() - timeMap.getOrDefault(code, 0L);
        if (delta >= (long) delay) {
            manualSuccess(code);
            return true;
        } else {
            return false;
        }
    }

    public static void manualSuccess(int code) {
        timeMap.put(code, System.currentTimeMillis());
    }
}
