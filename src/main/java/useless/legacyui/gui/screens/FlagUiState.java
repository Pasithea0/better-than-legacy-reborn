package useless.legacyui.gui.screens;

/**
 * Session state of the legacy flag editor: the selected color, the first visible dye slot and the
 * selected dye cursor position.
 *
 * <p>The values live past the screen instance on purpose: closing and reopening the editor resumes
 * on the same color and dye row. {@link #get()} is the single shared instance.
 */
public final class FlagUiState {
    private static final FlagUiState INSTANCE = new FlagUiState();
    private int selectedColor = 0;
    private int dyeScroll = 0;
    private int cursorX = 0;

    private FlagUiState() {}

    public static FlagUiState get() {
        return INSTANCE;
    }

    public int getSelectedColor() {
        return this.selectedColor;
    }

    public void setSelectedColor(int selectedColor) {
        this.selectedColor = selectedColor;
    }

    public int getDyeScroll() {
        return this.dyeScroll;
    }

    public void setDyeScroll(int dyeScroll) {
        this.dyeScroll = dyeScroll;
    }

    public int getCursorX() {
        return this.cursorX;
    }

    public void setCursorX(int cursorX) {
        this.cursorX = cursorX;
    }
}
