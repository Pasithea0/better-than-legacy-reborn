package useless.legacyui.gui.elements.options;

import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.TextFieldElement;
import net.minecraft.client.input.InputType;
import net.minecraft.client.option.GameSettings;

import useless.legacyui.settings.LegacySettings;

import java.util.function.Consumer;

public class LegacyTextFieldEntry extends LegacyOptionEntry {
    public static final int FIELD_HEIGHT = 20;
    private static final int LABEL_WIDTH_PERCENT = 38;
    private final Screen screen;
    private final String label;
    private final String placeholder;
    private final int maxLength;
    private final Consumer<String> onChange;
    private String text;
    private TextFieldElement field;
    private int fieldX = Integer.MIN_VALUE;
    private int fieldWidth = -1;

    public LegacyTextFieldEntry(
            Screen screen,
            String label,
            String text,
            String placeholder,
            int maxLength,
            Consumer<String> onChange) {
        this.screen = screen;
        this.label = label;
        this.text = text == null ? "" : text;
        this.placeholder = placeholder == null ? "" : placeholder;
        this.maxLength = maxLength;
        this.onChange = onChange;
        this.height = 20;
    }

    private int labelWidth() {
        return this.label != null && !this.label.isEmpty() ? this.width * 38 / 100 : 0;
    }

    private TextFieldElement field() {
        int fx = this.x + this.labelWidth();
        int fw = this.width - this.labelWidth();
        if (this.field == null || this.fieldWidth != fw) {
            boolean focused = this.field != null && this.field.isFocused;
            this.field =
                    new TextFieldElement(
                            this.screen,
                            this.font(),
                            fx,
                            this.y,
                            fw,
                            this.height,
                            this.text,
                            this.placeholder);
            this.field.setMaxStringLength(this.maxLength);
            this.field.setFocused(focused);
            this.fieldWidth = fw;
        }

        this.field.xPosition = fx;
        this.field.yPosition = this.y;
        this.fieldX = fx;
        return this.field;
    }

    public String getText() {
        return this.field != null ? this.field.getText() : this.text;
    }

    public void setText(String newText) {
        this.text = newText == null ? "" : newText;
        if (this.field != null) {
            this.field.setText(this.text);
        }

        this.onChange.accept(this.text);
    }

    public void setPlaceholder(String newPlaceholder) {
        if (this.field != null) {
            this.field.setPlaceholder(newPlaceholder);
        }
    }

    public void tick() {
        if (this.field != null) {
            this.field.updateCursorCounter();
            String current = this.field.getText();
            if (!current.equals(this.text)) {
                this.text = current;
                this.onChange.accept(this.text);
            }
        }
    }

    public boolean isEditing() {
        return this.field != null && this.field.isFocused;
    }

    public void setEditing(boolean editing) {
        this.field().setFocused(editing);
    }

    public void keyTyped(char character, int key) {
        this.field().textboxKeyTyped(character, key);
        this.tick();
    }

    @Override
    public void render(int mouseX, int mouseY, boolean focused) {
        TextFieldElement textField = this.field();
        if (this.labelWidth() > 0) {
            if (focused) {
                this.drawWidget(
                        "minecraft:gui/widgets/button/button_highlighted",
                        this.x,
                        this.y,
                        this.labelWidth() - 2,
                        this.height);
                this.drawStringShadow(
                        this.font(),
                        this.label,
                        this.x + 4,
                        this.y + (this.height - 8) / 2,
                        this.textColor(true));
            } else {
                this.drawStringNoShadow(
                        this.font(),
                        this.label,
                        this.x + 4,
                        this.y + (this.height - 8) / 2,
                        LegacySettings.guiTextColor());
            }
        } else if (focused) {
            this.drawWidget(
                    "minecraft:gui/widgets/button/button_highlighted",
                    this.x - 2,
                    this.y - 2,
                    this.width + 4,
                    this.height + 4);
        }

        textField.drawTextBox();
        textField.updateCursor(this.mc, mouseX, mouseY);
    }

    @Override
    public boolean activate() {
        TextFieldElement textField = this.field();
        if (this.mc.inputType != InputType.CONTROLLER
                && !(Boolean) GameSettings.FORCE_ONSCREEN_KEYBOARD.value) {
            textField.setFocused(true);
        } else {
            textField.mouseClicked(
                    textField.xPosition + textField.width / 2,
                    textField.yPosition + textField.height / 2,
                    0);
        }

        return true;
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY) {
        TextFieldElement textField = this.field();
        textField.mouseClicked(mouseX, mouseY, 0);
        if (!textField.isFocused && mouseX >= this.fieldX) {
            textField.setFocused(true);
        }

        return false;
    }

    @Override
    public void onFocusLost() {
        if (this.field != null) {
            this.field.setFocused(false);
        }
    }
}
