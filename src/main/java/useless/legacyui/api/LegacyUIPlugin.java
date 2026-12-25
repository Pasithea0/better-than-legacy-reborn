package useless.legacyui.api;

import useless.legacyui.sorting.LegacyCategoryManager;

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
      LegacyCategoryManager.recipeCategoryBuilders.add(LegacyCategoryManager.recipeBasics.category);
      LegacyCategoryManager.recipeCategoryBuilders.add(LegacyCategoryManager.recipeBricks.category);
      LegacyCategoryManager.recipeCategoryBuilders.add(LegacyCategoryManager.recipeTools.category);
      LegacyCategoryManager.recipeCategoryBuilders.add(LegacyCategoryManager.recipeArmour.category);
      LegacyCategoryManager.recipeCategoryBuilders.add(LegacyCategoryManager.recipeFood.category);
      LegacyCategoryManager.recipeCategoryBuilders.add(LegacyCategoryManager.recipeRedstone.category);
      LegacyCategoryManager.recipeCategoryBuilders.add(LegacyCategoryManager.recipeTransit.category);
      LegacyCategoryManager.recipeCategoryBuilders.add(LegacyCategoryManager.recipeMisc.category);
      LegacyCategoryManager.recipeCategoryBuilders.add(LegacyCategoryManager.recipeDyes.category);
      LegacyCategoryManager.creativeCategoriesBuilders.add(LegacyCategoryManager.creative.natural);
      LegacyCategoryManager.creativeCategoriesBuilders.add(LegacyCategoryManager.creative.otherBlocks);
      LegacyCategoryManager.creativeCategoriesBuilders.add(LegacyCategoryManager.creative.equipment);
      LegacyCategoryManager.creativeCategoriesBuilders.add(LegacyCategoryManager.creative.food);
      LegacyCategoryManager.creativeCategoriesBuilders.add(LegacyCategoryManager.creative.redstoneTransit);
      LegacyCategoryManager.creativeCategoriesBuilders.add(LegacyCategoryManager.creative.misc);
      LegacyCategoryManager.creativeCategoriesBuilders.add(LegacyCategoryManager.creative.modded);
   }
}
