package useless.legacyui.gui.elements.options;

import net.minecraft.client.option.OptionToggleable;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class LegacyToggleableSliderEntry extends LegacySliderEntry {
    private final String label;
    private final OptionToggleable<?> option;
    private final boolean applyLater;
    private final BooleanSupplier enabled;
    private final Supplier<String> valueText;
    private boolean pendingUpdate = false;

    public LegacyToggleableSliderEntry(
            String label,
            OptionToggleable<?> option,
            boolean applyLater,
            BooleanSupplier enabled,
            Supplier<String> valueText) {
        this.label = label;
        this.option = option;
        this.applyLater = applyLater;
        this.enabled = enabled;
        this.valueText = valueText;
    }

    @Override
    public boolean isEnabled() {
        return this.enabled.getAsBoolean();
    }

    @Override
    protected int getSteps() {
        return this.option.size();
    }

    @Override
    protected double getProgress() {
        return this.option.size() > 1
                ? (double) this.option.getValueIndex() / (double) (this.option.size() - 1)
                : 0.0;
    }

    @Override
    protected void setProgress(double progress) {
        this.option.setValueWithIndex(
                (int) Math.round(clamp(progress) * (double) (this.option.size() - 1)));
        if (this.applyLater) {
            this.pendingUpdate = true;
        } else {
            this.option.onUpdate();
        }
    }

    @Override
    public void onFocusLost() {
        if (this.pendingUpdate) {
            this.pendingUpdate = false;
            this.option.onUpdate();
        }
    }

    @Override
    protected String getMessage() {
        return this.label + ": " + this.valueText.get();
    }
}
