package useless.legacyui.gui.screens;

import net.minecraft.client.gui.ButtonElement;
import net.minecraft.client.gui.ItemElement;
import net.minecraft.client.gui.container.ScreenContainerAbstract;
import net.minecraft.client.input.InputType;
import net.minecraft.client.input.controller.ControllerInput;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCrafting;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.lang.I18n;
import net.minecraft.core.util.helper.DyeColor;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import useless.legacyui.LegacySounds;
import useless.legacyui.gui.ControllerNavigable;
import useless.legacyui.gui.Draw;
import useless.legacyui.gui.containers.LegacyContainerCrafting;
import useless.legacyui.gui.elements.GuiButtonPrompt;
import useless.legacyui.gui.elements.GuiRegion;
import useless.legacyui.helper.InventoryHelper;
import useless.legacyui.helper.KeyboardHelper;
import useless.legacyui.helper.RepeatInputHandler;
import useless.legacyui.settings.LegacySettings;
import useless.legacyui.sorting.CategoryRegistry;
import useless.legacyui.sorting.recipe.RecipeCategory;
import useless.legacyui.sorting.recipe.RecipeGroup;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GuiLegacyCrafting extends ScreenContainerAbstract implements ControllerNavigable {
    protected int craftingSize;
    private int GUIx;
    private int GUIy;
    private final Player player;
    private static final int guiTextureWidth = 512;
    private static final int tabWidth = 35;
    public ButtonElement[] tabButtons = new ButtonElement[8];
    public ButtonElement[] slotButtons = new ButtonElement[14];
    public ButtonElement[] typeButtons = new ButtonElement[3];
    private static int tabsPerPage = 8;
    private int visibleSlots = 14;
    private static final int SIDE_TAB_STEP = 31;
    private static final int SIDE_TAB_TOP = 28;
    public static final int SIDE_PANEL_WIDTH = 26;
    private int windowWidth = 273;
    private static final int SMALL_SHIFT = 34;
    public ButtonElement scrollUp;
    public ButtonElement scrollDown;
    public ButtonElement craftingButton;
    protected ButtonElement lastPageButton;
    protected ButtonElement nextPageButton;
    public GuiRegion inventoryRegion;
    public GuiRegion craftingRegion;
    public List<GuiButtonPrompt> prompts = new ArrayList<>();
    private static boolean previousShowDisplay = false;
    private static boolean shiftedPrev = false;
    private static ItemElement typeIconRenderer;
    private static final ItemStack[] PANEL_ICONS =
            new ItemStack[] {
                new ItemStack(Blocks.WORKBENCH),
                new ItemStack(Blocks.WOOL, 1, DyeColor.CYAN.blockMeta),
                new ItemStack(Blocks.CONDUIT)
            };
    private static final int NAV_INITIAL_DELAY = 250;
    private static final int NAV_START_DELAY = 150;
    private static final int NAV_MIN_DELAY = 60;
    private final long[] navHoldStart = new long[4];
    private final long[] navLastStep = new long[4];

    public GuiLegacyCrafting(Player player, int craftingSize) {
        super(new LegacyContainerCrafting(player.inventory, craftingSize));
        this.craftingSize = craftingSize;
        this.player = player;
        CategoryRegistry.setCraftingType(0);
        this.init();
    }

    public GuiLegacyCrafting(Player player, int x, int y, int z, int craftingSize) {
        super(new LegacyContainerCrafting(player.inventory, player.world, x, y, z, craftingSize));
        this.craftingSize = craftingSize;
        this.player = player;
        CategoryRegistry.setCraftingType(0);
        this.init();
    }

    public void scrollSlot(int direction) {
        if (direction > 0) {
            while (direction > 0) {
                this.selectSlot(CraftingUiState.get().getSlot() + 1);
                direction--;
            }
        } else if (direction < 0) {
            while (direction < 0) {
                this.selectSlot(CraftingUiState.get().getSlot() - 1);
                direction++;
            }
        }
    }

    public void selectSlot(int value) {
        CraftingUiState state = CraftingUiState.get();
        if (value == state.getSlot()) {
            this.craft(true);
        } else {
            LegacySounds.focus(true);
            state.setSlot(value);
            int groupSize = this.displayGroups().length;
            if (state.getSlot() > groupSize - 1) {
                state.setSlot(state.getSlot() - groupSize);
            } else if (state.getSlot() < 0) {
                state.setSlot(state.getSlot() + groupSize);
            }

            state.setScroll(0);
            this.keepSlotVisible();
            this.setContainerRecipes();
        }
    }

    private void keepSlotVisible() {
        CraftingUiState state = CraftingUiState.get();
        if (state.getSlot() < state.getRowOffset()) {
            state.setRowOffset(state.getSlot());
        }

        if (state.getSlot() >= state.getRowOffset() + this.visibleSlots) {
            state.setRowOffset(state.getSlot() - this.visibleSlots + 1);
        }

        state.setRowOffset(Math.max(0, state.getRowOffset()));
    }

    public static int visibleSlot() {
        return CraftingUiState.get().getSlot() - CraftingUiState.get().getRowOffset();
    }

    public void scrollGroup(int direction) {
        if (direction > 0) {
            while (direction > 0) {
                this.selectScrollGroup(CraftingUiState.get().getScroll() + 1);
                direction--;
            }
        } else if (direction < 0) {
            while (direction < 0) {
                this.selectScrollGroup(CraftingUiState.get().getScroll() - 1);
                direction++;
            }
        }
    }

    public void selectScrollGroup(int value) {
        CraftingUiState state = CraftingUiState.get();
        int initialScroll = state.getScroll();
        state.setScroll(value);
        int groupSize = this.displayGroups()[state.getSlot()].getRecipes(this.isSmall()).size();
        if (state.getScroll() > groupSize - 1) {
            state.setScroll(state.getScroll() - groupSize);
        } else if (state.getScroll() < 0) {
            state.setScroll(state.getScroll() + groupSize);
        }

        if (initialScroll != state.getScroll()) {
            LegacySounds.focus(true);
        }

        this.setContainerRecipes();
    }

    public void scrollTab(int direction) {
        if (direction > 0) {
            while (direction > 0) {
                this.selectTab(CraftingUiState.get().getTab() + 1);
                direction--;
            }
        } else if (direction < 0) {
            while (direction < 0) {
                this.selectTab(CraftingUiState.get().getTab() - 1);
                direction++;
            }
        }
    }

    public void selectTab(int value) {
        CraftingUiState state = CraftingUiState.get();
        if (state.getTab() != value) {
            LegacySounds.focus(true);
        }

        state.setTab(value);
        int tabAmount = CategoryRegistry.getRecipeCategories().size();
        if (state.getTab() > tabAmount - 1) {
            state.setTab(state.getTab() - tabAmount);
        } else if (state.getTab() < 0) {
            state.setTab(state.getTab() + tabAmount);
        }

        state.setTab(Math.min(state.getTab(), tabAmount - 1));
        state.setScroll(0);
        state.setSlot(0);
        state.setRowOffset(0);
        this.setContainerRecipes();
    }

    protected void buttonClicked(ButtonElement guibutton) {
        super.buttonClicked(guibutton);

        for (int i = 0; i < this.tabButtons.length; i++) {
            if (this.tabButtons[i] == guibutton) {
                this.selectTab(getPageNumber() * tabsPerPage + i);
            }
        }

        for (int ix = 0; ix < this.slotButtons.length; ix++) {
            if (guibutton == this.slotButtons[ix]) {
                this.selectSlot(CraftingUiState.get().getRowOffset() + ix);
            }
        }

        for (int ixx = 0; ixx < this.typeButtons.length; ixx++) {
            if (guibutton == this.typeButtons[ixx]) {
                this.selectType(ixx);
            }
        }

        if (guibutton == this.scrollUp) {
            this.scrollGroup(-1);
        }

        if (guibutton == this.scrollDown) {
            this.scrollGroup(1);
        }

        if (guibutton == this.craftingButton) {
            this.craft(CraftingUiState.get().isShowCraftDisplay());
        }

        if (guibutton == this.nextPageButton) {
            this.selectPage(getPageNumber() + 1);
        }

        if (guibutton == this.lastPageButton) {
            this.selectPage(getPageNumber() - 1);
        }
    }

    public void selectType(int type) {
        if (type != CategoryRegistry.getCraftingType() && CategoryRegistry.hasPanel(type)) {
            CategoryRegistry.setCraftingType(type);
            LegacySounds.focus(true);
            this.init();
        }
    }

    public void stepType(int direction) {
        int type = CategoryRegistry.getCraftingType();

        for (int i = 0; i < 3; i++) {
            type = Math.floorMod(type + direction, 3);
            if (CategoryRegistry.hasPanel(type)) {
                break;
            }
        }

        this.selectType(type);
    }

    private static int panelSlot(int type) {
        int slot = 0;

        for (int i = 0; i < type; i++) {
            if (CategoryRegistry.hasPanel(i)) {
                slot++;
            }
        }

        return slot;
    }

    private static int panelCount() {
        int count = 0;

        for (int i = 0; i < 3; i++) {
            if (CategoryRegistry.hasPanel(i)) {
                count++;
            }
        }

        return count;
    }

    public void handleInputs() {
        if (KeyboardHelper.isKeyPressedThisFrame(Keyboard.KEY_TAB)) {
            this.stepType(1);
        }

        boolean shifted = Keyboard.isKeyDown(Keyboard.KEY_LSHIFT);
        if (KeyboardHelper.repeatInput(GameSettings.KEY_FORWARD.getKeyCode(), 166, 150)
                || KeyboardHelper.repeatInput(GameSettings.KEY_LOOK_UP.getKeyCode(), 166, 150)) {
            this.scrollGroup(-1);
        }

        if (KeyboardHelper.repeatInput(GameSettings.KEY_BACK.getKeyCode(), 166, 150)
                || KeyboardHelper.repeatInput(GameSettings.KEY_LOOK_DOWN.getKeyCode(), 166, 150)) {
            this.scrollGroup(1);
        }

        if (KeyboardHelper.repeatInput(GameSettings.KEY_RIGHT.getKeyCode(), 166, 150)
                || KeyboardHelper.repeatInput(GameSettings.KEY_LOOK_RIGHT.getKeyCode(), 166, 150)) {
            if (shifted) {
                this.scrollTab(1);
            } else {
                this.scrollSlot(1);
            }
        }

        if (KeyboardHelper.repeatInput(GameSettings.KEY_LEFT.getKeyCode(), 166, 150)
                || KeyboardHelper.repeatInput(GameSettings.KEY_LOOK_LEFT.getKeyCode(), 166, 150)) {
            if (shifted) {
                this.scrollTab(-1);
            } else {
                this.scrollSlot(-1);
            }
        }

        if (shiftedPrev != shifted) {
            KeyboardHelper.resetKey(GameSettings.KEY_JUMP.getKeyCode());
        }

        if (shifted) {
            if (KeyboardHelper.repeatInput(GameSettings.KEY_JUMP.getKeyCode(), 50, 150)) {
                this.craft(
                        KeyboardHelper.isKeyPressedThisFrame(GameSettings.KEY_JUMP.getKeyCode()));
            }
        } else if (KeyboardHelper.repeatInput(GameSettings.KEY_JUMP.getKeyCode(), 100, 300)) {
            this.craft(KeyboardHelper.isKeyPressedThisFrame(GameSettings.KEY_JUMP.getKeyCode()));
        }

        shiftedPrev = shifted;
    }

    public RecipeCategory currentCategory() {
        return CategoryRegistry.getRecipeCategories().get(CraftingUiState.get().getTab());
    }

    public boolean isSmall() {
        return this.craftingSize <= 4;
    }

    public void init() {
        super.init();
        this.buttons.clear();
        if (this.mc.controllerInput != null) {
            this.mc.controllerInput.lockCursor = true;
            this.mc.controllerInput.hideCursor = true;
            this.mc.controllerInput.cursorX = -1000.0;
            this.mc.controllerInput.cursorY = -1000.0;
        }

        CategoryRegistry.setSmallGrid(this.isSmall());
        if (!CategoryRegistry.hasPanel(CategoryRegistry.getCraftingType())) {
            CategoryRegistry.setCraftingType(0);
        }

        tabsPerPage = this.isSmall() ? 7 : 8;
        this.visibleSlots = this.isSmall() ? 12 : 14;
        this.windowWidth = this.isSmall() ? 239 : 273;
        this.xSize = this.windowWidth + 26;
        this.ySize = 175;
        this.GUIx = (this.width - this.xSize) / 2 + 26;
        this.GUIy = (this.height - this.ySize) / 2;

        for (int i = 0; i < this.typeButtons.length; i++) {
            this.typeButtons[i] =
                    new ButtonElement(
                            this.buttons.size(),
                            this.GUIx - 26,
                            this.GUIy + 28 + 31 * panelSlot(i),
                            26,
                            30,
                            "");
            this.typeButtons[i].mute();
            this.typeButtons[i].visible = false;
            this.typeButtons[i].enabled = CategoryRegistry.hasPanel(i);
            this.buttons.add(this.typeButtons[i]);
        }

        for (int i = 0; i < this.tabButtons.length; i++) {
            this.tabButtons[i] =
                    new ButtonElement(
                            this.buttons.size(), this.GUIx + 34 * i, this.GUIy, 34, 24, "");
            this.tabButtons[i].mute();
            this.tabButtons[i].visible = false;
            this.tabButtons[i].enabled = i < tabsPerPage;
            this.buttons.add(this.tabButtons[i]);
        }

        int slotWidth = 18;

        for (int i = 0; i < this.slotButtons.length; i++) {
            this.slotButtons[i] =
                    new ButtonElement(
                            this.buttons.size(),
                            this.GUIx + 11 + 18 * i,
                            this.GUIy + 55,
                            18,
                            18,
                            "");
            this.slotButtons[i].mute();
            this.slotButtons[i].visible = false;
            this.slotButtons[i].enabled = i < this.visibleSlots;
            this.buttons.add(this.slotButtons[i]);
        }

        this.scrollUp =
                new ButtonElement(
                        this.buttons.size(), this.GUIx + 11, this.GUIy + 55 - 32, 18, 29, "");
        this.scrollUp.visible = false;
        this.scrollUp.mute();
        this.buttons.add(this.scrollUp);
        this.scrollDown =
                new ButtonElement(
                        this.buttons.size(), this.GUIx + 11, this.GUIy + 55 + 21, 18, 29, "");
        this.scrollDown.visible = false;
        this.scrollDown.mute();
        this.buttons.add(this.scrollDown);
        this.craftingButton =
                new ButtonElement(
                        this.buttons.size(),
                        this.GUIx + (this.isSmall() ? 77 : 102),
                        this.GUIy + 122,
                        26,
                        26,
                        "");
        this.craftingButton.visible = false;
        this.craftingButton.mute();
        this.buttons.add(this.craftingButton);
        this.nextPageButton =
                new ButtonElement(
                        this.buttons.size() + 1,
                        this.GUIx + this.windowWidth + 2,
                        this.GUIy + 4,
                        20,
                        20,
                        ">");
        this.nextPageButton.visible =
                !this.isSinglePanel()
                        && CategoryRegistry.getRecipeCategories().size() > tabsPerPage;
        this.buttons.add(this.nextPageButton);
        this.lastPageButton =
                new ButtonElement(
                        this.buttons.size() + 1, this.GUIx - 22, this.GUIy + 4, 20, 20, "<");
        this.lastPageButton.visible =
                !this.isSinglePanel()
                        && CategoryRegistry.getRecipeCategories().size() > tabsPerPage;
        this.buttons.add(this.lastPageButton);
        this.inventoryRegion =
                new GuiRegion(
                        100, this.GUIx + (this.isSmall() ? 113 : 147), this.GUIy + 93, 116, 75);
        this.craftingRegion =
                this.isSmall()
                        ? new GuiRegion(100, this.GUIx + 16, this.GUIy + 117, 36, 36)
                        : new GuiRegion(100, this.GUIx + 16, this.GUIy + 105, 60, 60);
        I18n translator = I18n.getInstance();
        this.prompts.clear();
        this.prompts.add(
                new GuiButtonPrompt(
                        101,
                        50,
                        this.height - 30,
                        3,
                        translator.translateKey("legacyui.prompt.craft"),
                        new int[] {0}));
        this.prompts.add(
                new GuiButtonPrompt(
                        102,
                        this.prompts.get(0).xPosition + this.prompts.get(0).width + 3,
                        this.height - 30,
                        3,
                        translator.translateKey("legacyui.prompt.back"),
                        new int[] {1}));
        this.prompts.add(
                new GuiButtonPrompt(
                        102,
                        this.prompts.get(1).xPosition + this.prompts.get(1).width + 3,
                        this.height - 30,
                        3,
                        translator.translateKey("legacyui.prompt.tabselect"),
                        new int[] {9, 10}));
        if (panelCount() > 1) {
            GuiButtonPrompt previous = this.prompts.get(this.prompts.size() - 1);
            this.prompts.add(
                    new GuiButtonPrompt(
                            104,
                            previous.xPosition + previous.width + 3,
                            this.height - 30,
                            3,
                            translator.translateKey("legacyui.prompt.crafting_type"),
                            new int[] {11, 12}));
        }

        this.prompts.add(this.createSmartSortingPrompt());
        CraftingUiState state = CraftingUiState.get();
        state.setTab(0);
        state.setScroll(0);
        state.setSlot(0);
        state.setRowOffset(0);
        this.setContainerRecipes();
    }

    public RecipeGroup[] displayGroups() {
        return ((LegacyContainerCrafting) this.inventorySlots).getDisplayGroups();
    }

    private GuiButtonPrompt createSmartSortingPrompt() {
        I18n translator = I18n.getInstance();
        GuiButtonPrompt previous = this.prompts.get(this.prompts.size() - 1);
        String state =
                translator.translateKey(
                        (Boolean) LegacySettings.SORT_CRAFTABLE_FIRST.value
                                ? "options.on"
                                : "options.off");
        return new GuiButtonPrompt(
                103,
                previous.xPosition + previous.width + 3,
                this.height - 30,
                3,
                translator.translateKeyAndFormat(
                        "legacyui.prompt.smartsorting", new Object[] {state}),
                new int[] {8});
    }

    private void toggleSmartSorting() {
        LegacySettings.SORT_CRAFTABLE_FIRST.set(
                !(Boolean) LegacySettings.SORT_CRAFTABLE_FIRST.value);
        LegacySettings.SORT_CRAFTABLE_FIRST.onUpdate();
        GameSettings.saveOptions();
        LegacySounds.press(true);
        this.prompts.remove(this.prompts.size() - 1);
        this.prompts.add(this.createSmartSortingPrompt());
        this.setContainerRecipes();
    }

    public void setContainerRecipes() {
        ((LegacyContainerCrafting) this.inventorySlots).updateDisplayGroups(this.player);
        RecipeGroup[] recipeGroups = this.displayGroups();
        if (recipeGroups[CraftingUiState.get().getSlot()].getRecipes(this.isSmall()).size() > 1) {
            this.scrollUp.enabled = true;
            this.scrollDown.enabled = true;
        } else {
            this.scrollUp.enabled = false;
            this.scrollDown.enabled = false;
        }

        this.scrollUp.xPosition = this.GUIx + 11 + 18 * visibleSlot();
        this.scrollDown.xPosition = this.GUIx + 11 + 18 * visibleSlot();

        for (int i = 0; i < this.slotButtons.length; i++) {
            this.slotButtons[i].enabled =
                    i < this.visibleSlots
                            && CraftingUiState.get().getRowOffset() + i < recipeGroups.length;
        }

        for (int i = 0; i < this.tabButtons.length; i++) {
            this.tabButtons[i].enabled =
                    !this.isSinglePanel()
                            && i < tabsPerPage
                            && getPageNumber() * tabsPerPage + i
                                    < CategoryRegistry.getRecipeCategories().size();
        }

        ((LegacyContainerCrafting) this.inventorySlots)
                .setRecipes(
                        this.player,
                        this.mc.statsCounter,
                        CraftingUiState.get().isShowCraftDisplay());
    }

    public void craft(boolean isPressed) {
        if (((LegacyContainerCrafting) this.inventorySlots)
                .craft(this.mc, this.inventorySlots.containerId)) {
            LegacySounds.craft(false);
        } else if (isPressed) {
            LegacySounds.craftFail(false);
        }

        this.setContainerRecipes();
    }

    public void removed() {
        super.removed();
        this.inventorySlots.onCraftGuiClosed(this.mc.thePlayer);
        if (this.mc.controllerInput != null) {
            this.mc.controllerInput.lockCursor = false;
            this.mc.controllerInput.hideCursor = false;
        }
    }

    public void render(int mx, int my, float partialTick) {
        this.craftingButton.enabled = this.mc.inputType == InputType.KEYBOARD;
        this.handleInputs();
        this.handleMouseWheel(mx, my);
        CraftingUiState state = CraftingUiState.get();
        previousShowDisplay = state.isShowCraftDisplay();
        this.renderCraftingDisplay(mx, my);
        if (previousShowDisplay != state.isShowCraftDisplay()) {
            previousShowDisplay = state.isShowCraftDisplay();
            this.setContainerRecipes();
        }

        super.render(mx, my, partialTick);

        for (GuiButtonPrompt prompt : this.prompts) {
            prompt.drawPrompt(this.mc, mx, my);
        }
    }

    private void handleMouseWheel(int mx, int my) {
        int wheel = Mouse.getDWheel();
        if (wheel != 0 && this.mc.inputType != InputType.CONTROLLER) {
            int columnX = this.GUIx + 11 + 18 * visibleSlot();
            int top = this.scrollUp.yPosition;
            int bottom = this.scrollDown.yPosition + this.scrollDown.height;
            if (mx >= columnX && mx < columnX + 18 && my >= top && my < bottom) {
                this.scrollGroup(-Integer.signum(wheel));
            }
        }
    }

    protected void drawGuiContainerForegroundLayer() {
        GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.textureManager.loadTexture(LegacySettings.guiTexture(this.texture())).bind();
        this.drawSelectionCursorForeground();
    }

    protected void drawGuiContainerBackgroundLayer(float partialTick) {
        GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.textureManager.loadTexture(LegacySettings.guiTexture(this.texture())).bind();
        int selectedType = CategoryRegistry.getCraftingType();
        CraftingUiState state = CraftingUiState.get();

        for (int i = 0; i < this.typeButtons.length; i++) {
            if (i != selectedType && this.typeButtons[i].enabled) {
                Draw.drawTexturedModalRect(
                        this,
                        (double) (this.GUIx - 23),
                        (double) (this.GUIy + 28 + 31 * panelSlot(i)),
                        0.0,
                        262.0,
                        26.0,
                        30.0,
                        0.001953125);
            }
        }

        boolean showTabs = !this.isSinglePanel();
        int backgroundTop = showTabs ? 0 : 24;
        Draw.drawTexturedModalRect(
                this,
                (double) this.GUIx,
                (double) (this.GUIy + backgroundTop),
                0.0,
                (double) backgroundTop,
                (double) this.windowWidth,
                (double) (this.ySize - backgroundTop),
                0.001953125);
        Draw.drawTexturedModalRect(
                this,
                (double) (this.GUIx - 26),
                (double) (this.GUIy + 28 + 31 * panelSlot(selectedType)),
                40.0,
                262.0,
                29.0,
                30.0,
                0.001953125);
        Draw.drawTexturedModalRect(
                this,
                (double) (this.GUIx + 34 * (state.getTab() % tabsPerPage)),
                (double) (this.GUIy - 2),
                (double) (35 * (state.getTab() % tabsPerPage)),
                229.0,
                35.0,
                30.0,
                0.001953125);
        RecipeEntryCrafting<?, ?> currentRecipe =
                this.displayGroups()[state.getSlot()]
                        .getRecipes(this.isSmall())
                        .get(state.getScroll());
        if (InventoryHelper.getRecipeInput(currentRecipe).length <= 5
                && state.isShowCraftDisplay()
                && !this.isSmall()) {
            Draw.drawTexturedModalRect(
                    this,
                    (double) (this.GUIx + 19),
                    (double) (this.GUIy + 108),
                    61.0,
                    175.0,
                    54.0,
                    54.0,
                    0.001953125);
        }

        this.drawStringCenteredNoShadow(
                this.fontRenderer,
                I18n.getInstance().translateKey("legacyui.guilabel.inventory"),
                this.GUIx + (this.isSmall() ? 170 : 204),
                this.GUIy + 98,
                LegacySettings.guiTextColor());
        String craftingString;
        if ((Boolean) LegacySettings.SHOW_CRAFTING_ITEM_NAME_PREVIEW.value
                && state.isShowCraftDisplay()) {
            craftingString = ((ItemStack) currentRecipe.getOutput()).getDisplayName();
            if (!LegacyContainerCrafting.isDicovered(
                    (ItemStack) currentRecipe.getOutput(),
                    this.mc.statsCounter,
                    this.mc.thePlayer)) {
                craftingString = craftingString.replaceAll("[^ ]", "?");
            }

            if (craftingString.length() > 21) {
                craftingString = craftingString.substring(0, 18) + "...";
            }

            int maxLabelWidth = this.isSmall() ? 92 : 130;

            while (this.fontRenderer.stringWidth(craftingString) > maxLabelWidth
                    && craftingString.length() > 4) {
                craftingString = craftingString.substring(0, craftingString.length() - 4) + "...";
            }
        } else {
            craftingString = I18n.getInstance().translateKey("legacyui.guilabel.crafting");
        }

        this.drawStringCenteredNoShadow(
                this.fontRenderer,
                craftingString,
                this.GUIx + (this.isSmall() ? 59 : 73),
                this.GUIy + 98,
                LegacySettings.guiTextColor());
        this.drawStringCenteredNoShadow(
                this.fontRenderer,
                CategoryRegistry.getRecipeCategories().get(state.getTab()).getTranslatedKey(),
                this.GUIx + this.windowWidth / 2,
                this.GUIy + 35,
                LegacySettings.guiTextColor());
        GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.textureManager.loadTexture(LegacySettings.guiTexture(this.texture())).bind();
        this.drawSelectionCursorBackground();
        this.drawTypeIcons();
        int iconAmountToDraw =
                Math.min(
                        CategoryRegistry.getRecipeCategories().size()
                                - getPageNumber() * tabsPerPage,
                        this.isSinglePanel() ? 1 : tabsPerPage);

        for (int ix = 0; ix < iconAmountToDraw; ix++) {
            boolean isSelected = state.getTab() % tabsPerPage == ix;
            if (isSelected) {
                RecipeCategory category =
                        CategoryRegistry.getRecipeCategories()
                                .get(getPageNumber() * tabsPerPage + ix);
                double size = (double) (24.0F - category.iconShrink);
                double x0 =
                        (double) this.GUIx
                                + 5.5
                                + (double) (34 * ix)
                                + (double) (category.iconShrink / 2.0F);
                double y0 = (double) ((float) (this.GUIy + 2) + category.iconShrink / 2.0F);
                this.drawTabIcon(category, x0, y0, size);
            } else {
                RecipeCategory category =
                        CategoryRegistry.getRecipeCategories()
                                .get(getPageNumber() * tabsPerPage + ix);
                double size = (double) (24.0F - category.iconShrink);
                double x0 =
                        (double) this.GUIx
                                + 5.5
                                + (double) (34 * ix)
                                + (double) (category.iconShrink / 2.0F);
                double y0 = (double) ((float) (this.GUIy + 2) + category.iconShrink / 2.0F);
                this.drawTabIcon(category, x0, y0, size);
            }
        }
    }

    private void drawTabIcon(RecipeCategory category, double x0, double y0, double size) {
        if (category.iconStack == null) {
            IconCoordinate coordinate = category.iconCoordinate;
            this.drawIconTextureDouble(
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
                typeIconRenderer = new ItemElement(this.mc);
            }

            typeIconRenderer.render(
                    category.iconStack,
                    (int) Math.round(x0 + size / 2.0 - 8.0),
                    (int) Math.round(y0 + size / 2.0 - 8.0));
            GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    private String texture() {
        return this.isSmall() ? "legacycrafting_small" : "legacycrafting";
    }

    private boolean isSinglePanel() {
        return CategoryRegistry.getCraftingType() != 0;
    }

    private void drawTypeIcons() {
        if (typeIconRenderer == null) {
            typeIconRenderer = new ItemElement(this.mc);
        }

        for (int i = 0; i < this.typeButtons.length; i++) {
            if (this.typeButtons[i].enabled) {
                int x = this.GUIx - 18;
                int y = this.GUIy + 28 + 7 + 31 * panelSlot(i);
                typeIconRenderer.render(PANEL_ICONS[i], x, y);
            }
        }

        GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.textureManager.loadTexture(LegacySettings.guiTexture(this.texture())).bind();
    }

    private void drawSelectionCursorForeground() {
        int x = 34 + 18 * visibleSlot();
        int y = 47;
        if (this.displayGroups()[CraftingUiState.get().getSlot()].getRecipes(this.isSmall()).size()
                > 1) {
            Draw.drawTexturedModalRect(
                    this, (double) (x - 1), 47.0, 35.0, 175.0, 26.0, 24.0, 0.001953125);
            Draw.drawTexturedModalRect(
                    this, (double) (x - 1), 16.0, 115.0, 175.0, 26.0, 31.0, 0.001953125);
            Draw.drawTexturedModalRect(
                    this, (double) (x - 1), 71.0, 141.0, 175.0, 26.0, 31.0, 0.001953125);
        } else {
            Draw.drawTexturedModalRect(
                    this, (double) x, 47.0, 36.0, 175.0, 24.0, 24.0, 0.001953125);
        }
    }

    private void drawSelectionCursorBackground() {
        int x = 12 + 18 * visibleSlot();
        int y = 46;
        if (this.displayGroups()[CraftingUiState.get().getSlot()].getRecipes(this.isSmall()).size()
                > 1) {
            Draw.drawTexturedModalRect(
                    this,
                    (double) (this.GUIx + x - 1),
                    (double) (this.GUIy + 46 - 17),
                    167.0,
                    175.0,
                    18.0,
                    18.0,
                    0.001953125);
            Draw.drawTexturedModalRect(
                    this,
                    (double) (this.GUIx + x - 1),
                    (double) (this.GUIy + 46 + 25),
                    167.0,
                    175.0,
                    18.0,
                    18.0,
                    0.001953125);
        }
    }

    public void renderCraftingDisplay(int mouseX, int mouseY) {
        boolean holdingItem = this.mc.thePlayer.inventory.getHeldItemStack() != null;
        boolean isItem = false;

        for (int i = 1; i < (this.craftingSize <= 4 ? 5 : 10); i++) {
            isItem =
                    isItem
                            || this.inventorySlots.getSlot(i) != null
                                    && this.inventorySlots.getSlot(i).getItemStack() != null;
        }

        boolean result =
                (!holdingItem || this.inventoryRegion.isHovered(mouseX, mouseY)) && !isItem;
        this.craftingButton.enabled = result;
        CraftingUiState.get().setShowCraftDisplay(result);
    }

    public void guiSpecificControllerInput(ControllerInput controllerInput) {
        super.guiSpecificControllerInput(controllerInput);
        if (controllerInput.buttonRightShoulder.pressedThisFrame()
                || controllerInput.buttonRightShoulder.isPressed()
                        && RepeatInputHandler.doRepeatInput(-2, 166)
                        && controllerInput.buttonRightShoulder.getHoldTime() > 3) {
            RepeatInputHandler.manualSuccess(-2);
            this.scrollTab(1);
        }

        if (controllerInput.buttonLeftShoulder.pressedThisFrame()
                || controllerInput.buttonLeftShoulder.isPressed()
                        && RepeatInputHandler.doRepeatInput(-2, 166)
                        && controllerInput.buttonLeftShoulder.getHoldTime() > 3) {
            RepeatInputHandler.manualSuccess(-2);
            this.scrollTab(-1);
        }

        if (controllerInput.buttonLeftTrigger.pressedThisFrame()) {
            this.stepType(-1);
        }

        if (controllerInput.joyRight.getButton().pressedThisFrame()) {
            this.toggleSmartSorting();
        }

        if (controllerInput.buttonRightTrigger.pressedThisFrame()) {
            this.stepType(1);
        }

        if (!this.inventoryRegion.isHovered(
                        (int) this.mc.controllerInput.cursorX,
                        (int) this.mc.controllerInput.cursorY)
                && (!this.craftingRegion.isHovered(
                                (int) this.mc.controllerInput.cursorX,
                                (int) this.mc.controllerInput.cursorY)
                        || CraftingUiState.get().isShowCraftDisplay())) {
            float stickThreshold = 0.5F;
            float stickX = controllerInput.joyLeft.getX();
            float stickY = controllerInput.joyLeft.getY();
            if (this.navStep(0, controllerInput.digitalPad.right.isPressed() || stickX > 0.5F)) {
                this.scrollSlot(1);
            }

            if (this.navStep(1, controllerInput.digitalPad.left.isPressed() || stickX < -0.5F)) {
                this.scrollSlot(-1);
            }

            if (this.navStep(2, controllerInput.digitalPad.up.isPressed() || stickY < -0.5F)) {
                this.scrollGroup(-1);
            }

            if (this.navStep(3, controllerInput.digitalPad.down.isPressed() || stickY > 0.5F)) {
                this.scrollGroup(1);
            }

            if (controllerInput.buttonA.pressedThisFrame()
                    || controllerInput.buttonA.isPressed()
                            && controllerInput.buttonA.getHoldTime() >= 10
                            && RepeatInputHandler.doRepeatInput(-10, 50)) {
                this.craft(
                        controllerInput.buttonA.pressedThisFrame()
                                && CraftingUiState.get().isShowCraftDisplay());
            }
        } else {
            Arrays.fill(this.navHoldStart, 0L);
        }
    }

    private boolean navStep(int direction, boolean held) {
        long now = System.currentTimeMillis();
        if (!held) {
            this.navHoldStart[direction] = 0L;
            return false;
        } else if (this.navHoldStart[direction] == 0L) {
            this.navHoldStart[direction] = now;
            this.navLastStep[direction] = now;
            return true;
        } else {
            long heldFor = now - this.navHoldStart[direction];
            if (heldFor < 250L) {
                return false;
            } else {
                long delay = Math.max(60L, 150L - (heldFor - 250L) / 8L);
                if (now - this.navLastStep[direction] < delay) {
                    return false;
                } else {
                    this.navLastStep[direction] = now;
                    return true;
                }
            }
        }
    }

    @Override
    public boolean playDefaultPressSound() {
        return false;
    }

    @Override
    public boolean enableDefaultSnapping() {
        return this.inventoryRegion.isHovered(
                        (int) this.mc.controllerInput.cursorX,
                        (int) this.mc.controllerInput.cursorY)
                || this.craftingRegion.isHovered(
                                (int) this.mc.controllerInput.cursorX,
                                (int) this.mc.controllerInput.cursorY)
                        && !CraftingUiState.get().isShowCraftDisplay();
    }

    public static int getPageNumber() {
        return CraftingUiState.get().getTab() / tabsPerPage;
    }

    public void selectPage(int pageNumber) {
        int lastPage = (CategoryRegistry.getRecipeCategories().size() - 1) / tabsPerPage;
        int desiredPage = pageNumber;
        if (pageNumber < 0) {
            desiredPage = lastPage;
        }

        if (desiredPage > lastPage) {
            desiredPage = 0;
        }

        this.selectTab(desiredPage * tabsPerPage);
    }
}
