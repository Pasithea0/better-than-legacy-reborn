package useless.legacyui.gui.console;

import net.minecraft.client.gui.Screen;
import net.minecraft.core.achievement.stat.Stat;
import net.minecraft.core.achievement.stat.StatItem;
import net.minecraft.core.achievement.stat.StatList;
import net.minecraft.core.achievement.stat.StatsCounter;
import net.minecraft.core.item.Item;
import net.minecraft.core.lang.I18n;

import useless.legacyui.gui.elements.options.LegacyHeaderEntry;
import useless.legacyui.gui.elements.options.LegacyListItemEntry;
import useless.legacyui.gui.elements.options.LegacyOptionEntry;
import useless.legacyui.gui.elements.options.LegacyStatEntry;

import java.util.ArrayList;
import java.util.List;

public class GuiConsoleStats extends GuiConsolePanelScreen {
    private static final int TAB_GENERAL = 0;
    private static final int TAB_BLOCKS = 1;
    private static final int TAB_ITEMS = 2;
    private final StatsCounter counter;

    public GuiConsoleStats(Screen parent, StatsCounter counter) {
        super(parent);
        this.counter = counter;
        this.setTabs(
                new String[] {
                    translate("gui.statistics.button.general"),
                    translate("gui.statistics.button.blocks"),
                    translate("gui.statistics.button.items")
                });
    }

    @Override
    protected String getTitle() {
        return null;
    }

    @Override
    protected boolean useRecessedList() {
        return true;
    }

    @Override
    protected int getFixedListHeight() {
        return 170;
    }

    @Override
    protected int getPreferredPanelWidth() {
        return 300;
    }

    @Override
    protected int getRowPitch() {
        return this.currentTab == 0 ? 22 : 34;
    }

    @Override
    protected void onTabChanged() {
        this.init();
    }

    @Override
    protected void buildEntries(List<LegacyOptionEntry> entries) {
        switch (this.currentTab) {
            case 0:
                if (this.mc.thePlayer != null) {
                    entries.add(
                            new LegacyStatEntry(
                                    translate("legacyui.menu.score"),
                                    () ->
                                            this.mc.thePlayer == null
                                                    ? "0"
                                                    : String.valueOf(
                                                            this.mc.thePlayer.getScore())));
                }

                for (Stat stat : StatList.basicStats) {
                    entries.add(
                            new LegacyStatEntry(
                                    stat.getStatName(),
                                    () -> stat.getFormattedValue(this.counter.readStat(stat))));
                }
                break;
            case 1:
                this.addItemStats(
                        entries,
                        Item.getStats("stat_mined"),
                        "stat_mined",
                        "gui.statistics.label.times_mined",
                        "stat_crafted",
                        "gui.statistics.label.times_crafted",
                        "stat_used",
                        "gui.statistics.label.times_used");
                break;
            case 2:
                this.addItemStats(
                        entries,
                        StatList.usedItemStats,
                        "stat_used",
                        "gui.statistics.label.times_used",
                        "stat_broken",
                        "gui.statistics.label.times_depleted",
                        "stat_crafted",
                        "gui.statistics.label.times_crafted");
        }

        if (entries.isEmpty()) {
            entries.add(new LegacyHeaderEntry(translate("legacyui.menu.no_stats")).lightText());
        }
    }

    private String counts(List<Stat> stats, List<String> names, int from, int to) {
        StringBuilder text = new StringBuilder();

        for (int i = from; i < Math.min(to, stats.size()); i++) {
            if (text.length() > 0) {
                text.append("   ");
            }

            text.append(names.get(i))
                    .append(": ")
                    .append(stats.get(i).getFormattedValue(this.counter.readStat(stats.get(i))));
        }

        return text.length() == 0 ? null : text.toString();
    }

    private void addItemStats(
            List<LegacyOptionEntry> entries, List<Stat> stats, String... columns) {
        if (stats != null) {
            for (Stat stat : stats) {
                if (stat instanceof StatItem) {
                    Item item = ((StatItem) stat).getItem();
                    List<Stat> columnStats = new ArrayList<>();
                    List<String> columnNames = new ArrayList<>();
                    boolean used = false;

                    for (int i = 0; i + 1 < columns.length; i += 2) {
                        Stat columnStat = item.getStat(columns[i]);
                        if (columnStat != null) {
                            columnStats.add(columnStat);
                            columnNames.add(translate(columns[i + 1]));
                            used |= this.counter.readStat(columnStat) > 0;
                        }
                    }

                    if (used) {
                        String name =
                                I18n.getInstance().translateKey(item.getKey() + ".name").trim();
                        entries.add(
                                new LegacyListItemEntry(
                                                () -> name,
                                                () -> this.counts(columnStats, columnNames, 0, 2),
                                                () ->
                                                        this.counts(
                                                                columnStats,
                                                                columnNames,
                                                                2,
                                                                columnStats.size()))
                                        .withIcon(item.getDefaultStack()));
                    }
                }
            }
        }
    }
}
