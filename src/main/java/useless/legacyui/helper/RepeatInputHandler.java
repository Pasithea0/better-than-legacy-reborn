package useless.legacyui.helper;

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
