package useless.legacyui.sorting.item;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.block.Block;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.menu.MenuInventoryCreative;
import net.minecraft.core.util.collection.NamespaceID;

import useless.legacyui.LegacyUI;
import useless.legacyui.sorting.UtilSorting;

import java.util.ArrayList;
import java.util.List;

public class ItemCategoryBuilder {
    private static final List<String> modList = new ArrayList<>();
    private static final List<ItemStack> allCreativeItems;
    private static final List<ItemStack> unusedCreativeItems;
    private String key = "default";
    private final String modid;
    public IconCoordinate iconCoordinate = TextureRegistry.getTexture("legacyui:gui/icon/unknown");
    private Boolean isDebug = false;
    private Boolean forModded = false;
    private Boolean excludeModdedItems = false;
    private final List<Class<?>> inclusiveClassList = new ArrayList<>();
    private final List<ItemStack> inclusiveItemList = new ArrayList<>();
    private final List<String> inclusiveKeywordList = new ArrayList<>();
    private final List<Class<?>> exclusiveClassList = new ArrayList<>();
    private final List<ItemStack> exclusiveItemList = new ArrayList<>();
    private final List<String> exclusiveKeywordList = new ArrayList<>();
    private final List<ItemStack> excludeItemList = new ArrayList<>();

    public ItemCategoryBuilder(String modid) {
        this.modid = modid;
    }

    public ItemCategoryBuilder excludeItem(Item item) {
        return this.excludeItem(new ItemStack(item));
    }

    public ItemCategoryBuilder excludeItem(ItemStack stack) {
        if (this.isDebug) {
            LegacyUI.LOGGER.info(stack.toString());
        }

        this.excludeItemList.add(stack);
        return this;
    }

    public ItemCategoryBuilder addKeyword(String keyword) {
        return this.addKeyword(keyword, false);
    }

    public ItemCategoryBuilder addKeyword(String keyword, boolean isInclusive) {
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

    public ItemCategoryBuilder addItemsWithMetaRange(
            Item item, int metaStart, int metaRange, boolean isInclusive) {
        for (int i = 0; i < metaRange; i++) {
            this.addItem(item, metaStart + i, isInclusive);
        }

        return this;
    }

    public ItemCategoryBuilder addItem(Block block) {
        return this.addItem(block.asItem(), false);
    }

    public ItemCategoryBuilder addItem(Block block, boolean isInclusive) {
        return this.addItem(block.asItem(), isInclusive);
    }

    public ItemCategoryBuilder addItem(int id, int meta) {
        return this.addItem(new ItemStack(id, 1, meta), false);
    }

    public ItemCategoryBuilder addItem(int id, int meta, boolean isInclusive) {
        return this.addItem(new ItemStack(id, 1, meta), isInclusive);
    }

    public ItemCategoryBuilder addItem(Item item, int meta) {
        return this.addItem(new ItemStack(item, 1, meta), false);
    }

    public ItemCategoryBuilder addItem(Item item, int meta, boolean isInclusive) {
        return this.addItem(new ItemStack(item, 1, meta), isInclusive);
    }

    public ItemCategoryBuilder addItem(Item item, boolean isInclusive) {
        return this.addItem(new ItemStack(item), isInclusive);
    }

    public ItemCategoryBuilder addItem(Item item) {
        return this.addItem(new ItemStack(item));
    }

    public ItemCategoryBuilder addItem(ItemStack stack) {
        return this.addItem(stack, false);
    }

    public ItemCategoryBuilder addItem(ItemStack stack, boolean isInclusive) {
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

    public ItemCategoryBuilder addClass(Class clazz) {
        return this.addClass(clazz, false);
    }

    public ItemCategoryBuilder addClass(Class clazz, boolean isInclusive) {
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

    public ItemCategoryBuilder isDebug() {
        this.isDebug = true;
        return this;
    }

    public ItemCategoryBuilder isModded() {
        this.forModded = true;
        return this;
    }

    public ItemCategoryBuilder printCurrentConfig() {
        LegacyUI.LOGGER.info("isDebug:" + this.isDebug);

        for (Class clazz : this.inclusiveClassList) {
            LegacyUI.LOGGER.info("inclusiveClass:" + clazz.getName());
        }

        for (ItemStack stack : this.inclusiveItemList) {
            LegacyUI.LOGGER.info("inclusiveItemStack:" + stack);
        }

        for (String keyword : this.inclusiveKeywordList) {
            LegacyUI.LOGGER.info("inclusiveKeyword:" + keyword);
        }

        for (Class clazz : this.exclusiveClassList) {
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

    public ItemCategoryBuilder setTranslationKey(String key) {
        this.key = key;
        return this;
    }

    public ItemCategoryBuilder setIcon(String iconTexturePath) {
        this.iconCoordinate = TextureRegistry.getTexture(iconTexturePath);
        return this;
    }

    public ItemCategoryBuilder setIcon(NamespaceID iconCoordinate) {
        this.iconCoordinate = TextureRegistry.getTexture(iconCoordinate);
        return this;
    }

    public ItemCategoryBuilder excludeModdedItems() {
        this.excludeModdedItems = true;
        return this;
    }

    public boolean stackIsModded(ItemStack stack) {
        String itemModID = stack.getItemKey().split("[.]")[1];

        for (String modId : modList) {
            if (itemModID.equals(modId)) {
                return true;
            }
        }

        return false;
    }

    public ItemCategory build() {
        if (this.forModded) {
            return this.buildForModded();
        } else {
            List<ItemStack> unused_copy = new ArrayList<>(unusedCreativeItems);
            List<ItemStack> categoryItems = new ArrayList<>();
            int removeOffset = 0;

            for (int i = 0; i < unused_copy.size(); i++) {
                ItemStack currentItem = unused_copy.get(i);
                if (!UtilSorting.stackInItemList(this.excludeItemList, currentItem)
                        && (!this.excludeModdedItems || !this.stackIsModded(currentItem))
                        && (UtilSorting.stackInClassList(this.exclusiveClassList, currentItem)
                                || UtilSorting.stackInItemList(this.exclusiveItemList, currentItem)
                                || UtilSorting.stackInKeywordList(
                                        this.exclusiveKeywordList, currentItem))) {
                    categoryItems.add(currentItem);
                    unusedCreativeItems.remove(i - removeOffset);
                    removeOffset++;
                }
            }

            for (int ix = 0; ix < allCreativeItems.size(); ix++) {
                ItemStack currentItem = allCreativeItems.get(ix);
                if (!UtilSorting.stackInItemList(this.excludeItemList, currentItem)
                        && (!this.excludeModdedItems || !this.stackIsModded(currentItem))
                        && !UtilSorting.stackInItemList(categoryItems, currentItem)
                        && (UtilSorting.stackInClassList(this.inclusiveClassList, currentItem)
                                || UtilSorting.stackInItemList(this.inclusiveItemList, currentItem)
                                || UtilSorting.stackInKeywordList(
                                        this.inclusiveKeywordList, currentItem))) {
                    categoryItems.add(currentItem);
                }
            }

            List<ItemStack> orderedCategoryItems = new ArrayList<>(categoryItems);
            UtilSorting.reorderItemStacksByExplicitPriority(
                    orderedCategoryItems, this.exclusiveItemList);
            UtilSorting.sortItemStacksByMaterialTierInPlace(orderedCategoryItems);
            ItemStack[] returnArray = new ItemStack[orderedCategoryItems.size()];

            for (int ixx = 0; ixx < returnArray.length; ixx++) {
                returnArray[ixx] = orderedCategoryItems.get(ixx);
            }

            return new ItemCategory(this.modid, this.key, this.iconCoordinate, returnArray);
        }
    }

    public ItemCategory buildForModded() {
        List<ItemStack> categoryItems = new ArrayList<>();

        for (int i = 0; i < allCreativeItems.size(); i++) {
            ItemStack currentItem = allCreativeItems.get(i);
            if (this.stackIsModded(currentItem)) {
                categoryItems.add(currentItem);
            }
        }

        ItemStack[] returnArray = new ItemStack[categoryItems.size()];

        for (int ix = 0; ix < returnArray.length; ix++) {
            returnArray[ix] = categoryItems.get(ix);
        }

        return new ItemCategory(this.modid, this.key, this.iconCoordinate, returnArray);
    }

    static {
        for (ModContainer mod : FabricLoader.getInstance().getAllMods()) {
            modList.add(mod.getMetadata().getId());
        }

        allCreativeItems = MenuInventoryCreative.creativeContents;
        unusedCreativeItems = new ArrayList<>(allCreativeItems);
    }
}
