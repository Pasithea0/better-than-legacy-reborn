package useless.legacyui.gui.console;

import useless.legacyui.LegacySounds;
import useless.legacyui.gui.Draw;
import useless.legacyui.gui.elements.options.LegacyOptionEntry;
import useless.legacyui.settings.LegacySettings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The console panel's tab strip: owns the tab labels, the geometry above the panel, the selection
 * walk and both halves of the hit test, so the panel screen only forwards calls.
 */
final class ConsoleTabStrip {
    private final GuiConsolePanelScreen screen;
    private final List<String> labels = new ArrayList<>();

    ConsoleTabStrip(GuiConsolePanelScreen screen) {
        this.screen = screen;
    }

    void setTabs(String... labels) {
        this.labels.clear();
        this.labels.addAll(Arrays.asList(labels));
    }

    boolean isEmpty() {
        return this.labels.isEmpty();
    }

    void select(int tab, boolean playSound) {
        if (!this.labels.isEmpty()) {
            int newTab = Math.floorMod(tab, this.labels.size());

            for (int i = 0;
                    i < this.labels.size() && !this.screen.isTabEnabled(newTab);
                    i++) {
                newTab =
                        Math.floorMod(
                                newTab + (tab < this.screen.currentTab ? -1 : 1),
                                this.labels.size());
            }

            if (this.screen.isTabEnabled(newTab) && newTab != this.screen.currentTab) {
                if (playSound) {
                    LegacySounds.focus(true);
                }

                this.screen.currentTab = newTab;
                this.screen.list.focusedIndex = -1;
                this.screen.list.scrollRow = 0;
                this.screen.onTabChanged();
                this.screen.refreshEntries();
            }
        }
    }

    boolean click(int mx, int my) {
        if (!this.labels.isEmpty() && my >= this.screen.panelY - 24 && my < this.screen.panelY) {
            int tabWidth = this.screen.panelWidth / this.labels.size();
            if (mx >= this.screen.panelX
                    && mx < this.screen.panelX + tabWidth * this.labels.size()) {
                this.screen.selectTab((mx - this.screen.panelX) / tabWidth, true);
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    void draw(boolean selected) {
        if (!this.labels.isEmpty()) {
            int tabWidth = this.screen.panelWidth / this.labels.size();

            for (int i = 0; i < this.labels.size(); i++) {
                int x = this.screen.panelX + tabWidth * i;
                boolean isCurrent = i == this.screen.currentTab;
                if (selected == isCurrent) {
                    LegacyOptionEntry.bindTexture();
                    if (isCurrent) {
                        Draw.drawNineSlice(
                                this.screen,
                                x,
                                this.screen.panelY - 24 - 2,
                                tabWidth,
                                30,
                                0,
                                56,
                                35,
                                30,
                                4,
                                0.00390625);
                    } else {
                        Draw.drawNineSlice(
                                this.screen,
                                x,
                                this.screen.panelY - 24,
                                tabWidth,
                                24,
                                0,
                                32,
                                35,
                                24,
                                4,
                                0.00390625);
                    }

                    int color =
                            !this.screen.isTabEnabled(i) ? 8421504 : LegacySettings.guiTextColor();
                    this.screen.drawStringCenteredNoShadow(
                            this.screen.fontRenderer,
                            this.labels.get(i),
                            x + tabWidth / 2,
                            this.screen.panelY - 24 + (isCurrent ? 7 : 9),
                            color);
                }
            }
        }
    }
}
