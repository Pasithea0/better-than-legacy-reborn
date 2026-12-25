package useless.legacyui.gui.containers;

import it.unimi.dsi.fastutil.ints.IntList;

import net.minecraft.client.Minecraft;
import net.minecraft.core.InventoryAction;
import net.minecraft.core.block.entity.TileEntityFlag;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;
import net.minecraft.core.player.inventory.container.Container;
import net.minecraft.core.player.inventory.menu.MenuFlag;
import net.minecraft.core.player.inventory.slot.Slot;
import net.minecraft.core.player.inventory.slot.SlotDye;

import useless.legacyui.gui.screens.FlagUiState;
import useless.legacyui.gui.slots.SlotCraftingDisplayLegacy;
import useless.legacyui.helper.ArrayHelper;

import java.util.ArrayList;
import java.util.List;

public class LegacyContainerFlag extends MenuFlag {
    public Container inventory;
    public TileEntityFlag flag;
    public static List<Integer> dyesSlotsInventory = new ArrayList<>();
    public static List<Integer> dyesMetaAtSlot = new ArrayList<>();
    public static List<ItemStack> displayStacks = new ArrayList<>();
    private final Minecraft mc = Minecraft.getMinecraft();

    public LegacyContainerFlag(Container inv, TileEntityFlag flag) {
        super(inv, flag);
        this.flag = flag;
        this.inventory = inv;
        this.setSlots();
    }

    public void setSlots() {
        this.slots.clear();
        this.addSlot(new SlotDye(this.flag, 36, 129, 62));
        this.addSlot(new SlotDye(this.flag, 37, 129, 81));
        this.addSlot(new SlotDye(this.flag, 38, 129, 100));

        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 9; x++) {
                this.addSlot(new Slot(this.inventory, x + y * 9 + 9, 17008 + x * 18, 100 + y * 18));
            }
        }

        for (int i = 0; i < 9; i++) {
            this.addSlot(new Slot(this.inventory, i, 17008 + i * 18, 158));
        }

        this.findDyes();

        for (int i = 0; i < 6; i++) {
            ItemStack stack = null;
            if (i < displayStacks.size()) {
                stack =
                        displayStacks.get(
                                ArrayHelper.wrapAroundIndex(
                                        i + FlagUiState.get().getDyeScroll(),
                                        displayStacks.size()));
            }

            this.addSlot(
                    new SlotCraftingDisplayLegacy(
                            100 + i, 15 + 18 * i, 38, stack, true, false, -1));
        }
    }

    public void swapDye(int dyeSelected) {
        if (FlagUiState.get().getSelectedColor() < 3 && dyeSelected < dyesSlotsInventory.size()) {
            int slotId = dyesSlotsInventory.get(dyeSelected);
            if (slotId < 9) {
                slotId += 27;
            } else {
                slotId -= 9;
            }

            slotId += 3;
            this.mc.playerController.handleInventoryMouseClick(
                    this.containerId,
                    InventoryAction.MOVE_STACK,
                    new int[] {FlagUiState.get().getSelectedColor()},
                    this.mc.thePlayer);
            this.mc.playerController.handleInventoryMouseClick(
                    this.containerId,
                    InventoryAction.CLICK_LEFT,
                    new int[] {slotId},
                    this.mc.thePlayer);
            this.mc.playerController.handleInventoryMouseClick(
                    this.containerId,
                    InventoryAction.CLICK_LEFT,
                    new int[] {FlagUiState.get().getSelectedColor()},
                    this.mc.thePlayer);
            this.mc.playerController.handleInventoryMouseClick(
                    this.containerId,
                    InventoryAction.CLICK_LEFT,
                    new int[] {slotId},
                    this.mc.thePlayer);
        }

        this.setSlots();
    }

    public void findDyes() {
        dyesSlotsInventory.clear();
        dyesMetaAtSlot.clear();
        ItemStack[] mainInventory = this.mc.thePlayer.inventory.mainInventory;

        for (int i = 0; i < mainInventory.length; i++) {
            if (mainInventory[i] != null
                    && mainInventory[i].getItem() == Items.DYE
                    && !this.dyeAlreadyInList(mainInventory[i].getMetadata())) {
                dyesSlotsInventory.add(i);
                dyesMetaAtSlot.add(mainInventory[i].getMetadata());
            }
        }

        displayStacks.clear();

        for (int ix = 0; ix < dyesSlotsInventory.size(); ix++) {
            displayStacks.add(new ItemStack(Items.DYE.id, 1, dyesMetaAtSlot.get(ix)));
        }
    }

    private boolean dyeAlreadyInList(int meta) {
        for (int listMeta : dyesMetaAtSlot) {
            if (listMeta == meta) {
                return true;
            }
        }

        return false;
    }

    public IntList getMoveSlots(InventoryAction action, Slot slot, int target, Player player) {
        if (slot.index > 38) {
            return null;
        } else if (slot.index >= 0 && slot.index <= 2) {
            return this.getSlots(0, 3, false);
        } else if (action == InventoryAction.MOVE_SIMILAR) {
            return this.getSlots(3, 36, false);
        } else if (action == InventoryAction.MOVE_ALL) {
            return slot.index < 27 ? this.getSlots(3, 27, false) : this.getSlots(30, 9, false);
        } else {
            return null;
        }
    }

    public IntList getTargetSlots(InventoryAction action, Slot slot, int target, Player player) {
        if (slot.index > 38) {
            return null;
        } else {
            return slot.index >= 0 && slot.index <= 2
                    ? this.getSlots(3, 36, false)
                    : this.getSlots(0, 3, false);
        }
    }

    public void handleHotbarSwap(int[] args, Player player) {
        if (args[0] <= 38) {
            super.handleHotbarSwap(args, player);
        }
    }

    public int getHotbarSlotId(int number) {
        return 29 + number;
    }
}
