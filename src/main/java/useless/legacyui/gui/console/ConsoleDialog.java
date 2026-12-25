package useless.legacyui.gui.console;

import net.minecraft.client.input.InputType;
import net.minecraft.client.render.font.FontRenderer;

import useless.legacyui.gui.Draw;
import useless.legacyui.gui.elements.options.LegacyButtonEntry;
import useless.legacyui.gui.elements.options.LegacyOptionEntry;
import useless.legacyui.settings.LegacySettings;

import java.util.ArrayList;
import java.util.List;

/**
 * The console panel's modal: a centred nine-slice box holding a title, wrapped message lines and a
 * short entry list (usually yes/no). Owns the open state, the layout maths, the drawing and the
 * list the panel screen routes input to while it is up.
 */
final class ConsoleDialog {
    private static final int MIN_WIDTH = 200;
    private final GuiConsolePanelScreen screen;
    private String title = null;
    private List<String> lines = new ArrayList<>();
    private final ConsoleEntryList list = new ConsoleEntryList();
    private boolean open = false;
    private int x;
    private int y;
    private int width;
    private int height;

    ConsoleDialog(GuiConsolePanelScreen screen) {
        this.screen = screen;
    }

    void open(String title, List<String> lines, List<LegacyOptionEntry> entries) {
        this.title = title;
        this.lines = lines;
        this.list.focusedIndex = -1;
        this.list.scrollRow = 0;
        this.list.setEntries(entries);
        this.open = true;
        this.layout();
    }

    void openConfirm(String message, String yesLabel, Runnable onYes) {
        List<LegacyOptionEntry> entries = new ArrayList<>();
        entries.add(
                new LegacyButtonEntry(
                        yesLabel,
                        () -> {
                            this.close();
                            onYes.run();
                        }));
        entries.add(
                new LegacyButtonEntry(
                        GuiConsolePanelScreen.translate("legacyui.options.reset.no"),
                        this::close));
        this.open(null, wrap(this.screen.fontRenderer, message, 280), entries);
        this.list.setFocus(1);
    }

    void close() {
        if (this.open) {
            LegacyOptionEntry focused = this.list.focused();
            if (focused != null) {
                focused.onFocusLost();
            }
        }

        this.open = false;
    }

    boolean isOpen() {
        return this.open;
    }

    ConsoleEntryList list() {
        return this.list;
    }

    void layout() {
        if (this.open) {
            int contentWidth = MIN_WIDTH;
            if (this.title != null) {
                contentWidth =
                        Math.max(
                                contentWidth,
                                this.screen.fontRenderer.stringWidth(this.title));
            }

            for (String line : this.lines) {
                contentWidth = Math.max(contentWidth, this.screen.fontRenderer.stringWidth(line));
            }

            this.width = Math.min(this.screen.width - 16, contentWidth + 24 + 8 + 4);
            int textHeight = (this.title != null ? 14 : 0) + this.lines.size() * 10 + 6;
            int maxRows = Math.max(1, (this.screen.height - 40 - textHeight - 20) / 22);
            int rows = Math.min(this.list.entries.size(), maxRows);
            this.height = 10 + textHeight + rows * 22 + 8;
            this.x = (this.screen.width - this.width) / 2;
            this.y = (this.screen.height - this.height) / 2;
            this.list.setBounds(this.x + 12, this.y + 10 + textHeight, this.width - 24, rows, 22);
        }
    }

    void render(int mx, int my) {
        this.screen.drawRect(0, 0, this.screen.width, this.screen.height, Integer.MIN_VALUE);
        this.layout();
        LegacyOptionEntry.bindTexture();
        Draw.drawNineSlice(
                this.screen,
                this.x,
                this.y,
                this.width,
                this.height,
                0,
                0,
                32,
                32,
                6,
                0.00390625);
        int textY = this.y + 10;
        if (this.title != null) {
            this.screen.drawStringCenteredNoShadow(
                    this.screen.fontRenderer,
                    this.title,
                    this.screen.width / 2,
                    textY,
                    LegacySettings.guiTextColor());
            textY += 14;
        }

        for (String line : this.lines) {
            this.screen.drawStringCenteredNoShadow(
                    this.screen.fontRenderer,
                    line,
                    this.screen.width / 2,
                    textY,
                    LegacySettings.guiTextColor());
            textY += 10;
        }

        this.list.layout();
        boolean mouse = this.screen.mc.inputType != InputType.CONTROLLER;
        this.list.render(mouse ? mx : -1, mouse ? my : -1, true);
        this.list.renderScrollBar(this.screen);
    }

    static List<String> wrap(FontRenderer font, String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        if (text == null) {
            return lines;
        } else {
            for (String paragraph : text.split("\n")) {
                StringBuilder line = new StringBuilder();

                for (String word : paragraph.split(" ")) {
                    String candidate = line.length() == 0 ? word : line + " " + word;
                    if (line.length() > 0 && font.stringWidth(candidate) > maxWidth) {
                        lines.add(line.toString());
                        line = new StringBuilder(word);
                    } else {
                        line = new StringBuilder(candidate);
                    }
                }

                lines.add(line.toString());
            }

            return lines;
        }
    }
}
