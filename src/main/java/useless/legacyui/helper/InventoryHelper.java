package useless.legacyui.helper;

import net.minecraft.client.gui.guidebook.SlotGuidebook;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCrafting;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShaped;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShapeless;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.Container;
import net.minecraft.core.player.inventory.slot.Slot;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InventoryHelper {
    public static Map<RecipeEntryCrafting<?, ?>, List<SlotGuidebook>> recipeMap = new HashMap<>();
    public static Map<RecipeEntryCrafting<?, ?>, ItemStack> dyeRecipeOutputs = new HashMap<>();

    public static int itemsInInventory(Container inventory, ItemStack itemToFind) {
        if (inventory == null) {
            return -1;
        } else if (itemToFind == null) {
            return -1;
        } else {
            int itemCount = 0;
            int stackCount = 0;

            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ItemStack itemStack = inventory.getItem(i);
                if (itemStack != null && itemStack.isItemEqual(itemToFind)) {
                    itemCount += itemStack.stackSize;
                    stackCount++;
                }
            }

            return Math.max(itemCount, stackCount);
        }
    }

    public static int itemsInInventory(List<Slot> slots, ItemStack itemToFind) {
        if (slots == null) {
            return -1;
        } else if (itemToFind == null) {
            return -1;
        } else {
            int itemCount = 0;
            int stackCount = 0;

            for (Slot slot : slots) {
                ItemStack itemStack = slot.getItemStack();
                if (itemStack != null
                        && itemStack.itemID == itemToFind.itemID
                        && itemStack.getMetadata() == itemToFind.getMetadata()) {
                    itemCount += itemStack.stackSize;
                    stackCount++;
                }
            }

            return Math.max(itemCount, stackCount);
        }
    }

    public static int itemsInInventory(Container inventory, RecipeSymbol matchingSymbol) {
        if (inventory == null) {
            return -1;
        } else if (matchingSymbol == null) {
            return -1;
        } else {
            int itemCount = 0;
            int stackCount = 0;
            int size = inventory.getContainerSize();

            for (int i = 0; i < size; i++) {
                ItemStack itemStack = inventory.getItem(i);
                if (matchingSymbol.matches(itemStack)) {
                    itemCount += itemStack.stackSize;
                    stackCount++;
                }
            }

            return Math.max(itemCount, stackCount);
        }
    }

    public static int findStackIndex(ItemStack[] inventory, RecipeSymbol matchingSymbol) {
        return findStackIndex(inventory, matchingSymbol, null);
    }

    public static int findStackIndex(
            ItemStack[] inventory, RecipeSymbol matchingSymbol, ItemStack excluded) {
        if (matchingSymbol != null) {
            for (int i = 0; i < inventory.length; i++) {
                if (matchingSymbol.matches(inventory[i]) && !isSameItem(inventory[i], excluded)) {
                    return i;
                }
            }
        }

        return -1;
    }

    public static int itemsInInventory(
            Container inventory, RecipeSymbol matchingSymbol, ItemStack excluded) {
        if (excluded == null) {
            return itemsInInventory(inventory, matchingSymbol);
        } else if (inventory == null) {
            return -1;
        } else if (matchingSymbol == null) {
            return -1;
        } else {
            int itemCount = 0;
            int stackCount = 0;
            int size = inventory.getContainerSize();

            for (int i = 0; i < size; i++) {
                ItemStack itemStack = inventory.getItem(i);
                if (matchingSymbol.matches(itemStack) && !isSameItem(itemStack, excluded)) {
                    itemCount += itemStack.stackSize;
                    stackCount++;
                }
            }

            return Math.max(itemCount, stackCount);
        }
    }

    private static boolean isSameItem(ItemStack stack, ItemStack other) {
        return stack != null
                && other != null
                && stack.itemID == other.itemID
                && stack.getMetadata() == other.getMetadata();
    }

    public static boolean inInventory(ItemStack[] stacks, ItemStack item) {
        for (ItemStack stack : stacks) {
            if (stack != null && stack.isItemEqual(item)) {
                return true;
            }
        }

        return false;
    }

    public static RecipeSymbol[] getRecipeInput(RecipeEntryCrafting<?, ?> recipe) {
        List<SlotGuidebook> slots = recipeMap.get(recipe);
        RecipeSymbol[] output = new RecipeSymbol[slots.size() - 1];

        for (int i = 0; i < output.length; i++) {
            output[i] = slots.get(i).symbol;
        }

        return output;
    }

    static {
        Iterable<RecipeEntryCrafting<?, ?>> allRecipes =
                new ArrayList<>(Registries.RECIPES.getAllCraftingRecipes());
        int recipeAmount = 0;
        int xOffset = 32;
        int yOffset = 12;
        Map<RecipeEntryCrafting<?, ?>, List<SlotGuidebook>> map = new HashMap<>();

        for (RecipeEntryCrafting<?, ?> recipe : allRecipes) {
            List<SlotGuidebook> recipeSlots = new ArrayList<>();
            if (recipe instanceof RecipeEntryCraftingShaped) {
                RecipeEntryCrafting<?, ?> r = recipe;
                if (((RecipeEntryCraftingShaped) recipe).recipeHeight <= 2
                        && ((RecipeEntryCraftingShaped) recipe).recipeWidth <= 2) {
                    int slotsAmount = 5;

                    for (int i = 0; i < slotsAmount - 1; i++) {
                        int slotX = i % 2;
                        int slotY = i / 2;
                        if (slotX < ((RecipeEntryCraftingShaped) r).recipeWidth
                                && slotY < ((RecipeEntryCraftingShaped) r).recipeHeight) {
                            RecipeSymbol stack =
                                    ((RecipeSymbol[]) r.getInput())
                                            [
                                            slotX
                                                    + slotY
                                                            * ((RecipeEntryCraftingShaped) r)
                                                                    .recipeWidth];
                            recipeSlots.add(
                                    new SlotGuidebook(
                                            i,
                                            13 + 18 * (i % 2) + 32,
                                            10 + 18 * (i / 2 + recipeAmount * 3) + yOffset,
                                            stack,
                                            false,
                                            recipe));
                        } else {
                            recipeSlots.add(
                                    new SlotGuidebook(
                                            i,
                                            13 + 18 * (i % 2) + 32,
                                            10 + 18 * (i / 2 + recipeAmount * 3) + yOffset,
                                            null,
                                            false,
                                            recipe));
                        }
                    }

                    int centerY =
                            (recipeSlots.get(recipeSlots.size() - 1).y
                                            + recipeSlots.get(recipeSlots.size() - 3).y)
                                    / 2;
                    recipeSlots.add(
                            new SlotGuidebook(
                                            slotsAmount - 1,
                                            113,
                                            centerY,
                                            new RecipeSymbol((ItemStack) r.getOutput()),
                                            false,
                                            recipe)
                                    .setAsOutput());
                } else {
                    int slotsAmount = 10;

                    for (int ix = 0; ix < slotsAmount - 1; ix++) {
                        int slotX = ix % 3;
                        int slotY = ix / 3;
                        if (slotX < ((RecipeEntryCraftingShaped) r).recipeWidth
                                && slotY < ((RecipeEntryCraftingShaped) r).recipeHeight) {
                            RecipeSymbol stack =
                                    ((RecipeSymbol[]) r.getInput())
                                            [
                                            slotX
                                                    + slotY
                                                            * ((RecipeEntryCraftingShaped) r)
                                                                    .recipeWidth];
                            recipeSlots.add(
                                    new SlotGuidebook(
                                            ix,
                                            1 + 18 * (ix % 3) + 32,
                                            1 + 18 * (ix / 3 + recipeAmount * 3) + yOffset,
                                            stack,
                                            false,
                                            recipe));
                        } else {
                            recipeSlots.add(
                                    new SlotGuidebook(
                                            ix,
                                            1 + 18 * (ix % 3) + 32,
                                            1 + 18 * (ix / 3 + recipeAmount * 3) + yOffset,
                                            null,
                                            false,
                                            recipe));
                        }
                    }

                    int centerY =
                            (recipeSlots.get(recipeSlots.size() - 1).y
                                            + recipeSlots.get(recipeSlots.size() - 8).y)
                                    / 2;
                    recipeSlots.add(
                            new SlotGuidebook(
                                            slotsAmount - 1,
                                            113,
                                            centerY,
                                            new RecipeSymbol(((ItemStack) r.getOutput()).copy()),
                                            false,
                                            recipe)
                                    .setAsOutput());
                }

                map.put(recipe, recipeSlots);
                yOffset += 10;
                recipeAmount++;
            } else if (recipe instanceof RecipeEntryCraftingShapeless) {
                RecipeEntryCrafting<?, ?> r = recipe;
                int centerY;
                int slotsAmount;
                if (((Collection) recipe.getInput()).size() > 4) {
                    slotsAmount = 10;

                    for (int ixx = 0;
                            ixx < Math.max(((Collection) r.getInput()).size(), 9);
                            ixx++) {
                        if (ixx >= ((Collection) r.getInput()).size()) {
                            recipeSlots.add(
                                    new SlotGuidebook(
                                            ixx,
                                            1 + 18 * (ixx % 3) + 32,
                                            1 + 18 * (ixx / 3 + recipeAmount * 3) + yOffset,
                                            null,
                                            false,
                                            recipe));
                        } else {
                            RecipeSymbol stack = (RecipeSymbol) ((List) r.getInput()).get(ixx);
                            recipeSlots.add(
                                    new SlotGuidebook(
                                            ixx,
                                            1 + 18 * (ixx % 3) + 32,
                                            1 + 18 * (ixx / 3 + recipeAmount * 3) + yOffset,
                                            stack,
                                            false,
                                            recipe));
                        }
                    }

                    centerY =
                            (recipeSlots.get(recipeSlots.size() - 1).y
                                            + recipeSlots.get(recipeSlots.size() - 8).y)
                                    / 2;
                } else {
                    slotsAmount = 5;

                    for (int ixxx = 0;
                            ixxx < Math.max(((Collection) r.getInput()).size(), 4);
                            ixxx++) {
                        if (ixxx >= ((Collection) r.getInput()).size()) {
                            recipeSlots.add(
                                    new SlotGuidebook(
                                            ixxx,
                                            13 + 18 * (ixxx % 2) + 32,
                                            10 + 18 * (ixxx / 2 + recipeAmount * 3) + yOffset,
                                            null,
                                            false,
                                            recipe));
                        } else {
                            RecipeSymbol stack = (RecipeSymbol) ((List) r.getInput()).get(ixxx);
                            recipeSlots.add(
                                    new SlotGuidebook(
                                            ixxx,
                                            13 + 18 * (ixxx % 2) + 32,
                                            10 + 18 * (ixxx / 2 + recipeAmount * 3) + yOffset,
                                            stack,
                                            false,
                                            recipe));
                        }
                    }

                    centerY =
                            (recipeSlots.get(recipeSlots.size() - 1).y
                                            + recipeSlots.get(recipeSlots.size() - 3).y)
                                    / 2;
                }

                recipeSlots.add(
                        new SlotGuidebook(
                                        slotsAmount - 1,
                                        113,
                                        centerY,
                                        new RecipeSymbol((ItemStack) r.getOutput()),
                                        false,
                                        recipe)
                                .setAsOutput());
                map.put(recipe, recipeSlots);
                yOffset += 10;
                recipeAmount++;
            }
        }

        recipeMap.putAll(map);
    }
}
