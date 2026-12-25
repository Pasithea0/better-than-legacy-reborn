package useless.legacyui.gui.screens;

import useless.legacyui.sorting.CategoryRegistry;

/**
 * Value object holding the crafting screen geometry: the resolved window rectangle, the tab strip
 * size, the visible recipe slot count and the side panel helpers.
 */
final class CraftingLayout {
    public final int guiX;
    public final int guiY;
    public final int windowWidth;
    public final int xSize;
    public final int ySize;
    public final int tabsPerPage;
    public final int visibleSlots;
    public final boolean isSmall;

    CraftingLayout(int screenWidth, int screenHeight, int craftingSize) {
        this.isSmall = craftingSize <= 4;
        this.tabsPerPage = this.isSmall ? 7 : 8;
        this.visibleSlots = this.isSmall ? 12 : 14;
        this.windowWidth = this.isSmall ? 239 : 273;
        this.xSize = this.windowWidth + 26;
        this.ySize = 175;
        this.guiX = (screenWidth - this.xSize) / 2 + 26;
        this.guiY = (screenHeight - this.ySize) / 2;
    }

    public int panelSlot(int type) {
        int slot = 0;

        for (int i = 0; i < type; i++) {
            if (CategoryRegistry.hasPanel(i)) {
                slot++;
            }
        }

        return slot;
    }

    public int panelCount() {
        int count = 0;

        for (int i = 0; i < 3; i++) {
            if (CategoryRegistry.hasPanel(i)) {
                count++;
            }
        }

        return count;
    }
}
