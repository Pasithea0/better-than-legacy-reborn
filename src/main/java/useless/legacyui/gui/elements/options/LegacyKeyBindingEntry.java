package useless.legacyui.gui.elements.options;

import net.minecraft.client.input.InputDevice;
import net.minecraft.client.option.KeyBinding;

import useless.legacyui.input.ControllerMapping;

public class LegacyKeyBindingEntry extends LegacyOptionEntry {
    private final String label;
    private final KeyBinding keyBinding;
    public boolean waitingForKey = false;

    public LegacyKeyBindingEntry(String label, KeyBinding keyBinding) {
        this.label = label;
        this.keyBinding = keyBinding;
    }

    @Override
    public void render(int mouseX, int mouseY, boolean focused) {
        this.drawButtonBackground(focused);
        this.drawStringShadow(
                this.font(),
                this.label,
                this.x + 6,
                this.y + (this.height - 8) / 2,
                this.textColor(focused));
        String key = this.waitingForKey ? "> ? <" : this.keyBinding.getKeyName();
        int keyColor =
                this.waitingForKey
                        ? 16777045
                        : (this.keyBinding.isDefault() ? this.textColor(focused) : 16755200);
        if (!this.waitingForKey) {
            for (ControllerMapping.Physical button :
                    ControllerMapping.buttonsFor(this.keyBinding)) {
                key = key + " / " + button.translatedName();
            }
        }

        this.drawStringShadow(
                this.font(),
                key,
                this.x + this.width - 6 - this.font().stringWidth(key),
                this.y + (this.height - 8) / 2,
                keyColor);
    }

    @Override
    public boolean activate() {
        this.waitingForKey = true;
        return true;
    }

    @Override
    public boolean secondaryAction() {
        return ControllerMapping.clearKeyBinding(this.keyBinding);
    }

    public void bindController(ControllerMapping.Physical button) {
        ControllerMapping.bindToKeyBinding(button, this.keyBinding);
        this.waitingForKey = false;
    }

    public void bindKeyboard(int key) {
        this.keyBinding.bind(InputDevice.keyboard, key);
        this.waitingForKey = false;
    }

    public void bindMouse(int button) {
        this.keyBinding.bind(InputDevice.mouse, button);
        this.waitingForKey = false;
    }

    public void unbind() {
        this.keyBinding.unbind();
        this.waitingForKey = false;
    }
}
