package useless.legacyui.sorting.recipe;

import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCrafting;
import net.minecraft.core.item.ItemStack;

import useless.legacyui.helper.ArrayHelper;
import useless.legacyui.helper.InventoryHelper;

import java.util.ArrayList;
import java.util.List;

public class RecipeGroup {
    private final List<RecipeEntryCrafting<?, ?>> recipes = new ArrayList<>();
    private final List<RecipeEntryCrafting<?, ?>> smallRecipes = new ArrayList<>();

    public RecipeGroup(List<RecipeEntryCrafting<?, ?>> recipes) {
        this.recipes.addAll(recipes);

        for (RecipeEntryCrafting<?, ?> recipe : recipes) {
            if (InventoryHelper.getRecipeInput(recipe).length <= 4) {
                this.smallRecipes.add(recipe);
            }
        }
    }

    public RecipeEntryCrafting<?, ?> getRecipe(int index, boolean isSmall) {
        return isSmall
                ? this.smallRecipes.get(
                        ArrayHelper.wrapAroundIndex(index, this.smallRecipes.size()))
                : this.recipes.get(ArrayHelper.wrapAroundIndex(index, this.recipes.size()));
    }

    public ItemStack getOutputStack(int index, boolean isSmall) {
        return (ItemStack) this.getRecipe(index, isSmall).getOutput();
    }

    public int getSmallRecipesAmount() {
        return this.smallRecipes.size();
    }

    public List<RecipeEntryCrafting<?, ?>> getRecipes(boolean isSmall) {
        return isSmall ? this.smallRecipes : this.recipes;
    }
}
