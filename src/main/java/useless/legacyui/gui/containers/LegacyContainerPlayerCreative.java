package useless.legacyui.gui.containers;

import net.minecraft.core.enums.HumanArmorShape;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.ContainerInventory;
import net.minecraft.core.player.inventory.menu.MenuInventoryCreative;
import net.minecraft.core.player.inventory.slot.Slot;
import net.minecraft.core.player.inventory.slot.SlotArmor;
import net.minecraft.core.player.inventory.slot.SlotCreative;

import useless.legacyui.gui.screens.CreativeUiState;
import useless.legacyui.gui.slots.SlotNull;
import useless.legacyui.sorting.CategoryRegistry;
import useless.legacyui.sorting.item.ItemCategory;

public class LegacyContainerPlayerCreative extends MenuInventoryCreative {
    public static int slotsWide = 13;
    public static int slotsTall = 6;
    public static ContainerInventory inventory;

    public LegacyContainerPlayerCreative(ContainerInventory inventory) {
        super(inventory);
        LegacyContainerPlayerCreative.inventory = inventory;
        this.createSlots();
        this.setSlots();
    }

    public void createSlots() {
        this.slots.clear();

        for (int index = 0; index < 5; index++) {
            this.addSlot(new SlotNull(inventory, index, -5000, -5000));
        }

        for (int index = 0; index < 4; index++) {
            this.addSlot(
                    new SlotArmor(
                            this,
                            inventory,
                            36 + index,
                            -5000,
                            -5000,
                            HumanArmorShape.values()[index]));
        }

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                this.addSlot(new Slot(inventory, row * 9 + column + 9, -5000, -5000));
            }
        }

        for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(inventory, column, 56 + column * 18, 160));
        }

        this.creativeSlotsStart = this.slots.size();

        for (int i = 0; i < slotsWide * slotsTall; i++) {
            int x = i % slotsWide;
            int y = i / slotsWide;
            this.addSlot(
                    new SlotCreative(this.creativeSlotsStart + i, 12 + x * 18, 46 + y * 18, null));
        }

        this.addSlot(new SlotNull(inventory, this.slots.size(), 223, 160));
        this.addSlot(new SlotNull(inventory, this.slots.size(), 33, 160));
    }

    public int getCreativeSlotsStart() {
        return this.creativeSlotsStart;
    }

    public static int getTotalRows() {
        ItemCategory currentCategory =
                CategoryRegistry.getCreativeCategories().get(CreativeUiState.get().getTab());
        return (int) Math.ceil((double) currentCategory.itemStacks.length / (double) slotsWide);
    }

    public void setSlots() {
        ItemCategory currentCategory =
                CategoryRegistry.getCreativeCategories().get(CreativeUiState.get().getTab());

        for (int i = 0; i < slotsWide * slotsTall; i++) {
            int index = i + CreativeUiState.get().getRow() * slotsWide;
            ItemStack item;
            if (index < currentCategory.itemStacks.length && index >= 0) {
                item = currentCategory.itemStacks[index];
            } else {
                item = null;
            }

            ((SlotCreative) this.slots.get(this.creativeSlotsStart + i)).item = item;
        }
    }
}
