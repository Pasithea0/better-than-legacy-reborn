package useless.legacyui.sorting.recipe;

import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCrafting;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShaped;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShapeless;
import net.minecraft.core.item.ItemStack;

import useless.legacyui.helper.InventoryHelper;

import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;

public class RecipeCost {
    public HashMap<RecipeSymbol, Integer> costMap = new HashMap<>();
    public final ItemStack excludedInput;

    public RecipeCost(RecipeEntryCrafting<?, ?> recipe) {
        this.excludedInput = InventoryHelper.dyeRecipeOutputs.get(recipe);
        if (recipe instanceof RecipeEntryCraftingShaped shaped) {
            RecipeSymbol[] input = (RecipeSymbol[]) shaped.getInput();

            for (RecipeSymbol symbol : input) {
                if (symbol != null && !this.costMap.containsKey(symbol)) {
                    int amount = 0;

                    for (RecipeSymbol symbol2 : input) {
                        if (symbol.equals(symbol2)) {
                            amount++;
                        }
                    }

                    this.costMap.put(symbol, amount);
                }
            }
        } else if (!(recipe instanceof RecipeEntryCraftingShapeless shapeless)) {
            throw new IllegalArgumentException(
                    "Invalid recipe: " + recipe.getClass().getSimpleName());
        } else {
            List<RecipeSymbol> input = (List<RecipeSymbol>) shapeless.getInput();

            for (RecipeSymbol symbolx : input) {
                if (!this.costMap.containsKey(symbolx)) {
                    int amount = 0;

                    for (RecipeSymbol symbol2x : input) {
                        if (symbolx.equals(symbol2x)) {
                            amount++;
                        }
                    }

                    this.costMap.put(symbolx, amount);
                }
            }
        }
    }

    @Override
    public String toString() {
        StringBuilder returnString = new StringBuilder();

        for (Entry<RecipeSymbol, Integer> entry : this.costMap.entrySet()) {
            returnString.append(entry.getKey()).append(" | ").append(entry.getValue()).append("\n");
        }

        return returnString.toString();
    }
}
