package useless.legacyui.gui.elements.options;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class LegacyButtonEntry extends LegacyOptionEntry {
    private final Supplier<String> label;
    private final Runnable action;
    private BooleanSupplier enabled = () -> true;

    public LegacyButtonEntry(String label, Runnable action) {
        this(() -> label, action);
    }

    public LegacyButtonEntry(Supplier<String> label, Runnable action) {
        this.label = label;
        this.action = action;
    }

    public LegacyButtonEntry withEnabled(BooleanSupplier enabled) {
        this.enabled = enabled;
        return this;
    }

    @Override
    public boolean isEnabled() {
        return this.enabled.getAsBoolean();
    }

    @Override
    public void render(int mouseX, int mouseY, boolean focused) {
        this.drawButtonBackground(focused);
        this.drawStringCenteredShadow(
                this.font(),
                this.label.get(),
                this.x + this.width / 2,
                this.y + (this.height - 8) / 2,
                this.textColor(focused));
    }

    @Override
    public boolean activate() {
        if (!this.isEnabled()) {
            return false;
        } else {
            this.action.run();
            return true;
        }
    }
}
