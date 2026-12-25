package useless.legacyui.gui.screens;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/**
 * Tab navigation shared by the crafting and creative screens: the wrap-and-clamp maths for a
 * requested tab index and the repeat loop that steps the selection in a direction.
 *
 * <p>Both screens keep the surrounding behaviour (selection sound, scroll and slot resets, the
 * container refresh) in their own {@code selectTab}; only the index arithmetic lives here.
 */
final class TabPager {
    private TabPager() {}

    /**
     * Wraps {@code requested} by one page step when it falls outside {@code [0, tabCount)}, then
     * clamps to the last tab so an empty category table still yields {@code -1} as it always has.
     */
    static int wrap(int requested, int tabCount) {
        int tab = requested;
        if (tab > tabCount - 1) {
            tab = tab - tabCount;
        } else if (tab < 0) {
            tab = tab + tabCount;
        }

        return Math.min(tab, tabCount - 1);
    }

    /** Steps one {@code selectTab} call per unit of {@code direction}. */
    static void scroll(int direction, IntSupplier currentTab, IntConsumer selectTab) {
        if (direction > 0) {
            while (direction > 0) {
                selectTab.accept(currentTab.getAsInt() + 1);
                direction--;
            }
        } else if (direction < 0) {
            while (direction < 0) {
                selectTab.accept(currentTab.getAsInt() - 1);
                direction++;
            }
        }
    }
}
