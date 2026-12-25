package useless.legacyui.gui.console;

import net.minecraft.client.gui.Screen;
import net.minecraft.core.data.gamerule.GameRule;
import net.minecraft.core.data.gamerule.GameRuleBoolean;
import net.minecraft.core.data.gamerule.GameRuleCollection;
import net.minecraft.core.data.gamerule.GameRuleEnum;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.entity.EntityDispatcher;
import net.minecraft.core.entity.EntityDispatcher.EntityDispatcherEntry;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.lang.I18n;
import net.minecraft.core.world.Dimension;
import net.minecraft.core.world.settings.ListValueSettingNode;
import net.minecraft.core.world.settings.SettingNode;
import net.minecraft.core.world.settings.SettingNodeChildrenProvider;
import net.minecraft.core.world.settings.SettingNodesValues;
import net.minecraft.core.world.settings.ValueSettingNode;
import net.minecraft.core.world.settings.WorldConfiguration;
import net.minecraft.core.world.settings.WorldSettingNodes;
import net.minecraft.core.world.settings.impl.RangeIntegerSettingNode;
import net.minecraft.core.world.type.WorldTypeGroups;
import net.minecraft.core.world.type.WorldTypeGroups.Group;

import useless.legacyui.gui.elements.options.LegacyHeaderEntry;
import useless.legacyui.gui.elements.options.LegacyOptionEntry;
import useless.legacyui.gui.elements.options.LegacySliderEntry;
import useless.legacyui.gui.elements.options.LegacyTickBoxEntry;

import java.util.List;
import java.util.Locale;

public class GuiConsoleWorldSettings extends GuiConsolePanelScreen {
    private static final int TAB_WORLD = 0;
    private static final int TAB_GAME_RULES = 1;
    private static final int TAB_MOB_SPAWNING = 2;
    private final WorldConfiguration configuration;

    public GuiConsoleWorldSettings(Screen parent, WorldConfiguration configuration) {
        super(parent);
        this.configuration = configuration;
        this.setTabs(
                new String[] {
                    translate("gui.world_settings.page.world_settings.title"),
                    translate("gui.world_settings.page.game_rules.title"),
                    translate("gui.world_settings.page.mob_spawning.title")
                });
    }

    @Override
    protected String getTitle() {
        return null;
    }

    @Override
    protected int getPreferredPanelWidth() {
        return 300;
    }

    @Override
    protected void buildEntries(List<LegacyOptionEntry> entries) {
        switch (this.currentTab) {
            case 0:
                entries.add(new GuiConsoleWorldSettings.WorldTypeSlider());
                this.addDimension(
                        entries,
                        Dimension.OVERWORLD,
                        "gui.world_settings.page.world_settings.category.overworld");
                this.addDimension(
                        entries,
                        Dimension.NETHER,
                        "gui.world_settings.page.world_settings.category.nether");
                break;
            case 1:
                this.addGameRules(entries);
                break;
            case 2:
                this.addMobSpawning(entries);
        }
    }

    private void addDimension(
            List<LegacyOptionEntry> entries, Dimension dimension, String titleKey) {
        int before = entries.size();
        entries.add(new LegacyHeaderEntry(translate(titleKey)));
        this.addNodes(entries, WorldSettingNodes.getRootNode(), dimension, 0);
        if (entries.size() == before + 1) {
            entries.remove(before);
        }
    }

    private void addNodes(
            List<LegacyOptionEntry> entries, SettingNode node, Dimension dimension, int depth) {
        SettingNodeChildrenProvider children = node.getChildrenProvider();
        if (children != null && node.areChildrenVisible(dimension, this.configuration)) {
            for (SettingNode child : children) {
                if (child.isVisible(dimension, this.configuration)) {
                    int childDepth = depth;
                    if (child instanceof ValueSettingNode) {
                        LegacyOptionEntry entry =
                                this.valueEntry((ValueSettingNode<?>) child, dimension);
                        if (entry != null) {
                            entry.indent = depth * 10;
                            entries.add(entry);
                            childDepth = depth + 1;
                        }
                    }

                    this.addNodes(entries, child, dimension, childDepth);
                }
            }
        }
    }

    private LegacyOptionEntry valueEntry(ValueSettingNode node, Dimension dimension) {
        SettingNodesValues values = this.configuration.getDimensionSettings(dimension);
        Object current = this.currentValue(node, dimension);
        if (!node.validateValue(current, dimension, this.configuration)) {
            values.withNotificationsSuppressed(
                    settings ->
                            settings.setNodeValue(
                                    node, node.getDefaultValue(dimension, this.configuration)));
        }

        String label = node.getName().toString();
        if (node instanceof RangeIntegerSettingNode) {
            return new GuiConsoleWorldSettings.RangeSlider(
                    (RangeIntegerSettingNode) node, dimension, label);
        } else if (node instanceof ListValueSettingNode) {
            return new GuiConsoleWorldSettings.ListSlider(
                    (ListValueSettingNode<Object>) node, dimension, label);
        } else {
            return node.getValueClass() == Boolean.class
                    ? new LegacyTickBoxEntry(
                            label,
                            () -> Boolean.TRUE.equals(this.currentValue(node, dimension)),
                            value -> {
                                values.setNodeValue(node, value);
                                this.refreshEntries();
                            })
                    : null;
        }
    }

    private Object currentValue(ValueSettingNode node, Dimension dimension) {
        Object value =
                this.configuration
                        .getDimensionSettings(dimension)
                        .getNodeValue(node, this.configuration);
        return value != null ? value : node.getDefaultValue(dimension, this.configuration);
    }

    private void addGameRules(List<LegacyOptionEntry> entries) {
        final GameRuleCollection rules = this.configuration.getGameRules();

        for (final GameRule<?> rule : Registries.GAME_RULES) {
            final String label = translate(rule.getTranslationKey() + ".name");
            if (rule instanceof GameRuleBoolean booleanRule) {
                entries.add(
                        new LegacyTickBoxEntry(
                                label,
                                () -> Boolean.TRUE.equals(rules.getValue(booleanRule)),
                                value -> rules.setValue(booleanRule, value)));
            } else if (rule instanceof GameRuleEnum enumRule) {
                final Enum<?>[] values = enumRule.getValues();
                entries.add(
                        new LegacySliderEntry() {
                            private int index() {
                                Object current = rules.getValue(enumRule);

                                for (int i = 0; i < values.length; i++) {
                                    if (values[i] == current) {
                                        return i;
                                    }
                                }

                                return 0;
                            }

                            @Override
                            protected int getSteps() {
                                return values.length;
                            }

                            @Override
                            protected double getProgress() {
                                return values.length > 1
                                        ? (double) this.index() / (double) (values.length - 1)
                                        : 0.0;
                            }

                            @Override
                            protected void setProgress(double progress) {
                                rules.setValue(
                                        enumRule,
                                        values[
                                                (int)
                                                        Math.round(
                                                                clamp(progress)
                                                                        * (double)
                                                                                (values.length
                                                                                        - 1))]);
                            }

                            @Override
                            protected String getMessage() {
                                return label
                                        + ": "
                                        + GuiConsolePanelScreen.translate(
                                                rule.getTranslationKey()
                                                        + ".value."
                                                        + values[this.index()]
                                                                .name()
                                                                .toLowerCase(Locale.ROOT));
                            }
                        });
            }
        }
    }

    private void addMobSpawning(List<LegacyOptionEntry> entries) {
        entries.add(
                new LegacyTickBoxEntry(
                        translate("gui.world_settings.page.mob_spawning.hostile"),
                        () -> this.configuration.getSpawnerConfig().allowHostile,
                        value -> this.configuration.getSpawnerConfig().setHostileSpawning(value)));
        entries.add(
                new LegacyTickBoxEntry(
                        translate("gui.world_settings.page.mob_spawning.passive"),
                        () -> this.configuration.getSpawnerConfig().allowPassive,
                        value -> this.configuration.getSpawnerConfig().setPassiveSpawning(value)));
        entries.add(new LegacyHeaderEntry(translate("gui.world_settings.page.mob_spawning.title")));

        for (EntityDispatcherEntry<?> entry : EntityDispatcher.getInstance().entries) {
            if (Mob.class.isAssignableFrom(entry.entityClass) && entry.nameKey != null) {
                entries.add(
                        new LegacyTickBoxEntry(
                                I18n.getInstance().translateKey(entry.nameKey),
                                () ->
                                        this.configuration
                                                .getSpawnerConfig()
                                                .canMobSpawn(entry.namespaceID),
                                value ->
                                        this.configuration
                                                .getSpawnerConfig()
                                                .setMobSpawn(entry.namespaceID, value)));
            }
        }
    }

    private class ListSlider extends LegacySliderEntry {
        private final ListValueSettingNode<Object> node;
        private final Dimension dimension;
        private final String label;

        ListSlider(ListValueSettingNode<Object> node, Dimension dimension, String label) {
            this.node = node;
            this.dimension = dimension;
            this.label = label;
        }

        private List<Object> values() {
            return this.node.getValues(this.dimension, GuiConsoleWorldSettings.this.configuration);
        }

        @Override
        protected int getSteps() {
            return this.values().size();
        }

        @Override
        protected double getProgress() {
            List<Object> values = this.values();
            int index =
                    Math.max(
                            0,
                            values.indexOf(
                                    GuiConsoleWorldSettings.this.currentValue(
                                            this.node, this.dimension)));
            return values.size() > 1 ? (double) index / (double) (values.size() - 1) : 0.0;
        }

        @Override
        protected void setProgress(double progress) {
            List<Object> values = this.values();
            if (!values.isEmpty()) {
                GuiConsoleWorldSettings.this
                        .configuration
                        .getDimensionSettings(this.dimension)
                        .setNodeValue(
                                this.node,
                                values.get(
                                        (int)
                                                Math.round(
                                                        clamp(progress)
                                                                * (double) (values.size() - 1))));
                GuiConsoleWorldSettings.this.refreshEntries();
            }
        }

        @Override
        protected String getMessage() {
            return this.label
                    + ": "
                    + this.node
                            .getValueText(
                                    GuiConsoleWorldSettings.this.currentValue(
                                            this.node, this.dimension))
                            .toString();
        }
    }

    private class RangeSlider extends LegacySliderEntry {
        private final RangeIntegerSettingNode node;
        private final Dimension dimension;
        private final String label;

        RangeSlider(RangeIntegerSettingNode node, Dimension dimension, String label) {
            this.node = node;
            this.dimension = dimension;
            this.label = label;
        }

        private int min() {
            return this.node.getMinimumValue(
                    this.dimension, GuiConsoleWorldSettings.this.configuration);
        }

        private int max() {
            return this.node.getMaximumValue(
                    this.dimension, GuiConsoleWorldSettings.this.configuration);
        }

        private int value() {
            return (Integer) GuiConsoleWorldSettings.this.currentValue(this.node, this.dimension);
        }

        @Override
        protected double getProgress() {
            return this.max() == this.min()
                    ? 0.0
                    : (double) (this.value() - this.min()) / (double) (this.max() - this.min());
        }

        @Override
        protected double getKeyStep() {
            int range = Math.max(1, this.max() - this.min());
            return (double) Math.max(1, Math.round((float) range / 20.0F)) / (double) range;
        }

        @Override
        protected void setProgress(double progress) {
            int value =
                    (int)
                            Math.round(
                                    (double) this.min()
                                            + clamp(progress) * (double) (this.max() - this.min()));
            GuiConsoleWorldSettings.this
                    .configuration
                    .getDimensionSettings(this.dimension)
                    .setNodeValue(this.node, value);
        }

        @Override
        protected String getMessage() {
            return this.label + ": " + this.node.getValueText(this.value()).toString();
        }
    }

    private class WorldTypeSlider extends LegacySliderEntry {
        @Override
        protected int getSteps() {
            return WorldTypeGroups.GROUPS.size();
        }

        @Override
        protected double getProgress() {
            int index =
                    Math.max(
                            0,
                            WorldTypeGroups.GROUPS.indexOf(
                                    GuiConsoleWorldSettings.this.configuration
                                            .getWorldTypeGroup()));
            return this.getSteps() > 1 ? (double) index / (double) (this.getSteps() - 1) : 0.0;
        }

        @Override
        protected void setProgress(double progress) {
            GuiConsoleWorldSettings.this.configuration.setWorldTypeGroup(
                    (Group)
                            WorldTypeGroups.GROUPS.get(
                                    (int)
                                            Math.round(
                                                    clamp(progress)
                                                            * (double) (this.getSteps() - 1))));
            GuiConsoleWorldSettings.this.refreshEntries();
        }

        @Override
        protected String getMessage() {
            return GuiConsolePanelScreen.translate("gui.world_settings.label.world_type")
                    + ": "
                    + GuiConsolePanelScreen.translate(
                            GuiConsoleWorldSettings.this
                                            .configuration
                                            .getWorldTypeGroup()
                                            .get(Dimension.OVERWORLD)
                                            .getLanguageKey()
                                    + ".name");
        }
    }
}
