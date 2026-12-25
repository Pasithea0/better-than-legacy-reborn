package useless.legacyui.gui.slots;

import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.Container;
import net.minecraft.core.player.inventory.slot.Slot;

public class SlotNull extends Slot {
    public SlotNull(Container inventory, int id, int x, int y) {
        super(null, id, x, y);
    }

    public ItemStack remove(int i) {
        return null;
    }

    public boolean hasItem() {
        return false;
    }

    public int getMaxStackSize() {
        return 0;
    }

    public ItemStack getItemStack() {
        return null;
    }

    public boolean mayPlace(ItemStack itemstack) {
        return false;
    }

    public void onTake(ItemStack itemstack) {}

    public void setChanged() {}

    public Container getContainer() {
        return null;
    }

    public void set(ItemStack itemstack) {}

    public boolean enableDragAndPickup() {
        return false;
    }

    public boolean allowItemInteraction() {
        return false;
    }
}
