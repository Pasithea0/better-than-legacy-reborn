package useless.legacyui.sorting.recipe;

import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.lang.I18n;

import java.util.ArrayList;
import java.util.List;

public class RecipeCategory {
    private String key;
    public IconCoordinate iconCoordinate;
    public float iconShrink = 0.0F;
    public ItemStack iconStack = null;
    private RecipeGroup[] recipeGroups;
    private RecipeGroup[] smallGroups;

    public RecipeCategory(
            String modid,
            String translationKey,
            IconCoordinate iconCoordinate,
            RecipeGroup[] recipes) {
        assert recipes.length > 0;

        this.key = (modid + ".categories.recipe." + translationKey).replace("..", ".");
        this.iconCoordinate = iconCoordinate;
        this.recipeGroups = recipes;
        List<RecipeGroup> _groups = new ArrayList<>();
        int numberSmallGroups = 0;

        for (RecipeGroup group : this.recipeGroups) {
            if (!group.getRecipes(false).isEmpty()) {
                _groups.add(group);
                if (group.getSmallRecipesAmount() > 0) {
                    numberSmallGroups++;
                }
            }
        }

        this.smallGroups = new RecipeGroup[numberSmallGroups];
        int i = 0;

        for (RecipeGroup groupx : this.recipeGroups) {
            if (groupx.getSmallRecipesAmount() > 0) {
                this.smallGroups[i++] = groupx;
            }
        }

        this.recipeGroups = _groups.toArray(new RecipeGroup[0]);
    }

    public RecipeGroup[] getRecipeGroups(boolean isSmall) {
        return !isSmall ? this.recipeGroups : this.smallGroups;
    }

    public String getKey() {
        return this.key;
    }

    public String getTranslatedKey() {
        return I18n.getInstance().translateKey(this.key);
    }
}
