package useless.legacyui.sorting;

import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCrafting;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShaped;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShapeless;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryDyeing;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.menu.MenuInventoryCreative;

import useless.legacyui.LegacyUI;
import useless.legacyui.sorting.item.ItemCategory;
import useless.legacyui.sorting.item.ItemCategoryBuilder;
import useless.legacyui.sorting.recipe.RecipeCategory;
import useless.legacyui.sorting.recipe.RecipeCategoryBuilder;
import useless.legacyui.sorting.recipe.RecipeGroup;
import useless.legacyui.sorting.recipe.RecipeGroupBuilder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The live category tables: what addons register, what {@link #build()} turns into tabs, and the
 * crafting-panel state the GUI reads.
 *
 * <p>Registration is append-only through {@link #addCreativeCategory(ItemCategoryBuilder)} and
 * {@link #addRecipeCategory(RecipeCategoryBuilder)}; the builders themselves live in {@link
 * CreativeCategories} and {@link RecipeCategories}.
 */
public class CategoryRegistry {
    private static final List<RecipeCategory> recipeCategories = new ArrayList<>();
    private static final List<ItemCategory> creativeCategories = new ArrayList<>();
    private static final List<ItemCategoryBuilder> creativeCategoriesBuilders = new ArrayList<>();
    private static final List<RecipeCategoryBuilder> recipeCategoryBuilders = new ArrayList<>();
    public static final int TYPE_CRAFTING = 0;
    public static final int TYPE_DYEING = 1;
    public static final int TYPE_MODS = 2;
    public static final int PANEL_COUNT = 3;
    private static int craftingType = TYPE_CRAFTING;
    private static boolean smallGrid = false;
    private static final List<RecipeCategory> craftingCategories = new ArrayList<>();
    private static final List<RecipeCategory> smallCraftingCategories = new ArrayList<>();
    private static final List<RecipeCategory> dyeingCategories = new ArrayList<>();
    private static final List<RecipeCategory> smallDyeingCategories = new ArrayList<>();
    private static final List<RecipeCategory> modsCategories = new ArrayList<>();
    private static final List<RecipeCategory> smallModsCategories = new ArrayList<>();

    public static void addCreativeCategory(ItemCategoryBuilder builder) {
        creativeCategoriesBuilders.add(builder);
    }

    public static void addRecipeCategory(RecipeCategoryBuilder builder) {
        recipeCategoryBuilders.add(builder);
    }

    public static int getCraftingType() {
        return craftingType;
    }

    public static void setCraftingType(int type) {
        craftingType = type;
    }

    public static boolean isSmallGrid() {
        return smallGrid;
    }

    public static void setSmallGrid(boolean small) {
        smallGrid = small;
    }

    public static List<RecipeCategory> getRecipeCategories() {
        if (craftingType == 1) {
            return smallGrid ? smallDyeingCategories : dyeingCategories;
        } else if (craftingType == 2) {
            return smallGrid ? smallModsCategories : modsCategories;
        } else {
            return smallGrid ? smallCraftingCategories : craftingCategories;
        }
    }

    public static boolean hasDyeing() {
        return !(smallGrid ? smallDyeingCategories : dyeingCategories).isEmpty();
    }

    public static boolean hasPanel(int type) {
        if (type == 1) {
            return hasDyeing();
        } else {
            return type == 2 ? !(smallGrid ? smallModsCategories : modsCategories).isEmpty() : true;
        }
    }

    public static List<ItemCategory> getCreativeCategories() {
        return creativeCategories;
    }

    public static void build() {
        for (ItemCategoryBuilder builder : creativeCategoriesBuilders) {
            creativeCategories.add(builder.build());
        }

        addMissingCreativeItems();
        buildModsCategory(RecipeGroupBuilder.takeRecipes(CategoryRegistry::makesModItem));
        RecipeCategory dyeCategory = RecipeCategories.dyesCategory.build();

        for (RecipeCategoryBuilder builder : recipeCategoryBuilders) {
            if (builder != RecipeCategories.dyesCategory) {
                recipeCategories.add(builder.build());
            }
        }

        recipeCategories.add(dyeCategory);
        String armourKey = LegacyUI.MOD_ID + ".categories.recipe.armour";

        for (RecipeCategory category : recipeCategories) {
            if (category != dyeCategory) {
                craftingCategories.add(category);
                if (!category.getKey().equals(armourKey)
                        && category.getRecipeGroups(true).length > 0) {
                    smallCraftingCategories.add(category);
                }
            }
        }

        dyeingCategories.add(dyeCategory);
        if (dyeCategory.getRecipeGroups(true).length > 0) {
            smallDyeingCategories.add(dyeCategory);
        }
    }

    private static boolean makesModItem(RecipeEntryCrafting<?, ?> recipe) {
        Object output =
                recipe instanceof RecipeEntryDyeing
                        ? ((RecipeEntryDyeing) recipe).output
                        : recipe.getOutput();
        if (!(output instanceof ItemStack)) {
            return false;
        } else {
            Item item = ((ItemStack) output).getItem();
            if (item != null && item.namespaceID != null) {
                String namespace = item.namespaceID.namespace();
                return namespace != null && !namespace.equals("minecraft");
            } else {
                return false;
            }
        }
    }

    private static void buildModsCategory(List<RecipeEntryCrafting<?, ?>> recipes) {
        Map<Integer, List<RecipeEntryCrafting<?, ?>>> byItem = new LinkedHashMap<>();

        for (RecipeEntryCrafting<?, ?> recipe : recipes) {
            if (recipe instanceof RecipeEntryCraftingShaped
                    || recipe instanceof RecipeEntryCraftingShapeless) {
                byItem.computeIfAbsent(
                                ((ItemStack) recipe.getOutput()).itemID, id -> new ArrayList<>())
                        .add(recipe);
            }
        }

        if (!byItem.isEmpty()) {
            List<RecipeGroup> groups = new ArrayList<>();

            for (List<RecipeEntryCrafting<?, ?>> itemRecipes : byItem.values()) {
                groups.add(new RecipeGroup(itemRecipes));
            }

            RecipeCategory category =
                    new RecipeCategory(
                            LegacyUI.MOD_ID,
                            "mods",
                            TextureRegistry.getTexture("legacyui:gui/icon/mods"),
                            groups.toArray(new RecipeGroup[0]));
            category.iconStack = new ItemStack(Blocks.CONDUIT);
            modsCategories.add(category);
            if (category.getRecipeGroups(true).length > 0) {
                smallModsCategories.add(category);
            }

            LegacyUI.LOGGER.info(
                    "Crafting table Mods panel: {} items, {} recipes",
                    groups.size(),
                    recipes.size());
        }
    }

    private static void addMissingCreativeItems() {
        Set<ItemStack> shown = Collections.newSetFromMap(new IdentityHashMap<>());
        ItemCategory misc = null;

        for (ItemCategory category : creativeCategories) {
            Collections.addAll(shown, category.itemStacks);
            if (category.getKey().endsWith(".misc")) {
                misc = category;
            }
        }

        if (misc != null) {
            List<ItemStack> missing = new ArrayList<>();

            for (ItemStack stack : MenuInventoryCreative.creativeContents) {
                if (stack != null && !shown.contains(stack)) {
                    missing.add(stack);
                }
            }

            if (!missing.isEmpty()) {
                LegacyUI.LOGGER.info(
                        "Added {} creative items no tab took to the misc tab", missing.size());
                ItemStack[] combined =
                        Arrays.copyOf(misc.itemStacks, misc.itemStacks.length + missing.size());

                for (int i = 0; i < missing.size(); i++) {
                    combined[misc.itemStacks.length + i] = missing.get(i);
                }

                misc.itemStacks = combined;
            }
        }
    }
}
