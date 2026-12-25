package useless.legacyui.gui.elements.options;

import useless.legacyui.gui.Draw;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class LegacyTickBoxEntry extends LegacyOptionEntry {
    private static final int BOX_SIZE = 12;
    private final String label;
    private final BooleanSupplier getter;
    private final Consumer<Boolean> setter;

    public LegacyTickBoxEntry(String label, BooleanSupplier getter, Consumer<Boolean> setter) {
        this.label = label;
        this.getter = getter;
        this.setter = setter;
    }

    @Override
    public void render(int mouseX, int mouseY, boolean focused) {
        this.drawButtonBackground(focused);
        int boxX = this.x + 4;
        int boxY = this.y + (this.height - 12) / 2;
        bindTexture();
        Draw.drawNineSlice(this, boxX, boxY, 12, 12, 32, 0, 16, 16, 1, 0.00390625);
        if (this.getter.getAsBoolean()) {
            Draw.drawTexturedModalRect(
                    this, (double) boxX, (double) boxY, 80.0, 0.0, 12.0, 12.0, 0.00390625);
        }

        this.drawStringShadow(
                this.font(),
                this.label,
                boxX + 12 + 6,
                this.y + (this.height - 8) / 2,
                this.textColor(focused));
    }

    @Override
    public boolean activate() {
        this.setter.accept(!this.getter.getAsBoolean());
        return true;
    }
}
