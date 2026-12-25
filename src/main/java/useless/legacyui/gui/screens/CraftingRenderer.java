package useless.legacyui.gui.screens;

import net.minecraft.client.gui.ItemElement;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCrafting;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.lang.I18n;
import net.minecraft.core.util.helper.DyeColor;

import useless.legacyui.gui.Draw;
import useless.legacyui.gui.containers.LegacyContainerCrafting;
import useless.legacyui.helper.InventoryHelper;
import useless.legacyui.settings.LegacySettings;
import useless.legacyui.sorting.CategoryRegistry;
import useless.legacyui.sorting.recipe.RecipeCategory;

/**
 * Draws the legacy crafting screen: container background, tab strip, type panel, selection cursors
 * and the crafting preview. Reads all geometry from the screen's {@link CraftingLayout}.
 */
final class CraftingRenderer {
    private static ItemElement typeIconRenderer;
    private static final ItemStack[] PANEL_ICONS =
            new ItemStack[] {
                new ItemStack(Blocks.WORKBENCH),
                new ItemStack(Blocks.WOOL, 1, DyeColor.CYAN.blockMeta),
                new ItemStack(Blocks.CONDUIT)
            };
    private final GuiLegacyCrafting gui;
    private final CraftingLayout layout;

    CraftingRenderer(GuiLegacyCrafting gui, CraftingLayout layout) {
        this.gui = gui;
        this.layout = layout;
    }

    void drawGuiContainerForegroundLayer() {
        GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.gui.mc.textureManager.loadTexture(LegacySettings.guiTexture(this.texture())).bind();
        this.drawSelectionCursorForeground();
    }

    void drawGuiContainerBackgroundLayer(float partialTick) {
        GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.gui.mc.textureManager.loadTexture(LegacySettings.guiTexture(this.texture())).bind();
        int selectedType = CategoryRegistry.getCraftingType();
        CraftingUiState state = CraftingUiState.get();

        for (int i = 0; i < this.gui.typeButtons.length; i++) {
            if (i != selectedType && this.gui.typeButtons[i].enabled) {
                Draw.drawTexturedModalRect(
                        this.gui,
                        (double) (this.layout.guiX - 23),
                        (double) (this.layout.guiY + 28 + 31 * this.layout.panelSlot(i)),
                        0.0,
                        262.0,
                        26.0,
                        30.0,
                        0.001953125);
            }
        }

        boolean showTabs = !this.gui.isSinglePanel();
        int backgroundTop = showTabs ? 0 : 24;
        Draw.drawTexturedModalRect(
                this.gui,
                (double) this.layout.guiX,
                (double) (this.layout.guiY + backgroundTop),
                0.0,
                (double) backgroundTop,
                (double) this.layout.windowWidth,
                (double) (this.layout.ySize - backgroundTop),
                0.001953125);
        Draw.drawTexturedModalRect(
                this.gui,
                (double) (this.layout.guiX - 26),
                (double) (this.layout.guiY + 28 + 31 * this.layout.panelSlot(selectedType)),
                40.0,
                262.0,
                29.0,
                30.0,
                0.001953125);
        Draw.drawTexturedModalRect(
                this.gui,
                (double) (this.layout.guiX + 34 * (state.getTab() % this.layout.tabsPerPage)),
                (double) (this.layout.guiY - 2),
                (double) (35 * (state.getTab() % this.layout.tabsPerPage)),
                229.0,
                35.0,
                30.0,
                0.001953125);
        RecipeEntryCrafting<?, ?> currentRecipe =
                this.gui.displayGroups()[state.getSlot()]
                        .getRecipes(this.gui.isSmall())
                        .get(state.getScroll());
        if (InventoryHelper.getRecipeInput(currentRecipe).length <= 5
                && state.isShowCraftDisplay()
                && !this.gui.isSmall()) {
            Draw.drawTexturedModalRect(
                    this.gui,
                    (double) (this.layout.guiX + 19),
                    (double) (this.layout.guiY + 108),
                    61.0,
                    175.0,
                    54.0,
                    54.0,
                    0.001953125);
        }

        this.gui.drawStringCenteredNoShadow(
                this.gui.fontRenderer,
                I18n.getInstance().translateKey("legacyui.guilabel.inventory"),
                this.layout.guiX + (this.gui.isSmall() ? 170 : 204),
                this.layout.guiY + 98,
                LegacySettings.guiTextColor());
        String craftingString;
        if ((Boolean) LegacySettings.SHOW_CRAFTING_ITEM_NAME_PREVIEW.value
                && state.isShowCraftDisplay()) {
            craftingString = ((ItemStack) currentRecipe.getOutput()).getDisplayName();
            if (!LegacyContainerCrafting.isDicovered(
                    (ItemStack) currentRecipe.getOutput(),
                    this.gui.mc.statsCounter,
                    this.gui.mc.thePlayer)) {
                craftingString = craftingString.replaceAll("[^ ]", "?");
            }

            if (craftingString.length() > 21) {
                craftingString = craftingString.substring(0, 18) + "...";
            }

            int maxLabelWidth = this.gui.isSmall() ? 92 : 130;

            while (this.gui.fontRenderer.stringWidth(craftingString) > maxLabelWidth
                    && craftingString.length() > 4) {
                craftingString = craftingString.substring(0, craftingString.length() - 4) + "...";
            }
        } else {
            craftingString = I18n.getInstance().translateKey("legacyui.guilabel.crafting");
        }

        this.gui.drawStringCenteredNoShadow(
                this.gui.fontRenderer,
                craftingString,
                this.layout.guiX + (this.gui.isSmall() ? 59 : 73),
                this.layout.guiY + 98,
                LegacySettings.guiTextColor());
        this.gui.drawStringCenteredNoShadow(
                this.gui.fontRenderer,
                CategoryRegistry.getRecipeCategories().get(state.getTab()).getTranslatedKey(),
                this.layout.guiX + this.layout.windowWidth / 2,
                this.layout.guiY + 35,
                LegacySettings.guiTextColor());
        GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.gui.mc.textureManager.loadTexture(LegacySettings.guiTexture(this.texture())).bind();
        this.drawSelectionCursorBackground();
        this.drawTypeIcons();
        int iconAmountToDraw =
                Math.min(
                        CategoryRegistry.getRecipeCategories().size()
                                - GuiLegacyCrafting.getPageNumber() * this.layout.tabsPerPage,
                        this.gui.isSinglePanel() ? 1 : this.layout.tabsPerPage);

        for (int ix = 0; ix < iconAmountToDraw; ix++) {
            RecipeCategory category =
                    CategoryRegistry.getRecipeCategories()
                            .get(
                                    GuiLegacyCrafting.getPageNumber() * this.layout.tabsPerPage
                                            + ix);
            double size = (double) (24.0F - category.iconShrink);
            double x0 =
                    (double) this.layout.guiX
                            + 5.5
                            + (double) (34 * ix)
                            + (double) (category.iconShrink / 2.0F);
            double y0 = (double) ((float) (this.layout.guiY + 2) + category.iconShrink / 2.0F);
            this.drawTabIcon(category, x0, y0, size);
        }
    }

    private void drawTabIcon(RecipeCategory category, double x0, double y0, double size) {
        if (category.iconStack == null) {
            IconCoordinate coordinate = category.iconCoordinate;
            this.gui.drawIconTextureDouble(
                    x0,
                    y0,
                    x0 + size,
                    y0 + size,
                    0.0,
                    0.0,
                    (double) coordinate.width,
                    (double) coordinate.height,
                    coordinate);
        } else {
            if (typeIconRenderer == null) {
                typeIconRenderer = new ItemElement(this.gui.mc);
            }

            typeIconRenderer.render(
                    category.iconStack,
                    (int) Math.round(x0 + size / 2.0 - 8.0),
                    (int) Math.round(y0 + size / 2.0 - 8.0));
            GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    private String texture() {
        return this.gui.isSmall() ? "legacycrafting_small" : "legacycrafting";
    }

    private void drawTypeIcons() {
        if (typeIconRenderer == null) {
            typeIconRenderer = new ItemElement(this.gui.mc);
        }

        for (int i = 0; i < this.gui.typeButtons.length; i++) {
            if (this.gui.typeButtons[i].enabled) {
                int x = this.layout.guiX - 18;
                int y = this.layout.guiY + 28 + 7 + 31 * this.layout.panelSlot(i);
                typeIconRenderer.render(PANEL_ICONS[i], x, y);
            }
        }

        GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.gui.mc.textureManager.loadTexture(LegacySettings.guiTexture(this.texture())).bind();
    }

    private void drawSelectionCursorForeground() {
        int x = 34 + 18 * GuiLegacyCrafting.visibleSlot();
        int y = 47;
        if (this.gui
                        .displayGroups()[CraftingUiState.get().getSlot()]
                        .getRecipes(this.gui.isSmall())
                        .size()
                > 1) {
            Draw.drawTexturedModalRect(
                    this.gui, (double) (x - 1), 47.0, 35.0, 175.0, 26.0, 24.0, 0.001953125);
            Draw.drawTexturedModalRect(
                    this.gui, (double) (x - 1), 16.0, 115.0, 175.0, 26.0, 31.0, 0.001953125);
            Draw.drawTexturedModalRect(
                    this.gui, (double) (x - 1), 71.0, 141.0, 175.0, 26.0, 31.0, 0.001953125);
        } else {
            Draw.drawTexturedModalRect(
                    this.gui, (double) x, 47.0, 36.0, 175.0, 24.0, 24.0, 0.001953125);
        }
    }

    private void drawSelectionCursorBackground() {
        int x = 12 + 18 * GuiLegacyCrafting.visibleSlot();
        int y = 46;
        if (this.gui
                        .displayGroups()[CraftingUiState.get().getSlot()]
                        .getRecipes(this.gui.isSmall())
                        .size()
                > 1) {
            Draw.drawTexturedModalRect(
                    this.gui,
                    (double) (this.layout.guiX + x - 1),
                    (double) (this.layout.guiY + 46 - 17),
                    167.0,
                    175.0,
                    18.0,
                    18.0,
                    0.001953125);
            Draw.drawTexturedModalRect(
                    this.gui,
                    (double) (this.layout.guiX + x - 1),
                    (double) (this.layout.guiY + 46 + 25),
                    167.0,
                    175.0,
                    18.0,
                    18.0,
                    0.001953125);
        }
    }

    void renderCraftingDisplay(int mouseX, int mouseY) {
        boolean holdingItem = this.gui.mc.thePlayer.inventory.getHeldItemStack() != null;
        boolean isItem = false;

        for (int i = 1; i < (this.gui.craftingSize <= 4 ? 5 : 10); i++) {
            isItem =
                    isItem
                            || this.gui.inventorySlots.getSlot(i) != null
                                    && this.gui.inventorySlots.getSlot(i).getItemStack() != null;
        }

        boolean result =
                (!holdingItem || this.gui.inventoryRegion.isHovered(mouseX, mouseY)) && !isItem;
        this.gui.craftingButton.enabled = result;
        CraftingUiState.get().setShowCraftDisplay(result);
    }
}
