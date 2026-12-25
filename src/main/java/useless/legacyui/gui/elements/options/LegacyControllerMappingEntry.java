package useless.legacyui.gui.elements.options;

import useless.legacyui.input.ControllerMapping;

public class LegacyControllerMappingEntry extends LegacyOptionEntry {
    public final ControllerMapping.Physical button;
    public boolean waiting = false;

    public LegacyControllerMappingEntry(ControllerMapping.Physical button) {
        this.button = button;
    }

    @Override
    public void render(int mouseX, int mouseY, boolean focused) {
        this.drawButtonBackground(focused);
        this.drawStringShadow(
                this.font(),
                this.button.translatedName(),
                this.x + 6,
                this.y + (this.height - 8) / 2,
                this.textColor(focused));
        String target = this.waiting ? "> ? <" : ControllerMapping.describe(this.button);
        int color =
                this.waiting
                        ? 16777045
                        : (ControllerMapping.isCustomized(this.button)
                                ? 16755200
                                : this.textColor(focused));
        this.drawStringShadow(
                this.font(),
                target,
                this.x + this.width - 6 - this.font().stringWidth(target),
                this.y + (this.height - 8) / 2,
                color);
    }

    @Override
    public boolean activate() {
        this.waiting = true;
        return true;
    }

    @Override
    public boolean secondaryAction() {
        if (!ControllerMapping.isCustomized(this.button)) {
            return false;
        } else {
            ControllerMapping.reset(this.button);
            return true;
        }
    }
}
