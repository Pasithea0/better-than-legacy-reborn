package useless.legacyui.api;

import useless.legacyui.sorting.CategoryRegistry;
import useless.legacyui.sorting.CreativeCategories;
import useless.legacyui.sorting.RecipeCategories;

/**
 * Built-in Legacy UI addon: registers the mod's own recipe and creative category builders.
 *
 * <p>Declared under the {@code legacyui} entrypoint in {@code fabric.mod.json}, so the loader calls
 * {@link #register()} exactly once per game start. No extra guard is needed inside this class.
 */
public class LegacyUIPlugin implements LegacyUIApi {
    @Override
    public String getModId() {
        return "legacyui";
    }

    @Override
    public void register() {
        CategoryRegistry.addRecipeCategory(RecipeCategories.basicsCategory);
        CategoryRegistry.addRecipeCategory(RecipeCategories.bricksCategory);
        CategoryRegistry.addRecipeCategory(RecipeCategories.toolsCategory);
        CategoryRegistry.addRecipeCategory(RecipeCategories.armourCategory);
        CategoryRegistry.addRecipeCategory(RecipeCategories.foodCategory);
        CategoryRegistry.addRecipeCategory(RecipeCategories.redstoneCategory);
        CategoryRegistry.addRecipeCategory(RecipeCategories.transitCategory);
        CategoryRegistry.addRecipeCategory(RecipeCategories.miscCategory);
        CategoryRegistry.addRecipeCategory(RecipeCategories.dyesCategory);
        CategoryRegistry.addCreativeCategory(CreativeCategories.natural);
        CategoryRegistry.addCreativeCategory(CreativeCategories.otherBlocks);
        CategoryRegistry.addCreativeCategory(CreativeCategories.equipment);
        CategoryRegistry.addCreativeCategory(CreativeCategories.food);
        CategoryRegistry.addCreativeCategory(CreativeCategories.redstoneTransit);
        CategoryRegistry.addCreativeCategory(CreativeCategories.misc);
        CategoryRegistry.addCreativeCategory(CreativeCategories.modded);
    }
}
