package useless.legacyui.gui.containers;

import it.unimi.dsi.fastutil.ints.IntList;

import net.minecraft.client.Minecraft;
import net.minecraft.core.InventoryAction;
import net.minecraft.core.achievement.stat.StatsCounter;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCrafting;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.gamemode.Gamemodes;
import net.minecraft.core.player.inventory.container.Container;
import net.minecraft.core.player.inventory.container.ContainerCrafting;
import net.minecraft.core.player.inventory.container.ContainerInventory;
import net.minecraft.core.player.inventory.container.ContainerResult;
import net.minecraft.core.player.inventory.menu.MenuAbstract;
import net.minecraft.core.player.inventory.slot.Slot;
import net.minecraft.core.player.inventory.slot.SlotResult;
import net.minecraft.core.util.helper.Color;
import net.minecraft.core.world.World;

import useless.legacyui.LegacyUI;
import useless.legacyui.gui.screens.CraftingUiState;
import useless.legacyui.gui.slots.SlotCraftingDisplayLegacy;
import useless.legacyui.gui.slots.SlotNull;
import useless.legacyui.gui.slots.SlotResizable;
import useless.legacyui.helper.InventoryHelper;
import useless.legacyui.settings.LegacySettings;
import useless.legacyui.sorting.CategoryRegistry;
import useless.legacyui.sorting.recipe.RecipeCategory;
import useless.legacyui.sorting.recipe.RecipeCost;
import useless.legacyui.sorting.recipe.RecipeGroup;

import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;

public class LegacyContainerCrafting extends MenuAbstract {
    public ContainerCrafting craftMatrix;
    public Container craftResult = new ContainerResult();
    private final World world;
    private final int x;
    private final int y;
    private final int z;
    private final int craftingSize;
    private final ContainerInventory inventoryPlayer;
    public static int inventorySlotsStart = 10;
    private RecipeCategory displayCategory = null;
    private RecipeGroup[] displayGroups = new RecipeGroup[0];

    public LegacyContainerCrafting(ContainerInventory inventoryplayer, int craftingSize) {
        this(inventoryplayer, null, 0, 0, 0, craftingSize);
    }

    public LegacyContainerCrafting(
            ContainerInventory inventoryplayer,
            World world,
            int x,
            int y,
            int z,
            int craftingSize) {
        if (craftingSize <= 4) {
            this.craftMatrix = new ContainerCrafting(this, 2, 2);
        } else {
            this.craftMatrix = new ContainerCrafting(this, 3, 3);
        }

        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
        this.craftingSize = craftingSize;
        this.inventoryPlayer = inventoryplayer;
    }

    public void craftingSlots(boolean showCraftingPreview) {
        boolean small = this.craftingSize <= 4;
        int inventoryX = small ? 118 : 152;
        this.addSlot(
                new SlotResult(
                        this.inventoryPlayer.player,
                        this.craftMatrix,
                        this.craftResult,
                        0,
                        showCraftingPreview ? -5000 : (small ? 82 : 107),
                        showCraftingPreview ? -5000 : 127));
        if (this.craftingSize <= 4) {
            for (int baseIterator = 0; baseIterator < 2; baseIterator++) {
                for (int subIterator = 0; subIterator < 2; subIterator++) {
                    this.addSlot(
                            new Slot(
                                    this.craftMatrix,
                                    subIterator + baseIterator * 2,
                                    17 + subIterator * 18,
                                    118 + baseIterator * 18));
                }
            }

            for (int var8 = 0; var8 < 4; var8++) {
                this.addSlot(
                        new SlotNull(
                                this.inventoryPlayer,
                                this.inventoryPlayer.getContainerSize() - 1 - var8,
                                -5000,
                                -5000));
            }
        } else {
            for (int baseIterator = 0; baseIterator < 3; baseIterator++) {
                for (int subIterator = 0; subIterator < 3; subIterator++) {
                    int x = showCraftingPreview ? -5000 : 20 + subIterator * 18;
                    int y = showCraftingPreview ? -5000 : 109 + baseIterator * 18;
                    this.addSlot(new Slot(this.craftMatrix, subIterator + baseIterator * 3, x, y));
                }
            }
        }

        inventorySlotsStart = this.slots.size();

        for (int var10 = 0; var10 < 3; var10++) {
            for (int subIterator = 0; subIterator < 9; subIterator++) {
                this.addSlot(
                        new SlotResizable(
                                this.inventoryPlayer,
                                subIterator + var10 * 9 + 9,
                                inventoryX + subIterator * 12,
                                112 + var10 * 12,
                                12));
            }
        }

        for (int var11 = 0; var11 < 9; var11++) {
            this.addSlot(
                    new SlotResizable(
                            this.inventoryPlayer, var11, inventoryX + var11 * 12, 154, 12));
        }

        this.slotsChanged(this.craftMatrix);
    }

    public RecipeGroup[] getDisplayGroups() {
        return this.displayGroups;
    }

    public void updateDisplayGroups(Player player) {
        boolean isInInventory = this.craftingSize <= 4;
        RecipeCategory category =
                CategoryRegistry.getRecipeCategories().get(CraftingUiState.get().getTab());
        RecipeEntryCrafting<?, ?> anchorRecipe = null;
        if (category == this.displayCategory
                && CraftingUiState.get().getSlot() < this.displayGroups.length) {
            anchorRecipe =
                    this.displayGroups[CraftingUiState.get().getSlot()].getRecipe(
                            CraftingUiState.get().getScroll(), isInInventory);
        }

        RecipeGroup[] sourceGroups = category.getRecipeGroups(isInInventory);
        RecipeGroup[] sortedGroups = new RecipeGroup[sourceGroups.length];

        for (int i = 0; i < sourceGroups.length; i++) {
            List<RecipeEntryCrafting<?, ?>> sortedRecipes = new ArrayList<>();
            List<RecipeEntryCrafting<?, ?>> otherRecipes = new ArrayList<>();

            for (RecipeEntryCrafting<?, ?> recipe : sourceGroups[i].getRecipes(false)) {
                if ((Boolean) LegacySettings.SORT_CRAFTABLE_FIRST.value
                        && this.canCraft(player, new RecipeCost(recipe))) {
                    sortedRecipes.add(recipe);
                } else {
                    otherRecipes.add(recipe);
                }
            }

            sortedRecipes.addAll(otherRecipes);
            sortedGroups[i] = new RecipeGroup(sortedRecipes);
        }

        this.displayCategory = category;
        this.displayGroups = sortedGroups;
        if (anchorRecipe != null) {
            CraftingUiState.get()
                    .setScroll(
                            Math.max(
                                    0,
                                    this.displayGroups[CraftingUiState.get().getSlot()]
                                            .getRecipes(isInInventory)
                                            .indexOf(anchorRecipe)));
        }
    }

    public void setRecipes(Player player, StatsCounter statCounter, boolean showCraftingPreview) {
        boolean isInInventory = this.craftingSize <= 4;
        int currentSlotId = CraftingUiState.get().getSlot();
        int currentScrollAmount = CraftingUiState.get().getScroll();
        int categoryIndex = CraftingUiState.get().getTab();
        RecipeCategory category = CategoryRegistry.getRecipeCategories().get(categoryIndex);

        for (RecipeGroup group : this.displayGroups) {
            LegacyUI.LOGGER.debug(
                    "CategoryGroup: "
                            + group.getOutputStack(0, isInInventory).getItem().namespaceID);
        }

        LegacyUI.LOGGER.debug(
                "Category: "
                        + category
                        + " | slotId: "
                        + currentSlotId
                        + " | currentScroll: "
                        + currentScrollAmount
                        + " | craftPreview: "
                        + showCraftingPreview);
        this.slots.clear();
        this.craftingSlots(showCraftingPreview);
        RecipeGroup[] craftingGroups = this.displayGroups;
        int visibleSlots = isInInventory ? 12 : 14;
        int rowOffset = CraftingUiState.get().getRowOffset();
        int index = 0;

        for (RecipeGroup group : craftingGroups) {
            int column = index - rowOffset;
            if (index == currentSlotId || column >= 0 && column < visibleSlots) {
                if (index == currentSlotId) {
                    RecipeEntryCrafting<?, ?> recipe =
                            group.getRecipe(currentScrollAmount, isInInventory);
                    boolean craftable = this.canCraft(player, new RecipeCost(recipe));
                    ItemStack item = (ItemStack) recipe.getOutput();
                    boolean discovered = isDicovered(item, statCounter, player);
                    this.addSlot(
                            new SlotCraftingDisplayLegacy(
                                    this.slots.size(),
                                    12 + 18 * column,
                                    51,
                                    item,
                                    discovered,
                                    !craftable,
                                    ((Color) LegacySettings.HIGHLIGHT_COLOR.value).value,
                                    false));
                    if (group.getRecipes(isInInventory).size() > 1) {
                        int idUpper = currentScrollAmount + 1;
                        int idLower = currentScrollAmount - 1;
                        item = group.getOutputStack(idUpper, isInInventory);
                        discovered = isDicovered(item, statCounter, player);
                        craftable =
                                this.canCraft(
                                        player,
                                        new RecipeCost(group.getRecipe(idUpper, isInInventory)));
                        this.addSlot(
                                new SlotCraftingDisplayLegacy(
                                        this.slots.size(),
                                        12 + 18 * column,
                                        72,
                                        item,
                                        discovered,
                                        !craftable,
                                        ((Color) LegacySettings.HIGHLIGHT_COLOR.value).value,
                                        false));
                        item = group.getOutputStack(idLower, isInInventory);
                        discovered = isDicovered(item, statCounter, player);
                        craftable =
                                this.canCraft(
                                        player,
                                        new RecipeCost(group.getRecipe(idLower, isInInventory)));
                        this.addSlot(
                                new SlotCraftingDisplayLegacy(
                                        this.slots.size(),
                                        12 + 18 * column,
                                        30,
                                        item,
                                        discovered,
                                        !craftable,
                                        ((Color) LegacySettings.HIGHLIGHT_COLOR.value).value,
                                        false));
                    }

                    int offset = showCraftingPreview ? 0 : 5000;
                    RecipeCost cost = new RecipeCost(recipe);
                    craftable = this.canCraft(player, cost);
                    item = (ItemStack) recipe.getOutput();
                    discovered = isDicovered(item, statCounter, player);
                    this.addSlot(
                            new SlotCraftingDisplayLegacy(
                                    this.slots.size(),
                                    isInInventory ? 78 : 103,
                                    123 + offset,
                                    item,
                                    discovered,
                                    !craftable,
                                    ((Color) LegacySettings.HIGHLIGHT_COLOR.value).value,
                                    26,
                                    false));
                    RecipeSymbol[] inputSymbols = InventoryHelper.getRecipeInput(recipe);

                    for (int j = 0; j < inputSymbols.length; j++) {
                        RecipeSymbol itemSymbol;
                        if (inputSymbols[j] != null) {
                            itemSymbol = inputSymbols[j];
                            List<ItemStack> resolved = itemSymbol.resolve();
                            item = resolved.get(0);
                        } else {
                            itemSymbol = null;
                            item = null;
                        }

                        discovered = isDicovered(item, statCounter, player);
                        RecipeSymbol[] costSymbols =
                                cost.costMap.keySet().toArray(new RecipeSymbol[0]);
                        int k = 0;
                        if (itemSymbol != null) {
                            for (int i = 0; i < costSymbols.length; i++) {
                                if (costSymbols[i].equals(itemSymbol)) {
                                    cost.costMap.put(
                                            costSymbols[i], cost.costMap.get(costSymbols[i]) - 1);
                                    k = i;
                                    break;
                                }
                            }
                        }

                        int num = cost.costMap.get(costSymbols[k]);
                        if (inputSymbols.length > 5) {
                            this.addSlot(
                                    new SlotCraftingDisplayLegacy(
                                            this.slots.size(),
                                            20 + 18 * (j % 3),
                                            109 + offset + 18 * (j / 3),
                                            item,
                                            discovered,
                                            InventoryHelper.itemsInInventory(
                                                                    this.inventoryPlayer,
                                                                    itemSymbol,
                                                                    cost.excludedInput)
                                                            <= num
                                                    && item != null,
                                            ((Color) LegacySettings.HIGHLIGHT_COLOR.value).value,
                                            true));
                        } else {
                            this.addSlot(
                                    new SlotCraftingDisplayLegacy(
                                            this.slots.size(),
                                            (isInInventory ? 17 : 29) + 18 * (j % 2),
                                            118 + offset + 18 * (j / 2),
                                            item,
                                            discovered,
                                            InventoryHelper.itemsInInventory(
                                                                    this.inventoryPlayer,
                                                                    itemSymbol,
                                                                    cost.excludedInput)
                                                            <= num
                                                    && item != null,
                                            ((Color) LegacySettings.HIGHLIGHT_COLOR.value).value,
                                            true));
                        }
                    }
                } else {
                    ItemStack item = group.getOutputStack(0, isInInventory);
                    boolean discovered = isDicovered(item, statCounter, player);
                    boolean craftable =
                            this.canCraft(
                                    player, new RecipeCost(group.getRecipe(0, isInInventory)));
                    this.addSlot(
                            new SlotCraftingDisplayLegacy(
                                    this.slots.size(),
                                    12 + 18 * column,
                                    51,
                                    item,
                                    discovered,
                                    !craftable,
                                    ((Color) LegacySettings.HIGHLIGHT_COLOR.value).value,
                                    false));
                }

                index++;
            } else {
                index++;
            }
        }

        for (Slot slot : this.slots) {
            if (slot.x > -1000) {
                slot.x += 26;
            }
        }
    }

    public boolean craft(Minecraft mc, int windowId) {
        boolean isInInventory = this.craftingSize <= 4;
        int currentSlotId = CraftingUiState.get().getSlot();
        int currentScrollAmount = CraftingUiState.get().getScroll();
        RecipeEntryCrafting<?, ?> recipe =
                this.displayGroups[currentSlotId].getRecipe(currentScrollAmount, isInInventory);
        RecipeCost recipeCost = new RecipeCost(recipe);
        RecipeSymbol[] recipeInput = InventoryHelper.getRecipeInput(recipe);
        if (this.canCraft(mc.thePlayer, recipeCost)) {
            for (int i = 0; i < recipeInput.length; i++) {
                int slotId =
                        InventoryHelper.findStackIndex(
                                mc.thePlayer.inventory.mainInventory,
                                recipeInput[i],
                                recipeCost.excludedInput);
                if (slotId != -1) {
                    if (slotId < 9) {
                        slotId += 36;
                    }

                    if (isInInventory) {
                        mc.playerController.handleInventoryMouseClick(
                                windowId,
                                InventoryAction.CLICK_LEFT,
                                new int[] {slotId},
                                mc.thePlayer);
                        mc.playerController.handleInventoryMouseClick(
                                windowId,
                                InventoryAction.CLICK_RIGHT,
                                new int[] {i + 1},
                                mc.thePlayer);
                        mc.playerController.handleInventoryMouseClick(
                                windowId,
                                InventoryAction.CLICK_LEFT,
                                new int[] {slotId},
                                mc.thePlayer);
                    } else if (recipeInput.length > 5) {
                        int offset = 1;
                        mc.playerController.handleInventoryMouseClick(
                                windowId,
                                InventoryAction.CLICK_LEFT,
                                new int[] {slotId + 1},
                                mc.thePlayer);
                        mc.playerController.handleInventoryMouseClick(
                                windowId,
                                InventoryAction.CLICK_RIGHT,
                                new int[] {i + 1},
                                mc.thePlayer);
                        mc.playerController.handleInventoryMouseClick(
                                windowId,
                                InventoryAction.CLICK_LEFT,
                                new int[] {slotId + 1},
                                mc.thePlayer);
                    } else {
                        mc.playerController.handleInventoryMouseClick(
                                windowId,
                                InventoryAction.CLICK_LEFT,
                                new int[] {slotId + 1},
                                mc.thePlayer);
                        mc.playerController.handleInventoryMouseClick(
                                windowId,
                                InventoryAction.CLICK_RIGHT,
                                new int[] {i + (i + 1) / 3 + 1},
                                mc.thePlayer);
                        mc.playerController.handleInventoryMouseClick(
                                windowId,
                                InventoryAction.CLICK_LEFT,
                                new int[] {slotId + 1},
                                mc.thePlayer);
                    }
                }
            }

            mc.playerController.handleInventoryMouseClick(
                    windowId, InventoryAction.MOVE_STACK, new int[] {0}, mc.thePlayer);
            mc.playerController.handleInventoryMouseClick(
                    windowId, InventoryAction.DROP, new int[] {0}, mc.thePlayer);
            return true;
        } else {
            return false;
        }
    }

    private boolean canCraft(Player player, RecipeCost cost) {
        boolean canCraft = true;

        for (Entry<RecipeSymbol, Integer> entry : cost.costMap.entrySet()) {
            canCraft =
                    canCraft
                            && InventoryHelper.itemsInInventory(
                                            player.inventory, entry.getKey(), cost.excludedInput)
                                    >= entry.getValue();
        }

        return canCraft;
    }

    public static boolean isDicovered(ItemStack item, StatsCounter statWriter, Player player) {
        if (!(Boolean) LegacySettings.CRAFTING_HIDE_UNDISCOVERED_ITEMS.value) {
            return true;
        } else if (player.getGamemode() == Gamemodes.CREATIVE) {
            return true;
        } else {
            return item == null
                    ? false
                    : statWriter.readStat(item.getItem().getStat("stat_picked_up")) > 0;
        }
    }

    public void slotsChanged(Container iinventory) {
        this.craftResult.setItem(0, Registries.RECIPES.findMatchingRecipe(this.craftMatrix));
    }

    public void onCraftGuiClosed(Player player) {
        super.onCraftGuiClosed(player);
        boolean insert = false;

        for (int i = 0; i < 9; i++) {
            ItemStack itemstack = this.craftMatrix.getItem(i);
            if (itemstack != null) {
                this.storeOrDropItem(player, itemstack);
                insert = true;
            }
        }

        if (insert) {
            player.world.playSoundAtEntity(player, player, "random.insert", 0.1F, 1.0F);
        }
    }

    public boolean stillValid(Player entityplayer) {
        if (this.craftingSize <= 4) {
            return true;
        } else {
            return this.world.getBlockId(this.x, this.y, this.z) != Blocks.WORKBENCH.id()
                    ? false
                    : entityplayer.distanceToSqr(
                                    (double) this.x + 0.5,
                                    (double) this.y + 0.5,
                                    (double) this.z + 0.5)
                            <= 64.0;
        }
    }

    public IntList getMoveSlots(InventoryAction action, Slot slot, int target, Player player) {
        if (this.craftingSize > 4) {
            if (slot.index == 0) {
                return this.getSlots(0, 1, false);
            }

            if (slot.index >= 1 && slot.index < 9) {
                return this.getSlots(1, 9, false);
            }

            if (action == InventoryAction.MOVE_SIMILAR) {
                if (slot.index >= 10 && slot.index <= 45) {
                    return this.getSlots(10, 36, false);
                }
            } else {
                if (slot.index >= 10 && slot.index <= 36) {
                    return this.getSlots(10, 27, false);
                }

                if (slot.index >= 37 && slot.index <= 45) {
                    return this.getSlots(37, 9, false);
                }
            }
        } else {
            if (slot.index == 0) {
                return this.getSlots(0, 1, false);
            }

            if (slot.index >= 1 && slot.index <= 4) {
                return this.getSlots(1, 4, false);
            }

            if (slot.index >= 5 && slot.index <= 8) {
                return this.getSlots(5, 4, false);
            }

            if (action == InventoryAction.MOVE_SIMILAR) {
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
        }

        return null;
    }

    public IntList getTargetSlots(InventoryAction action, Slot slot, int target, Player player) {
        if (this.craftingSize > 4) {
            if (slot.index >= 10 && slot.index <= 45) {
                if (target == 1) {
                    return this.getSlots(1, 9, false);
                } else if (slot.index >= 10 && slot.index <= 36) {
                    return this.getSlots(37, 9, false);
                } else {
                    return slot.index >= 37 && slot.index <= 45
                            ? this.getSlots(10, 27, false)
                            : null;
                }
            } else {
                return slot.index == 0 ? this.getSlots(10, 36, true) : this.getSlots(10, 36, false);
            }
        } else if (slot.index >= 9 && slot.index <= 44) {
            if (target == 1) {
                return this.getSlots(1, 4, false);
            } else if (target == 2) {
                return this.getSlots(5, 4, false);
            } else {
                return slot.index < 36 ? this.getSlots(36, 9, false) : this.getSlots(9, 27, false);
            }
        } else {
            return slot.index == 0 ? this.getSlots(9, 36, true) : this.getSlots(9, 36, false);
        }
    }

    public void handleHotbarSwap(int[] args, Player player) {
        if (args[0] <= (this.craftingSize <= 4 ? 35 : 36)) {
            super.handleHotbarSwap(args, player);
        }
    }

    public int getHotbarSlotId(int number) {
        return this.craftingSize <= 4 ? 35 + number : 36 + number;
    }
}
