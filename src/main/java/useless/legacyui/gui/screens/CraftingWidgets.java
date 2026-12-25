package useless.legacyui.gui.screens;

import net.minecraft.client.gui.ButtonElement;
import net.minecraft.core.lang.I18n;

import useless.legacyui.gui.elements.GuiButtonPrompt;
import useless.legacyui.gui.elements.GuiRegion;
import useless.legacyui.settings.LegacySettings;
import useless.legacyui.sorting.CategoryRegistry;

import java.util.List;

/**
 * Builds and registers the crafting screen's widgets: the type panel buttons, the tab strip, the
 * recipe slot column, the scroll, craft and page buttons, the hover regions and the prompt row.
 *
 * <p>Widgets are registered on the screen's button list in the same order as before, because the
 * ids derived from {@code buttons.size()} are what {@code buttonClicked} dispatches on.
 */
final class CraftingWidgets {
    private CraftingWidgets() {}

    static void build(GuiLegacyCrafting gui, CraftingLayout layout) {
        List<ButtonElement> buttons = gui.buttons;

        for (int i = 0; i < gui.typeButtons.length; i++) {
            gui.typeButtons[i] =
                    new ButtonElement(
                            buttons.size(),
                            layout.guiX - 26,
                            layout.guiY + 28 + 31 * layout.panelSlot(i),
                            26,
                            30,
                            "");
            gui.typeButtons[i].mute();
            gui.typeButtons[i].visible = false;
            gui.typeButtons[i].enabled = CategoryRegistry.hasPanel(i);
            buttons.add(gui.typeButtons[i]);
        }

        for (int i = 0; i < gui.tabButtons.length; i++) {
            gui.tabButtons[i] =
                    new ButtonElement(
                            buttons.size(),
                            layout.guiX + 34 * i,
                            layout.guiY,
                            34,
                            24,
                            "");
            gui.tabButtons[i].mute();
            gui.tabButtons[i].visible = false;
            gui.tabButtons[i].enabled = i < layout.tabsPerPage;
            buttons.add(gui.tabButtons[i]);
        }

        for (int i = 0; i < gui.slotButtons.length; i++) {
            gui.slotButtons[i] =
                    new ButtonElement(
                            buttons.size(),
                            layout.guiX + 11 + 18 * i,
                            layout.guiY + 55,
                            18,
                            18,
                            "");
            gui.slotButtons[i].mute();
            gui.slotButtons[i].visible = false;
            gui.slotButtons[i].enabled = i < layout.visibleSlots;
            buttons.add(gui.slotButtons[i]);
        }

        gui.scrollUp =
                new ButtonElement(
                        buttons.size(),
                        layout.guiX + 11,
                        layout.guiY + 55 - 32,
                        18,
                        29,
                        "");
        gui.scrollUp.visible = false;
        gui.scrollUp.mute();
        buttons.add(gui.scrollUp);
        gui.scrollDown =
                new ButtonElement(
                        buttons.size(),
                        layout.guiX + 11,
                        layout.guiY + 55 + 21,
                        18,
                        29,
                        "");
        gui.scrollDown.visible = false;
        gui.scrollDown.mute();
        buttons.add(gui.scrollDown);
        gui.craftingButton =
                new ButtonElement(
                        buttons.size(),
                        layout.guiX + (gui.isSmall() ? 77 : 102),
                        layout.guiY + 122,
                        26,
                        26,
                        "");
        gui.craftingButton.visible = false;
        gui.craftingButton.mute();
        buttons.add(gui.craftingButton);
        gui.nextPageButton =
                new ButtonElement(
                        buttons.size() + 1,
                        layout.guiX + layout.windowWidth + 2,
                        layout.guiY + 4,
                        20,
                        20,
                        ">");
        gui.nextPageButton.visible = pageButtonsVisible(gui, layout);
        buttons.add(gui.nextPageButton);
        gui.lastPageButton =
                new ButtonElement(
                        buttons.size() + 1, layout.guiX - 22, layout.guiY + 4, 20, 20, "<");
        gui.lastPageButton.visible = pageButtonsVisible(gui, layout);
        buttons.add(gui.lastPageButton);
        gui.inventoryRegion =
                new GuiRegion(
                        100,
                        layout.guiX + (gui.isSmall() ? 113 : 147),
                        layout.guiY + 93,
                        116,
                        75);
        gui.craftingRegion =
                gui.isSmall()
                        ? new GuiRegion(100, layout.guiX + 16, layout.guiY + 117, 36, 36)
                        : new GuiRegion(100, layout.guiX + 16, layout.guiY + 105, 60, 60);
        buildPrompts(gui, layout);
    }

    private static boolean pageButtonsVisible(GuiLegacyCrafting gui, CraftingLayout layout) {
        return !gui.isSinglePanel()
                && CategoryRegistry.getRecipeCategories().size() > layout.tabsPerPage;
    }

    private static void buildPrompts(GuiLegacyCrafting gui, CraftingLayout layout) {
        I18n translator = I18n.getInstance();
        gui.prompts.clear();
        gui.prompts.add(
                new GuiButtonPrompt(
                        101,
                        50,
                        gui.height - 30,
                        3,
                        translator.translateKey("legacyui.prompt.craft"),
                        new int[] {0}));
        gui.prompts.add(
                new GuiButtonPrompt(
                        102,
                        gui.prompts.get(0).xPosition + gui.prompts.get(0).width + 3,
                        gui.height - 30,
                        3,
                        translator.translateKey("legacyui.prompt.back"),
                        new int[] {1}));
        gui.prompts.add(
                new GuiButtonPrompt(
                        102,
                        gui.prompts.get(1).xPosition + gui.prompts.get(1).width + 3,
                        gui.height - 30,
                        3,
                        translator.translateKey("legacyui.prompt.tabselect"),
                        new int[] {9, 10}));
        if (layout.panelCount() > 1) {
            GuiButtonPrompt previous = gui.prompts.get(gui.prompts.size() - 1);
            gui.prompts.add(
                    new GuiButtonPrompt(
                            104,
                            previous.xPosition + previous.width + 3,
                            gui.height - 30,
                            3,
                            translator.translateKey("legacyui.prompt.crafting_type"),
                            new int[] {11, 12}));
        }

        addSmartSortingPrompt(gui.prompts, gui.height);
    }

    /** Appends the smart-sorting prompt after the last prompt in {@code prompts}. */
    static void addSmartSortingPrompt(List<GuiButtonPrompt> prompts, int screenHeight) {
        GuiButtonPrompt previous = prompts.get(prompts.size() - 1);
        I18n translator = I18n.getInstance();
        String state =
                translator.translateKey(
                        (Boolean) LegacySettings.SORT_CRAFTABLE_FIRST.value
                                ? "options.on"
                                : "options.off");
        prompts.add(
                new GuiButtonPrompt(
                        103,
                        previous.xPosition + previous.width + 3,
                        screenHeight - 30,
                        3,
                        translator.translateKeyAndFormat(
                                "legacyui.prompt.smartsorting", new Object[] {state}),
                        new int[] {8}));
    }
}
