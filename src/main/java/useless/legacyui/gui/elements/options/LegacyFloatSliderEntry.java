package useless.legacyui.gui.elements.options;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class LegacyFloatSliderEntry extends LegacySliderEntry {
    private final String label;
    private final Supplier<Float> getter;
    private final Consumer<Float> setter;
    private final float min;
    private final float max;
    private final Supplier<String> valueText;

    public LegacyFloatSliderEntry(
            String label,
            Supplier<Float> getter,
            Consumer<Float> setter,
            float min,
            float max,
            Supplier<String> valueText) {
        this.label = label;
        this.getter = getter;
        this.setter = setter;
        this.min = min;
        this.max = max;
        this.valueText = valueText;
    }

    @Override
    protected double getProgress() {
        return this.max == this.min
                ? 0.0
                : (double) (this.getter.get() - this.min) / (double) (this.max - this.min);
    }

    @Override
    protected void setProgress(double progress) {
        this.setter.accept(
                (float) ((double) this.min + clamp(progress) * (double) (this.max - this.min)));
    }

    @Override
    protected String getMessage() {
        return this.label + ": " + this.valueText.get();
    }
}
