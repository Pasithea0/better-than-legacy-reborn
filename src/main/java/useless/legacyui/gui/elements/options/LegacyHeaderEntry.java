package useless.legacyui.gui.elements.options;

import useless.legacyui.settings.LegacySettings;

public class LegacyHeaderEntry extends LegacyOptionEntry {
    private final String label;
    private boolean lightText = false;

    public LegacyHeaderEntry(String label) {
        this.label = label;
    }

    public LegacyHeaderEntry lightText() {
        this.lightText = true;
        return this;
    }

    @Override
    public boolean isFocusable() {
        return false;
    }

    @Override
    public void render(int mouseX, int mouseY, boolean focused) {
        int color = LegacySettings.guiTextColor();
        int textWidth = this.font().stringWidth(this.label);
        int center = this.x + this.width / 2;
        if (this.lightText) {
            this.drawStringCenteredShadow(this.font(), this.label, center, this.y + 5, 16777215);
        } else {
            this.drawStringCenteredNoShadow(this.font(), this.label, center, this.y + 5, color);
        }

        int lineY = this.y + 8;
        int lineColor =
                0xFF000000
                        | ((Boolean) LegacySettings.ENABLE_LEGACY_DARK_MODE.value
                                ? 5263440
                                : 5592405);
        this.drawRect(this.x + 2, lineY, center - textWidth / 2 - 6, lineY + 1, lineColor);
        this.drawRect(
                center + textWidth / 2 + 6, lineY, this.x + this.width - 2, lineY + 1, lineColor);
    }
}
