package useless.legacyui.gui.console;

import net.minecraft.client.gui.options.components.BooleanOptionComponent;
import net.minecraft.client.gui.options.components.BooleanToggleComponent;
import net.minecraft.client.gui.options.components.ButtonComponent;
import net.minecraft.client.gui.options.components.DifficultyOptionComponent;
import net.minecraft.client.gui.options.components.FloatOptionComponent;
import net.minecraft.client.gui.options.components.FloatSliderComponent;
import net.minecraft.client.gui.options.components.IntegerOptionComponent;
import net.minecraft.client.gui.options.components.KeyBindingComponent;
import net.minecraft.client.gui.options.components.OptionsCategory;
import net.minecraft.client.gui.options.components.OptionsComponent;
import net.minecraft.client.gui.options.components.ShortcutComponent;
import net.minecraft.client.gui.options.components.ToggleableOptionComponent;
import net.minecraft.client.gui.options.data.OptionsPage;
import net.minecraft.client.option.OptionBoolean;
import net.minecraft.client.option.OptionFloat;
import net.minecraft.client.option.OptionInteger;
import net.minecraft.client.option.OptionToggleable;
import net.minecraft.core.lang.I18n;

import useless.legacyui.gui.elements.options.LegacyButtonEntry;
import useless.legacyui.gui.elements.options.LegacyFloatSliderEntry;
import useless.legacyui.gui.elements.options.LegacyHeaderEntry;
import useless.legacyui.gui.elements.options.LegacyKeyBindingEntry;
import useless.legacyui.gui.elements.options.LegacyOptionEntry;
import useless.legacyui.gui.elements.options.LegacyTickBoxEntry;
import useless.legacyui.gui.elements.options.LegacyToggleableSliderEntry;
import useless.legacyui.mixins.console.BooleanOptionComponentAccessor;
import useless.legacyui.mixins.console.BooleanToggleComponentAccessor;
import useless.legacyui.mixins.console.ButtonComponentAccessor;
import useless.legacyui.mixins.console.DifficultyOptionComponentAccessor;
import useless.legacyui.mixins.console.FloatOptionComponentAccessor;
import useless.legacyui.mixins.console.FloatSliderComponentAccessor;
import useless.legacyui.mixins.console.IntegerOptionComponentAccessor;
import useless.legacyui.mixins.console.KeyBindingComponentAccessor;
import useless.legacyui.mixins.console.OptionsCategoryAccessor;
import useless.legacyui.mixins.console.ShortcutComponentAccessor;
import useless.legacyui.mixins.console.ToggleableOptionComponentAccessor;

import java.util.ArrayList;
import java.util.List;

public final class ConsoleOptionsAdapter {
    private ConsoleOptionsAdapter() {}

    public static boolean isConvertible(OptionsPage page) {
        for (OptionsComponent component : page.getComponents()) {
            if (!isSupported(component)) {
                return false;
            }
        }

        return !page.getComponents().isEmpty();
    }

    private static boolean isSupported(OptionsComponent component) {
        if (component instanceof OptionsCategory) {
            for (OptionsComponent child :
                    ((OptionsCategoryAccessor) component).legacyui$getComponents()) {
                if (!isSupported(child)) {
                    return false;
                }
            }

            return true;
        } else {
            return component instanceof BooleanOptionComponent
                    || component instanceof FloatOptionComponent
                    || component instanceof ToggleableOptionComponent
                    || component instanceof DifficultyOptionComponent
                    || component instanceof ShortcutComponent
                    || component instanceof KeyBindingComponent
                    || component instanceof BooleanToggleComponent
                    || component instanceof FloatSliderComponent
                    || component instanceof IntegerOptionComponent;
        }
    }

    public static ConsoleOptionsAdapter.Result convert(OptionsPage page) {
        ConsoleOptionsAdapter.Result result = new ConsoleOptionsAdapter.Result();

        for (OptionsComponent component : page.getComponents()) {
            add(result, component);
        }

        return result;
    }

    public static ConsoleOptionsAdapter.Result convertSupported(OptionsPage page) {
        ConsoleOptionsAdapter.Result result = new ConsoleOptionsAdapter.Result();

        for (OptionsComponent component : page.getComponents()) {
            addSupported(result, component);
        }

        return result;
    }

    private static void addSupported(
            ConsoleOptionsAdapter.Result result, OptionsComponent component) {
        if (component instanceof OptionsCategory) {
            List<OptionsComponent> children = new ArrayList<>();

            for (OptionsComponent child :
                    ((OptionsCategoryAccessor) component).legacyui$getComponents()) {
                if (isSupported(child)) {
                    children.add(child);
                }
            }

            if (children.isEmpty()) {
                return;
            }

            result.entries.add(
                    new LegacyHeaderEntry(
                            translate(
                                    ((OptionsCategoryAccessor) component)
                                            .legacyui$getCategoryTranslationKey())));

            for (OptionsComponent childx : children) {
                addSupported(result, childx);
            }
        } else if (isSupported(component)) {
            add(result, component);
        }
    }

    private static String translate(String key) {
        return I18n.getInstance().translateKey(key);
    }

    private static void add(ConsoleOptionsAdapter.Result result, OptionsComponent component) {
        if (!(component instanceof OptionsCategory)) {
            if (component instanceof ShortcutComponent) {
                ShortcutComponentAccessor shortcut = (ShortcutComponentAccessor) component;
                result.entries.add(
                        new LegacyButtonEntry(
                                        translate(shortcut.legacyui$getShortcutTranslationKey()),
                                        shortcut.legacyui$getAction())
                                .withEnabled(() -> shortcut.legacyui$getButton().enabled));
            } else if (component instanceof ButtonComponent buttonComponent) {
                String label =
                        translate(
                                ((ButtonComponentAccessor) component).legacyui$getTranslationKey());
                result.resettable.add(buttonComponent);
                if (component instanceof BooleanOptionComponent) {
                    OptionBoolean option =
                            ((BooleanOptionComponentAccessor) component)
                                    .legacyui$getBooleanOption();
                    result.entries.add(
                            new LegacyTickBoxEntry(
                                    label,
                                    () -> (Boolean) option.value,
                                    value -> {
                                        option.set(value);
                                        option.onUpdate();
                                    }));
                } else if (component instanceof FloatOptionComponent) {
                    FloatOptionComponentAccessor accessor =
                            (FloatOptionComponentAccessor) component;
                    OptionFloat option = accessor.legacyui$getFloatOption();
                    result.entries.add(
                            new LegacyFloatSliderEntry(
                                    label,
                                    () -> (Float) option.value,
                                    value -> {
                                        option.set(value);
                                        option.onUpdate();
                                    },
                                    accessor.legacyui$getMinValue(),
                                    accessor.legacyui$getMaxValue(),
                                    option::getDisplayStringValue));
                } else if (component instanceof ToggleableOptionComponent) {
                    ToggleableOptionComponentAccessor accessor =
                            (ToggleableOptionComponentAccessor) component;
                    OptionToggleable<?> option = accessor.legacyui$getToggleableOption();
                    result.entries.add(
                            new LegacyToggleableSliderEntry(
                                    label,
                                    option,
                                    accessor.legacyui$isApplyOnRelease(),
                                    () -> true,
                                    option::getDisplayStringValue));
                } else if (component instanceof DifficultyOptionComponent) {
                    DifficultyOptionComponentAccessor accessor =
                            (DifficultyOptionComponentAccessor) component;
                    result.entries.add(
                            new LegacyToggleableSliderEntry(
                                    label,
                                    accessor.legacyui$getDifficultyOption(),
                                    false,
                                    accessor::legacyui$canSetDifficulty,
                                    accessor::legacyui$getDifficultyDisplayString));
                } else if (component instanceof KeyBindingComponent) {
                    result.entries.add(
                            new LegacyKeyBindingEntry(
                                    label,
                                    ((KeyBindingComponentAccessor) component)
                                            .legacyui$getKeyBinding()));
                } else if (component instanceof BooleanToggleComponent) {
                    BooleanToggleComponentAccessor accessor =
                            (BooleanToggleComponentAccessor) component;
                    result.entries.add(
                            new LegacyTickBoxEntry(
                                    label,
                                    accessor.legacyui$getGetter(),
                                    accessor.legacyui$getSetter()));
                } else if (component instanceof FloatSliderComponent) {
                    FloatSliderComponentAccessor accessor =
                            (FloatSliderComponentAccessor) component;
                    result.entries.add(
                            new LegacyFloatSliderEntry(
                                    label,
                                    accessor.legacyui$getFloatGetter(),
                                    accessor.legacyui$getFloatSetter(),
                                    accessor.legacyui$getSliderMin(),
                                    accessor.legacyui$getSliderMax(),
                                    () ->
                                            accessor.legacyui$getFormatter()
                                                    .apply(
                                                            accessor.legacyui$getFloatGetter()
                                                                    .get())));
                } else if (component instanceof IntegerOptionComponent) {
                    OptionInteger option =
                            ((IntegerOptionComponentAccessor) component)
                                    .legacyui$getIntegerOption();
                    result.entries.add(
                            new LegacyButtonEntry(
                                    () -> label + ": " + option.getDisplayStringValue(),
                                    () -> {
                                        option.set((Integer) option.value + 1);
                                        option.onUpdate();
                                    }));
                }
            }
        } else {
            OptionsCategoryAccessor category = (OptionsCategoryAccessor) component;
            result.entries.add(
                    new LegacyHeaderEntry(
                            translate(category.legacyui$getCategoryTranslationKey())));

            for (OptionsComponent child : category.legacyui$getComponents()) {
                add(result, child);
            }
        }
    }

    public static final class Result {
        public final List<LegacyOptionEntry> entries = new ArrayList<>();
        public final List<ButtonComponent> resettable = new ArrayList<>();
    }
}
