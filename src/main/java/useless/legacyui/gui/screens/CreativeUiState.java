package useless.legacyui.gui.screens;

/**
 * Session state of the legacy creative screen: the selected tab and the first item row shown.
 *
 * <p>{@code init()} resets the values when the screen opens, so a fresh screen always starts on the
 * first tab and row. They live here rather than on the screen because the creative container reads
 * them while the screen is open. {@link #get()} is the single shared instance.
 */
public final class CreativeUiState {
    private static final CreativeUiState INSTANCE = new CreativeUiState();
    private int tab = 0;
    private int row = 0;

    private CreativeUiState() {}

    public static CreativeUiState get() {
        return INSTANCE;
    }

    public int getTab() {
        return this.tab;
    }

    public void setTab(int tab) {
        this.tab = tab;
    }

    public int getRow() {
        return this.row;
    }

    public void setRow(int row) {
        this.row = row;
    }
}
