package useless.legacyui.gui.screens;

/**
 * Session state of the legacy creative screen: the selected tab and the first item row shown.
 *
 * <p>The values live past the screen instance on purpose: closing and reopening the screen resumes
 * on the same tab and row. {@link #get()} is the single shared instance.
 */
public final class CreativeUiState {
   private static final CreativeUiState INSTANCE = new CreativeUiState();
   private int tab = 0;
   private int row = 0;

   private CreativeUiState() {
   }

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
