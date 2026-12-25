package useless.legacyui.gui.elements.options;

import java.util.function.Supplier;

public class LegacyStatEntry extends LegacyOptionEntry {
    private final String label;
    private final Supplier<String> value;

    public LegacyStatEntry(String label, Supplier<String> value) {
        this.label = label;
        this.value = value;
    }

    @Override
    public void render(int mouseX, int mouseY, boolean focused) {
        this.drawButtonBackground(focused);
        int color = focused ? 16777120 : 16777215;
        this.drawStringShadow(
                this.font(), this.label, this.x + 6, this.y + (this.height - 8) / 2, color);
        String text = this.value.get();
        this.drawStringShadow(
                this.font(),
                text,
                this.x + this.width - 6 - this.font().stringWidth(text),
                this.y + (this.height - 8) / 2,
                color);
    }
}
