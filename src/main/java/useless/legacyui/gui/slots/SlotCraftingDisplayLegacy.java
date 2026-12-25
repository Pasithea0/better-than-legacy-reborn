package useless.legacyui.gui.slots;

import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.slot.Slot;

public class SlotCraftingDisplayLegacy extends Slot implements IResizable, IHighlightable {
    public ItemStack item;
    private final boolean highlighted;
    private final int highlightColor;
    private final int slotWidth;
    private final boolean drawStandardHighlight;

    public SlotCraftingDisplayLegacy(
            int id,
            int x,
            int y,
            ItemStack item,
            boolean discovered,
            boolean highlight,
            int color) {
        this(id, x, y, item, discovered, highlight, color, 18, false);
    }

    public SlotCraftingDisplayLegacy(
            int id,
            int x,
            int y,
            ItemStack item,
            boolean discovered,
            boolean highlight,
            int color,
            boolean drawStandardHighlight) {
        this(id, x, y, item, discovered, highlight, color, 18, drawStandardHighlight);
    }

    public SlotCraftingDisplayLegacy(
            int id,
            int x,
            int y,
            ItemStack item,
            boolean discovered,
            boolean highlight,
            int color,
            int width) {
        this(id, x, y, item, discovered, highlight, color, width, false);
    }

    public SlotCraftingDisplayLegacy(
            int id,
            int x,
            int y,
            ItemStack item,
            boolean discovered,
            boolean highlight,
            int color,
            int width,
            boolean drawStandardHighlight) {
        super(null, id, x, y);
        this.item = item;
        this.discovered = discovered;
        this.highlighted = highlight;
        this.highlightColor = color;
        this.slotWidth = width;
        this.drawStandardHighlight = drawStandardHighlight;
    }

    public ItemStack remove(int i) {
        return null;
    }

    public boolean hasItem() {
        return this.item != null;
    }

    public int getMaxStackSize() {
        return this.item.getMaxStackSize();
    }

    public ItemStack getItemStack() {
        return this.item;
    }

    public void onTake(ItemStack itemstack) {}

    public void setChanged() {}

    public void set(ItemStack itemstack) {}

    public boolean mayPlace(ItemStack itemstack) {
        return false;
    }

    public boolean enableDragAndPickup() {
        return false;
    }

    public boolean allowItemInteraction() {
        return false;
    }

    @Override
    public boolean isHighlighted() {
        return this.highlighted;
    }

    @Override
    public int getHighlightColor() {
        return this.highlightColor;
    }

    @Override
    public boolean drawStandardHighlight() {
        return this.drawStandardHighlight;
    }

    @Override
    public int getWidth() {
        return this.slotWidth;
    }
}
