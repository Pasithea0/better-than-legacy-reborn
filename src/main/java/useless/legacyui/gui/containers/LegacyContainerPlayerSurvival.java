package useless.legacyui.gui.containers;

import it.unimi.dsi.fastutil.ints.IntList;

import net.minecraft.core.InventoryAction;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.enums.HumanArmorShape;
import net.minecraft.core.player.inventory.container.ContainerInventory;
import net.minecraft.core.player.inventory.menu.MenuInventory;
import net.minecraft.core.player.inventory.slot.Slot;
import net.minecraft.core.player.inventory.slot.SlotArmor;

import useless.legacyui.gui.slots.SlotNull;

public class LegacyContainerPlayerSurvival extends MenuInventory {
    public LegacyContainerPlayerSurvival(ContainerInventory inventory) {
        super(inventory);
        this.slots.clear();

        for (int index = 0; index < 5; index++) {
            this.addSlot(new SlotNull(this.inventory, index, -5000, -5000));
        }

        for (int index = 0; index < 4; index++) {
            this.addSlot(
                    new SlotArmor(
                            this,
                            inventory,
                            36 + index,
                            49,
                            8 + index * 18,
                            HumanArmorShape.values()[index]));
        }

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                this.addSlot(
                        new Slot(
                                inventory, column + (row + 1) * 9, 8 + column * 18, 94 + row * 18));
            }
        }

        for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(inventory, column, 8 + column * 18, 152));
        }
    }

    public IntList getMoveSlots(
            InventoryAction inventoryAction, Slot slot, int i, Player entityPlayer) {
        if (slot.index >= 5 && slot.index <= 8) {
            return this.getSlots(5, 4, false);
        } else {
            if (inventoryAction == InventoryAction.MOVE_SIMILAR) {
                if (slot.index >= 9 && slot.index <= 44) {
                    return this.getSlots(9, 36, false);
                }
            } else {
                if (slot.index >= 9 && slot.index <= 35) {
                    return this.getSlots(9, 27, false);
                }

                if (slot.index >= 36 && slot.index <= 44) {
                    return this.getSlots(36, 9, false);
                }
            }

            return null;
        }
    }

    public IntList getTargetSlots(
            InventoryAction inventoryAction, Slot slot, int target, Player entityPlayer) {
        if (slot.index < 9 || slot.index > 44) {
            return this.getSlots(9, 36, false);
        } else if (target == 2) {
            return this.getSlots(5, 4, false);
        } else {
            return slot.index < 36 ? this.getSlots(36, 9, false) : this.getSlots(9, 27, false);
        }
    }
}
