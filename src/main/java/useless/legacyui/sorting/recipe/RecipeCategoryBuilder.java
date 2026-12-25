package useless.legacyui.sorting.recipe;

import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.util.collection.NamespaceID;

import java.util.ArrayList;
import java.util.List;

public class RecipeCategoryBuilder {
    private List<RecipeGroupBuilder> recipeGroupBuilderList = new ArrayList<>();
    private String key = "default";
    private final String modid;
    public IconCoordinate iconCoordinate = TextureRegistry.getTexture("legacyui:gui/icon/unknown");
    private float iconShrink = 0.0F;

    public RecipeCategoryBuilder(String modid) {
        this.modid = modid;
    }

    public RecipeCategoryBuilder addRecipeGroupBuilder(RecipeGroupBuilder recipeGroupBuilder) {
        this.recipeGroupBuilderList.add(recipeGroupBuilder);
        return this;
    }

    public RecipeCategoryBuilder addRecipeGroupBuilders(RecipeGroupBuilder... recipeGroupBuilders) {
        for (RecipeGroupBuilder builder : recipeGroupBuilders) {
            this.addRecipeGroupBuilder(builder);
        }

        return this;
    }

    public RecipeCategoryBuilder setTranslationKey(String key) {
        this.key = key;
        return this;
    }

    public RecipeCategoryBuilder setIcon(String iconTexturePath) {
        this.iconCoordinate = TextureRegistry.getTexture(iconTexturePath);
        return this;
    }

    public RecipeCategoryBuilder setIcon(NamespaceID iconCoordinate) {
        this.iconCoordinate = TextureRegistry.getTexture(iconCoordinate);
        return this;
    }

    public RecipeCategoryBuilder setIconShrink(float pixels) {
        this.iconShrink = pixels;
        return this;
    }

    public RecipeCategory build() {
        RecipeGroup[] recipeGroups = new RecipeGroup[this.recipeGroupBuilderList.size()];

        for (int i = 0; i < recipeGroups.length; i++) {
            recipeGroups[i] = this.recipeGroupBuilderList.get(i).build();
        }

        RecipeCategory category =
                new RecipeCategory(this.modid, this.key, this.iconCoordinate, recipeGroups);
        category.iconShrink = this.iconShrink;
        return category;
    }
}
