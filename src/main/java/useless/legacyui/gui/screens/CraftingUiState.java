package useless.legacyui.gui.screens;

/**
 * Session state of the legacy crafting screen: the selected tab, recipe slot, recipe scroll, the
 * row offset that keeps the slot column in view, and whether the crafting preview panel is shown.
 *
 * <p>{@code init()} resets the values when the screen opens, so a fresh screen always starts on the
 * first tab and slot. They live here rather than on the screen because the crafting container reads
 * and writes them while the screen is open. {@link #get()} is the single shared instance.
 */
public final class CraftingUiState {
    private static final CraftingUiState INSTANCE = new CraftingUiState();
    private int tab = 0;
    private int slot = 0;
    private int scroll = 0;
    private int rowOffset = 0;
    private boolean showCraftDisplay = false;

    private CraftingUiState() {}

    public static CraftingUiState get() {
        return INSTANCE;
    }

    public int getTab() {
        return this.tab;
    }

    public void setTab(int tab) {
        this.tab = tab;
    }

    public int getSlot() {
        return this.slot;
    }

    public void setSlot(int slot) {
        this.slot = slot;
    }

    public int getScroll() {
        return this.scroll;
    }

    public void setScroll(int scroll) {
        this.scroll = scroll;
    }

    public int getRowOffset() {
        return this.rowOffset;
    }

    public void setRowOffset(int rowOffset) {
        this.rowOffset = rowOffset;
    }

    public boolean isShowCraftDisplay() {
        return this.showCraftDisplay;
    }

    public void setShowCraftDisplay(boolean showCraftDisplay) {
        this.showCraftDisplay = showCraftDisplay;
    }
}
