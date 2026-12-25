package useless.legacyui.gui.console;

import net.minecraft.client.gui.Gui;

import useless.legacyui.gui.Draw;
import useless.legacyui.gui.elements.options.LegacyOptionEntry;

import java.util.ArrayList;
import java.util.List;

public class ConsoleEntryList {
    public static final int SCROLLBAR_WIDTH = 8;
    private static final double TEX_SCALE = 0.00390625;
    public final List<LegacyOptionEntry> entries = new ArrayList<>();
    public int focusedIndex = -1;
    public int scrollRow = 0;
    public int x;
    public int top;
    public int width;
    public int visibleRows = 1;
    public int rowPitch = 20;

    public void setBounds(int x, int top, int width, int visibleRows, int rowPitch) {
        this.x = x;
        this.top = top;
        this.width = width;
        this.visibleRows = Math.max(1, visibleRows);
        this.rowPitch = rowPitch;
        this.clampScroll();
    }

    public void setEntries(List<LegacyOptionEntry> newEntries) {
        LegacyOptionEntry old = this.focused();
        if (old != null) {
            old.onFocusLost();
        }

        this.entries.clear();
        this.entries.addAll(newEntries);
        int start = Math.max(0, Math.min(this.focusedIndex, this.entries.size() - 1));
        this.focusedIndex = -1;

        for (int i = start; i < this.entries.size(); i++) {
            if (this.entries.get(i).isFocusable()) {
                this.focusedIndex = i;
                break;
            }
        }

        if (this.focusedIndex < 0) {
            for (int ix = start - 1; ix >= 0; ix--) {
                if (this.entries.get(ix).isFocusable()) {
                    this.focusedIndex = ix;
                    break;
                }
            }
        }

        this.ensureFocusedVisible();
    }

    public LegacyOptionEntry focused() {
        return this.focusedIndex >= 0 && this.focusedIndex < this.entries.size()
                ? this.entries.get(this.focusedIndex)
                : null;
    }

    public int nextFocusable(int index, int direction) {
        for (int i = index + direction; i >= 0 && i < this.entries.size(); i += direction) {
            if (this.entries.get(i).isFocusable()) {
                return i;
            }
        }

        return index;
    }

    public void setFocus(int index) {
        if (index != this.focusedIndex) {
            LegacyOptionEntry old = this.focused();
            if (old != null) {
                old.onFocusLost();
            }

            this.focusedIndex = index;
        }
    }

    public boolean moveFocus(int direction) {
        int next = this.nextFocusable(this.focusedIndex, direction);
        if (next == this.focusedIndex) {
            next = this.nextFocusable(direction > 0 ? -1 : this.entries.size(), direction);
        }

        boolean moved =
                next != this.focusedIndex
                        && next >= 0
                        && next < this.entries.size()
                        && this.entries.get(next).isFocusable();
        if (moved) {
            this.setFocus(next);
        }

        this.ensureFocusedVisible();
        return moved;
    }

    public void ensureFocusedVisible() {
        if (this.focusedIndex < 0) {
            this.clampScroll();
        } else {
            int first = this.focusedIndex;

            while (first > 0 && !this.entries.get(first - 1).isFocusable()) {
                first--;
            }

            if (first < this.scrollRow) {
                this.scrollRow = first;
            } else if (this.focusedIndex >= this.scrollRow + this.visibleRows) {
                this.scrollRow = this.focusedIndex - this.visibleRows + 1;
            }

            this.clampScroll();
        }
    }

    public void scroll(int rows) {
        this.scrollRow += rows;
        this.clampScroll();
    }

    public void clampScroll() {
        this.scrollRow =
                Math.max(
                        0,
                        Math.min(
                                this.scrollRow,
                                Math.max(0, this.entries.size() - this.visibleRows)));
    }

    public boolean hasScrollBar() {
        return this.entries.size() > this.visibleRows;
    }

    public int entryWidth() {
        return this.hasScrollBar() ? this.width - 8 - 4 : this.width;
    }

    public void layout() {
        for (int i = 0; i < this.entries.size(); i++) {
            LegacyOptionEntry entry = this.entries.get(i);
            int row = i - this.scrollRow;
            entry.x = this.x + entry.indent;
            entry.width = this.entryWidth() - entry.indent;
            entry.y =
                    row >= 0 && row < this.visibleRows
                            ? this.top + row * this.rowPitch + (this.rowPitch - entry.height) / 2
                            : -10000;
        }
    }

    public int height() {
        return this.visibleRows * this.rowPitch;
    }

    public LegacyOptionEntry focusableAt(int mx, int my) {
        for (int i = 0; i < this.entries.size(); i++) {
            if (this.entries.get(i).isFocusable()
                    && this.entries.get(i).y >= 0
                    && this.entries.get(i).isHovered(mx, my)) {
                return this.entries.get(i);
            }
        }

        return null;
    }

    public void render(int mx, int my, boolean showFocus) {
        for (int i = 0; i < this.entries.size(); i++) {
            LegacyOptionEntry entry = this.entries.get(i);
            if (entry.y >= 0) {
                entry.render(mx, my, showFocus && i == this.focusedIndex);
            }
        }
    }

    public int scrollBarX() {
        return this.x + this.width - 8;
    }

    public boolean isOverScrollBar(int mx, int my) {
        return this.hasScrollBar()
                && mx >= this.scrollBarX()
                && mx < this.scrollBarX() + 8
                && my >= this.top
                && my < this.top + this.height();
    }

    public void scrollToMouse(int my) {
        float progress = (float) (my - this.top) / (float) this.height();
        this.scrollRow = Math.round(progress * (float) (this.entries.size() - this.visibleRows));
        this.clampScroll();
    }

    public void renderScrollBar(Gui gui) {
        if (this.hasScrollBar()) {
            int trackTop = this.top + 2;
            int trackHeight = this.height() - 4;
            LegacyOptionEntry.bindTexture();
            Draw.drawNineSlice(
                    gui, this.scrollBarX(), trackTop, 8, trackHeight, 32, 0, 16, 16, 1, 0.00390625);
            int knobHeight = Math.max(12, trackHeight * this.visibleRows / this.entries.size());
            int maxScroll = this.entries.size() - this.visibleRows;
            int knobY =
                    trackTop + (trackHeight - knobHeight) * this.scrollRow / Math.max(1, maxScroll);
            Draw.drawNineSlice(
                    gui, this.scrollBarX(), knobY, 8, knobHeight, 48, 0, 16, 16, 3, 0.00390625);
        }
    }
}
