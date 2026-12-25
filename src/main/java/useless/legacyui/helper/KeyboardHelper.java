package useless.legacyui.helper;

import org.lwjgl.input.Keyboard;

import java.util.BitSet;

public class KeyboardHelper {
    private static final int keysSize = 256;
    private static final BitSet keysPressed = new BitSet(256);
    private static final int[] holdTimes = new int[256];
    private static final int[] repeatSuccessTimes = new int[256];
    private static long prevUpdateTime = -1L;

    private static boolean isValidKeyCode(int keyCode) {
        return keyCode >= 0 && keyCode < 256;
    }

    public static boolean isKeyPressedThisFrame(int keyCode) {
        return !isValidKeyCode(keyCode)
                ? false
                : keysPressed.get(keyCode) && holdTimes[keyCode] == 0;
    }

    public static boolean isKeyHeld(int keyCode) {
        return !isValidKeyCode(keyCode) ? false : keysPressed.get(keyCode);
    }

    public static int getKeyHoldTime(int keycode) {
        return !isValidKeyCode(keycode) ? 0 : holdTimes[keycode];
    }

    public static boolean repeatInput(int keycode, int repeatDelay, int initialDelay) {
        if (!isValidKeyCode(keycode)) {
            return false;
        } else if (isKeyPressedThisFrame(keycode)) {
            return true;
        } else if (getKeyHoldTime(keycode) < initialDelay) {
            return false;
        } else if (getKeyHoldTime(keycode) - initialDelay
                > repeatDelay * (repeatSuccessTimes[keycode] + 1)) {
            repeatSuccessTimes[keycode]++;
            return true;
        } else {
            return false;
        }
    }

    public static void resetKey(int keycode) {
        if (isValidKeyCode(keycode)) {
            repeatSuccessTimes[keycode] = 0;
            holdTimes[keycode] = 0;
            keysPressed.set(keycode, false);
        }
    }

    public static void update() {
        if (prevUpdateTime == -1L) {
            prevUpdateTime = System.currentTimeMillis();
        }

        long deltaTime = System.currentTimeMillis() - prevUpdateTime;
        prevUpdateTime = System.currentTimeMillis();

        for (int i = 0; i < 256; i++) {
            if (keysPressed.get(i)) {
                holdTimes[i] = (int) ((long) holdTimes[i] + deltaTime);
            } else {
                holdTimes[i] = 0;
                repeatSuccessTimes[i] = 0;
            }

            keysPressed.set(i, Keyboard.isKeyDown(i));
        }
    }
}
