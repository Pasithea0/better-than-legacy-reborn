package useless.legacyui.gui.elements.options;

import net.minecraft.client.gui.ItemElement;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.core.item.ItemStack;

import useless.legacyui.gui.Draw;
import useless.legacyui.gui.console.SharpText;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class LegacyListItemEntry extends LegacyOptionEntry {
    public static final int ITEM_HEIGHT = 32;
    private static ItemElement itemRenderer;
    private final Supplier<String> title;
    private final Supplier<String> line1;
    private final Supplier<String> line2;
    private ItemStack icon;
    private LegacyListItemEntry.IconRenderer iconRenderer;
    private Runnable action;
    private Runnable secondary;
    private BooleanSupplier marked = () -> false;
    private float iconAspect = 1.0F;

    public LegacyListItemEntry(
            Supplier<String> title, Supplier<String> line1, Supplier<String> line2) {
        this.title = title;
        this.line1 = line1;
        this.line2 = line2;
        this.height = 32;
    }

    public LegacyListItemEntry withIcon(ItemStack icon) {
        this.icon = icon;
        return this;
    }

    public LegacyListItemEntry withIcon(LegacyListItemEntry.IconRenderer iconRenderer) {
        this.iconRenderer = iconRenderer;
        return this;
    }

    public LegacyListItemEntry withIconAspect(float aspect) {
        this.iconAspect = aspect;
        return this;
    }

    public LegacyListItemEntry onActivate(Runnable action) {
        this.action = action;
        return this;
    }

    public LegacyListItemEntry onSecondary(Runnable secondary) {
        this.secondary = secondary;
        return this;
    }

    public LegacyListItemEntry marked(BooleanSupplier marked) {
        this.marked = marked;
        return this;
    }

    @Override
    public void render(int mouseX, int mouseY, boolean focused) {
        this.drawButtonBackground(focused);
        if (this.marked.getAsBoolean()) {
            bindTexture();
            Draw.drawNineSlice(
                    this,
                    this.x + 1,
                    this.y + 1,
                    this.width - 2,
                    this.height - 2,
                    96,
                    0,
                    16,
                    16,
                    2,
                    0.00390625);
        }

        int iconSize = this.height - 8;
        int textX = this.x + 6;
        if (this.iconRenderer != null) {
            this.iconRenderer.render(this, this.x + 4, this.y + 4, iconSize);
            GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            textX = this.x + 4 + Math.round((float) iconSize * this.iconAspect) + 4;
        } else if (this.icon != null) {
            if (itemRenderer == null) {
                itemRenderer = new ItemElement(this.mc);
            }

            itemRenderer.render(
                    this.icon, this.x + 4 + (iconSize - 16) / 2, this.y + (this.height - 16) / 2);
            GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            textX = this.x + 4 + iconSize + 4;
        }

        int maxWidth = (int) ((float) (this.x + this.width - 4 - textX) / SharpText.widthFactor());
        int color = !this.isEnabled() ? 10526880 : (focused ? 16777120 : 16777215);
        this.drawText(this.fit(this.title.get(), maxWidth), textX, this.y + 3, color, true);
        String first = this.line1 == null ? null : this.line1.get();
        String second = this.line2 == null ? null : this.line2.get();
        if (first != null) {
            this.drawText(this.fit(first, maxWidth), textX, this.y + 13, color, true);
        }

        if (second != null) {
            this.drawText(this.fit(second, maxWidth), textX, this.y + 22, color, true);
        }
    }

    private void drawText(String text, int textX, int textY, int color, boolean shadow) {
        if (shadow) {
            this.drawStringShadow(this.font(), text, textX, textY, color);
        } else {
            this.drawStringNoShadow(this.font(), text, textX, textY, color);
        }
    }

    private String fit(String text, int maxWidth) {
        if (text != null && this.font().stringWidth(text) > maxWidth) {
            String cut = text;

            while (!cut.isEmpty() && this.font().stringWidth(cut + "...") > maxWidth) {
                cut = cut.substring(0, cut.length() - 1);
            }

            return cut + "...";
        } else {
            return text;
        }
    }

    @Override
    public boolean activate() {
        if (this.action == null) {
            return false;
        } else {
            this.action.run();
            return true;
        }
    }

    @Override
    public boolean secondaryAction() {
        if (this.secondary == null) {
            return false;
        } else {
            this.secondary.run();
            return true;
        }
    }

    public interface IconRenderer {
        void render(LegacyListItemEntry var1, int var2, int var3, int var4);
    }
}
