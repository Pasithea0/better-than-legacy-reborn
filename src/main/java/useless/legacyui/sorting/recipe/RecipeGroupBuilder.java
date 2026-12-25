package useless.legacyui.sorting.recipe;

import net.minecraft.client.gui.guidebook.SlotGuidebook;
import net.minecraft.core.block.Block;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCrafting;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShaped;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShapeless;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryDyeing;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;
import net.minecraft.core.util.helper.DyeColor;

import useless.legacyui.LegacyUI;
import useless.legacyui.helper.InventoryHelper;
import useless.legacyui.sorting.UtilSorting;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;

public class RecipeGroupBuilder {
    private static final List<RecipeEntryCrafting<?, ?>> allRecipes =
            new ArrayList<>(Registries.RECIPES.getAllCraftingRecipes());
    private static final List<RecipeEntryCrafting<?, ?>> unusedRecipes =
            new ArrayList<>(allRecipes);
    private Boolean isDebug = false;
    private final List<Class<?>> inclusiveClassList = new ArrayList<>();
    private final List<ItemStack> inclusiveItemList = new ArrayList<>();
    private final List<String> inclusiveKeywordList = new ArrayList<>();
    private final List<Class<?>> exclusiveClassList = new ArrayList<>();
    private final List<ItemStack> exclusiveItemList = new ArrayList<>();
    private final List<String> exclusiveKeywordList = new ArrayList<>();
    private final List<ItemStack> excludeItemList = new ArrayList<>();
    private final List<String> excludeKeywordList = new ArrayList<>();
    private final List<Class<?>> excludeClassList = new ArrayList<>();
    private boolean matchDyeIngredient = false;
    private boolean skipDyeSynthesis = false;
    private boolean synthesisOnly = false;

    public static List<RecipeEntryCrafting<?, ?>> takeRecipes(
            Predicate<RecipeEntryCrafting<?, ?>> filter) {
        List<RecipeEntryCrafting<?, ?>> taken = new ArrayList<>();

        for (RecipeEntryCrafting<?, ?> recipe : unusedRecipes) {
            if (filter.test(recipe)) {
                taken.add(recipe);
            }
        }

        unusedRecipes.removeIf(filter);
        allRecipes.removeIf(filter);
        return taken;
    }

    public RecipeGroupBuilder addDyeIngredientRecipes() {
        this.matchDyeIngredient = true;
        return this;
    }

    public RecipeGroupBuilder skipDyeSynthesis() {
        this.skipDyeSynthesis = true;
        return this;
    }

    public RecipeGroupBuilder synthesisOnly() {
        this.synthesisOnly = true;
        return this;
    }

    private static boolean usesDyeIngredient(RecipeEntryCrafting<?, ?> recipe) {
        List<RecipeSymbol> inputSymbols = new ArrayList<>();
        if (recipe instanceof RecipeEntryCraftingShaped) {
            for (RecipeSymbol symbol :
                    (RecipeSymbol[]) ((RecipeEntryCraftingShaped) recipe).getInput()) {
                if (symbol != null) {
                    inputSymbols.add(symbol);
                }
            }
        } else if (recipe instanceof RecipeEntryCraftingShapeless) {
            inputSymbols.addAll(
                    (Collection<? extends RecipeSymbol>)
                            ((RecipeEntryCraftingShapeless) recipe).getInput());
        }

        for (RecipeSymbol symbolx : inputSymbols) {
            for (DyeColor color : DyeColor.values()) {
                if (symbolx.matches(new ItemStack(Items.DYE, 1, color.itemMeta))) {
                    return true;
                }
            }
        }

        return false;
    }

    public RecipeGroupBuilder excludeClass(Class clazz) {
        if (this.isDebug) {
            LegacyUI.LOGGER.info(clazz.getName());
        }

        this.excludeClassList.add(clazz);
        return this;
    }

    public RecipeGroupBuilder excludeKeyword(String keyword) {
        if (this.isDebug) {
            LegacyUI.LOGGER.info(keyword);
        }

        this.excludeKeywordList.add(keyword);
        return this;
    }

    public RecipeGroupBuilder excludeItem(Item item) {
        return this.excludeItem(new ItemStack(item));
    }

    public RecipeGroupBuilder excludeItem(ItemStack stack) {
        if (this.isDebug) {
            LegacyUI.LOGGER.info(stack.toString());
        }

        this.excludeItemList.add(stack);
        return this;
    }

    public RecipeGroupBuilder addKeyword(String keyword) {
        return this.addKeyword(keyword, false);
    }

    public RecipeGroupBuilder addKeyword(String keyword, boolean isInclusive) {
        if (this.isDebug) {
            LegacyUI.LOGGER.info(keyword);
        }

        if (isInclusive) {
            this.inclusiveKeywordList.add(keyword);
        } else {
            this.exclusiveKeywordList.add(keyword);
        }

        return this;
    }

    public RecipeGroupBuilder addItemsWithMetaRange(
            Item item, int metaStart, int metaRange, boolean isInclusive) {
        for (int i = 0; i < metaRange; i++) {
            this.addItem(item, metaStart + i, isInclusive);
        }

        return this;
    }

    public RecipeGroupBuilder addItem(Block block) {
        return this.addItem(block.asItem(), false);
    }

    public RecipeGroupBuilder addItem(Block block, boolean isInclusive) {
        return this.addItem(block.asItem(), isInclusive);
    }

    public RecipeGroupBuilder addItem(int id, int meta) {
        return this.addItem(new ItemStack(id, 1, meta), false);
    }

    public RecipeGroupBuilder addItem(int id, int meta, boolean isInclusive) {
        return this.addItem(new ItemStack(id, 1, meta), isInclusive);
    }

    public RecipeGroupBuilder addItem(Item item, int meta) {
        return this.addItem(new ItemStack(item, 1, meta), false);
    }

    public RecipeGroupBuilder addItem(Item item, int meta, boolean isInclusive) {
        return this.addItem(new ItemStack(item, 1, meta), isInclusive);
    }

    public RecipeGroupBuilder addItem(Item item, boolean isInclusive) {
        return this.addItem(new ItemStack(item), isInclusive);
    }

    public RecipeGroupBuilder addItem(Item item) {
        return this.addItem(new ItemStack(item));
    }

    public RecipeGroupBuilder addItem(ItemStack stack) {
        return this.addItem(stack, false);
    }

    public RecipeGroupBuilder addItem(ItemStack stack, boolean isInclusive) {
        if (this.isDebug) {
            LegacyUI.LOGGER.info(stack.toString());
        }

        if (isInclusive) {
            this.inclusiveItemList.add(stack);
        } else {
            this.exclusiveItemList.add(stack);
        }

        return this;
    }

    public RecipeGroupBuilder addClass(Class clazz) {
        return this.addClass(clazz, false);
    }

    public RecipeGroupBuilder addClass(Class clazz, boolean isInclusive) {
        if (this.isDebug) {
            LegacyUI.LOGGER.info(clazz.getName());
        }

        if (isInclusive) {
            this.inclusiveClassList.add(clazz);
        } else {
            this.exclusiveClassList.add(clazz);
        }

        return this;
    }

    public RecipeGroupBuilder isDebug() {
        this.isDebug = true;
        return this;
    }

    public RecipeGroupBuilder printCurrentConfig() {
        LegacyUI.LOGGER.info("isDebug:" + this.isDebug);

        for (Class<?> clazz : this.inclusiveClassList) {
            LegacyUI.LOGGER.info("inclusiveClass:" + clazz.getName());
        }

        for (ItemStack stack : this.inclusiveItemList) {
            LegacyUI.LOGGER.info("inclusiveItemStack:" + stack);
        }

        for (String keyword : this.inclusiveKeywordList) {
            LegacyUI.LOGGER.info("inclusiveKeyword:" + keyword);
        }

        for (Class<?> clazz : this.exclusiveClassList) {
            LegacyUI.LOGGER.info("exclusiveClass:" + clazz.getName());
        }

        for (ItemStack stack : this.exclusiveItemList) {
            LegacyUI.LOGGER.info("exclusiveItemStack:" + stack);
        }

        for (String keyword : this.exclusiveKeywordList) {
            LegacyUI.LOGGER.info("exclusiveKeyword:" + keyword);
        }

        return this;
    }

    public RecipeGroup build() {
        List<RecipeEntryCrafting<?, ?>> unused_copy = new ArrayList<>(unusedRecipes);
        List<RecipeEntryCrafting<?, ?>> recipeGroupRecipes = new ArrayList<>();
        int removeOffset = 0;

        for (int i = 0; i < unused_copy.size(); i++) {
            RecipeEntryCrafting<?, ?> currentRecipe = unused_copy.get(i);
            if (currentRecipe instanceof RecipeEntryCraftingShaped
                    || currentRecipe instanceof RecipeEntryCraftingShapeless) {
                ItemStack recipeItem = (ItemStack) currentRecipe.getOutput();
                if (!UtilSorting.stackInItemList(this.excludeItemList, recipeItem)
                        && !UtilSorting.stackInKeywordList(this.excludeKeywordList, recipeItem)
                        && !UtilSorting.stackInClassList(this.excludeClassList, recipeItem)) {
                    boolean familyMatch =
                            UtilSorting.stackInClassList(this.exclusiveClassList, recipeItem)
                                    || UtilSorting.stackInItemList(
                                            this.exclusiveItemList, recipeItem)
                                    || UtilSorting.stackInKeywordList(
                                            this.exclusiveKeywordList, recipeItem);
                    boolean hasFamilyFilters =
                            !this.exclusiveClassList.isEmpty()
                                    || !this.exclusiveItemList.isEmpty()
                                    || !this.exclusiveKeywordList.isEmpty();
                    boolean claimsThis;
                    if (this.synthesisOnly) {
                        claimsThis = false;
                    } else if (!this.matchDyeIngredient) {
                        claimsThis = familyMatch;
                    } else {
                        claimsThis =
                                usesDyeIngredient(currentRecipe)
                                        && (!hasFamilyFilters || familyMatch);
                    }

                    if (claimsThis) {
                        recipeGroupRecipes.add(currentRecipe);
                        unusedRecipes.remove(i - removeOffset);
                        removeOffset++;
                    }
                }
            }
        }

        for (RecipeEntryCrafting<?, ?> currentRecipe : allRecipes) {
            if (currentRecipe instanceof RecipeEntryCraftingShaped
                    || currentRecipe instanceof RecipeEntryCraftingShapeless) {
                ItemStack recipeItem = (ItemStack) currentRecipe.getOutput();
                if (!UtilSorting.stackInItemList(this.excludeItemList, recipeItem)
                        && !UtilSorting.stackInKeywordList(this.excludeKeywordList, recipeItem)
                        && !UtilSorting.stackInClassList(this.excludeClassList, recipeItem)
                        && !UtilSorting.recipeInRecipeList(recipeGroupRecipes, currentRecipe)
                        && (UtilSorting.stackInClassList(this.inclusiveClassList, recipeItem)
                                || UtilSorting.stackInItemList(this.inclusiveItemList, recipeItem)
                                || UtilSorting.stackInKeywordList(
                                        this.inclusiveKeywordList, recipeItem))) {
                    recipeGroupRecipes.add(currentRecipe);
                }
            }
        }

        for (RecipeEntryCrafting<?, ?> currentRecipex : allRecipes) {
            if (this.skipDyeSynthesis) {
                break;
            }

            if (currentRecipex instanceof RecipeEntryDyeing dyeing) {
                ItemStack representative = dyeing.output;
                if (representative != null
                        && !UtilSorting.stackInItemList(this.excludeItemList, representative)
                        && !UtilSorting.stackInKeywordList(this.excludeKeywordList, representative)
                        && !UtilSorting.stackInClassList(this.excludeClassList, representative)) {
                    boolean matchesFilter =
                            UtilSorting.stackInClassList(this.exclusiveClassList, representative)
                                    || UtilSorting.stackInItemList(
                                            this.exclusiveItemList, representative)
                                    || UtilSorting.stackInKeywordList(
                                            this.exclusiveKeywordList, representative)
                                    || UtilSorting.stackInClassList(
                                            this.inclusiveClassList, representative)
                                    || UtilSorting.stackInItemList(
                                            this.inclusiveItemList, representative)
                                    || UtilSorting.stackInKeywordList(
                                            this.inclusiveKeywordList, representative);
                    if (matchesFilter) {
                        for (DyeColor color : DyeColor.values()) {
                            int outputMeta = dyeing.getOutputMetaFromInputMeta(color.itemMeta);
                            if (outputMeta != representative.getMetadata()) {
                                ItemStack syntheticOutput =
                                        new ItemStack(
                                                representative.getItem(),
                                                representative.stackSize,
                                                outputMeta);
                                if (!UtilSorting.stackInItemList(
                                        this.excludeItemList, syntheticOutput)) {
                                    RecipeSymbol dyeSymbol =
                                            new RecipeSymbol(
                                                    new ItemStack(Items.DYE, 1, color.itemMeta));
                                    List<RecipeSymbol> syntheticInput = new ArrayList<>();
                                    syntheticInput.add(dyeing.inputSymbol);
                                    syntheticInput.add(dyeSymbol);
                                    RecipeEntryCraftingShapeless syntheticRecipe =
                                            new RecipeEntryCraftingShapeless(
                                                    syntheticInput, syntheticOutput);
                                    List<SlotGuidebook> guidebookSlots = new ArrayList<>();
                                    guidebookSlots.add(
                                            new SlotGuidebook(
                                                    0,
                                                    0,
                                                    0,
                                                    dyeing.inputSymbol,
                                                    false,
                                                    syntheticRecipe));
                                    guidebookSlots.add(
                                            new SlotGuidebook(
                                                    1, 0, 0, dyeSymbol, false, syntheticRecipe));
                                    guidebookSlots.add(
                                            new SlotGuidebook(
                                                            2,
                                                            0,
                                                            0,
                                                            new RecipeSymbol(syntheticOutput),
                                                            false,
                                                            syntheticRecipe)
                                                    .setAsOutput());
                                    InventoryHelper.recipeMap.put(syntheticRecipe, guidebookSlots);
                                    InventoryHelper.dyeRecipeOutputs.put(
                                            syntheticRecipe, syntheticOutput);
                                    recipeGroupRecipes.add(syntheticRecipe);
                                }
                            }
                        }
                    }
                }
            }
        }

        if (this.isDebug) {
            LegacyUI.LOGGER.info("Group");
            UtilSorting.printRecipeList(recipeGroupRecipes);
        }

        UtilSorting.reorderRecipesByExplicitPriority(recipeGroupRecipes, this.exclusiveItemList);
        UtilSorting.sortRecipesByMaterialTierInPlace(recipeGroupRecipes);
        return new RecipeGroup(recipeGroupRecipes);
    }
}
