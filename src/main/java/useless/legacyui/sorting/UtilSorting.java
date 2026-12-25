package useless.legacyui.sorting;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCrafting;
import net.minecraft.core.item.ItemStack;

import useless.legacyui.LegacyUI;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class UtilSorting {
    public static boolean stackInClassList(Iterable<Class<?>> classList, ItemStack itemStack) {
        Block<?> b =
                itemStack.itemID < Blocks.blocksList.length
                        ? Blocks.getBlock(itemStack.itemID)
                        : null;
        if (b == null) {
            if (itemStack.getItem() == null) {
                return false;
            } else {
                Class<?> itemClass = itemStack.getItem().getClass();

                for (Class<?> clazz : classList) {
                    if (clazz.isAssignableFrom(itemClass)) {
                        return true;
                    }
                }

                return false;
            }
        } else {
            for (Class<?> clazzx : classList) {
                if (Block.hasLogicClass(b, clazzx) || clazzx.isAssignableFrom(b.getClass())) {
                    return true;
                }
            }

            return false;
        }
    }

    public static boolean stackInItemList(Iterable<ItemStack> itemStackList, ItemStack itemStack) {
        for (ItemStack stack : itemStackList) {
            if (itemStack.itemID == stack.itemID
                    && itemStack.getMetadata() == stack.getMetadata()) {
                return true;
            }
        }

        return false;
    }

    public static boolean stackInKeywordList(Iterable<String> keywordList, ItemStack itemStack) {
        for (String keyword : keywordList) {
            if (itemStack.getItem().getKey().contains(keyword)) {
                return true;
            }
        }

        return false;
    }

    public static boolean recipeInRecipeList(
            Iterable<? extends RecipeEntryCrafting<?, ?>> recipeList,
            RecipeEntryCrafting<?, ?> recipe) {
        for (RecipeEntryCrafting<?, ?> groupRecipe : recipeList) {
            if (groupRecipe.equals(recipe)) {
                return true;
            }
        }

        return false;
    }

    public static void printRecipeList(Iterable<? extends RecipeEntryCrafting<?, ?>> recipes) {
        for (RecipeEntryCrafting<?, ?> recipe : recipes) {
            LegacyUI.LOGGER.info("Output:{}", recipe.getOutput());
        }
    }

    public static int getMaterialTierPriority(ItemStack itemStack) {
        if (itemStack != null && itemStack.getItem() != null) {
            String key = itemStack.getItem().getKey();
            if (key != null && (key.startsWith("item.tool.") || key.startsWith("item.armor."))) {
                if (key.endsWith(".wood") || key.endsWith(".leather")) {
                    return 0;
                } else if (key.endsWith(".stone") || key.endsWith(".chainmail")) {
                    return 1;
                } else if (key.endsWith(".iron")) {
                    return 2;
                } else if (key.endsWith(".gold")) {
                    return 3;
                } else if (key.endsWith(".diamond")) {
                    return 4;
                } else {
                    return key.endsWith(".steel") ? 5 : Integer.MAX_VALUE;
                }
            } else {
                return Integer.MAX_VALUE;
            }
        } else {
            return Integer.MAX_VALUE;
        }
    }

    public static void sortItemStacksByMaterialTierInPlace(List<ItemStack> items) {
        List<Integer> tieredIndices = new ArrayList<>();

        for (int i = 0; i < items.size(); i++) {
            if (getMaterialTierPriority(items.get(i)) != Integer.MAX_VALUE) {
                tieredIndices.add(i);
            }
        }

        if (tieredIndices.size() >= 2) {
            List<ItemStack> tieredItems = new ArrayList<>();

            for (int idx : tieredIndices) {
                tieredItems.add(items.get(idx));
            }

            tieredItems.sort(
                    (a, b) ->
                            Integer.compare(
                                    getMaterialTierPriority(a), getMaterialTierPriority(b)));

            for (int ix = 0; ix < tieredIndices.size(); ix++) {
                items.set(tieredIndices.get(ix), tieredItems.get(ix));
            }
        }
    }

    public static void sortRecipesByMaterialTierInPlace(List<RecipeEntryCrafting<?, ?>> recipes) {
        List<Integer> tieredIndices = new ArrayList<>();

        for (int i = 0; i < recipes.size(); i++) {
            if (getMaterialTierPriority((ItemStack) recipes.get(i).getOutput())
                    != Integer.MAX_VALUE) {
                tieredIndices.add(i);
            }
        }

        if (tieredIndices.size() < 2) {
            if (!recipes.isEmpty()) {
                ItemStack firstOut = (ItemStack) recipes.get(0).getOutput();
                LegacyUI.LOGGER.info(
                        "[tierSort] group of {} recipes, only {} tiered (key of first item: '{}'),"
                                + " skipping reorder",
                        new Object[] {
                            recipes.size(), tieredIndices.size(), firstOut.getItem().getKey()
                        });
            }
        } else {
            List<RecipeEntryCrafting<?, ?>> tieredRecipes = new ArrayList<>();

            for (int idx : tieredIndices) {
                tieredRecipes.add(recipes.get(idx));
            }

            LegacyUI.LOGGER.info(
                    "[tierSort] BEFORE: {}",
                    tieredRecipes.stream()
                            .map(r -> ((ItemStack) r.getOutput()).getItem().getKey())
                            .collect(Collectors.joining(", ")));
            tieredRecipes.sort(
                    (a, b) ->
                            Integer.compare(
                                    getMaterialTierPriority((ItemStack) a.getOutput()),
                                    getMaterialTierPriority((ItemStack) b.getOutput())));
            LegacyUI.LOGGER.info(
                    "[tierSort] AFTER:  {}",
                    tieredRecipes.stream()
                            .map(r -> ((ItemStack) r.getOutput()).getItem().getKey())
                            .collect(Collectors.joining(", ")));

            for (int ix = 0; ix < tieredIndices.size(); ix++) {
                recipes.set(tieredIndices.get(ix), tieredRecipes.get(ix));
            }
        }
    }

    public static void reorderItemStacksByExplicitPriority(
            List<ItemStack> items, List<ItemStack> priorityOrder) {
        if (!priorityOrder.isEmpty()) {
            List<ItemStack> front = new ArrayList<>();

            for (ItemStack want : priorityOrder) {
                for (int i = 0; i < items.size(); i++) {
                    ItemStack candidate = items.get(i);
                    if (candidate.itemID == want.itemID
                            && candidate.getMetadata() == want.getMetadata()) {
                        front.add(items.remove(i));
                        break;
                    }
                }
            }

            items.addAll(0, front);
        }
    }

    public static void reorderRecipesByExplicitPriority(
            List<RecipeEntryCrafting<?, ?>> recipes, List<ItemStack> priorityOrder) {
        if (!priorityOrder.isEmpty()) {
            List<RecipeEntryCrafting<?, ?>> front = new ArrayList<>();

            for (ItemStack want : priorityOrder) {
                for (int i = 0; i < recipes.size(); i++) {
                    ItemStack candidate = (ItemStack) recipes.get(i).getOutput();
                    if (candidate.itemID == want.itemID
                            && candidate.getMetadata() == want.getMetadata()) {
                        front.add(recipes.remove(i));
                        break;
                    }
                }
            }

            recipes.addAll(0, front);
        }
    }
}
