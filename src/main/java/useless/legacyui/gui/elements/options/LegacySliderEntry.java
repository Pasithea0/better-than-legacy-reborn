package useless.legacyui.gui.elements.options;

public abstract class LegacySliderEntry extends LegacyOptionEntry {
    private static final int KNOB_WIDTH = 8;

    protected abstract double getProgress();

    protected abstract void setProgress(double var1);

    protected abstract String getMessage();

    protected int getSteps() {
        return 0;
    }

    protected double getKeyStep() {
        return 0.05;
    }

    @Override
    public void render(int mouseX, int mouseY, boolean focused) {
        this.drawWidget(
                "minecraft:gui/widgets/slider/slider_background",
                this.x,
                this.y,
                this.width,
                this.height);
        int knobX =
                this.x + (int) Math.round(clamp(this.getProgress()) * (double) (this.width - 8));
        this.drawWidget(
                !this.isEnabled()
                        ? "minecraft:gui/widgets/slider/slider_disabled"
                        : (focused
                                ? "minecraft:gui/widgets/slider/slider_highlighted"
                                : "minecraft:gui/widgets/slider/slider"),
                knobX,
                this.y,
                8,
                this.height);
        this.drawStringCenteredShadow(
                this.font(),
                this.getMessage(),
                this.x + this.width / 2,
                this.y + (this.height - 8) / 2,
                this.textColor(focused));
    }

    @Override
    public boolean adjust(int direction) {
        if (!this.isEnabled()) {
            return false;
        } else {
            double old = this.getProgress();
            int steps = this.getSteps();
            double progress;
            if (steps > 1) {
                int index = (int) Math.round(old * (double) (steps - 1)) + direction;
                progress = (double) Math.max(0, Math.min(steps - 1, index)) / (double) (steps - 1);
            } else {
                double step = this.getKeyStep();
                progress =
                        clamp((double) Math.round((old + (double) direction * step) / step) * step);
            }

            if (Math.abs(progress - old) < 1.0E-6) {
                return false;
            } else {
                this.setProgress(progress);
                return true;
            }
        }
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY) {
        if (!this.isEnabled()) {
            return false;
        } else {
            this.mouseDragged(mouseX, mouseY);
            return true;
        }
    }

    @Override
    public boolean isDraggable() {
        return true;
    }

    @Override
    public void mouseDragged(int mouseX, int mouseY) {
        if (this.isEnabled()) {
            double progress = clamp(((double) (mouseX - this.x) - 4.0) / (double) (this.width - 8));
            int steps = this.getSteps();
            if (steps > 1) {
                progress =
                        (double) Math.round(progress * (double) (steps - 1)) / (double) (steps - 1);
            }

            if (Math.abs(progress - this.getProgress()) > 1.0E-6) {
                this.setProgress(progress);
            }
        }
    }

    protected static double clamp(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }
}
