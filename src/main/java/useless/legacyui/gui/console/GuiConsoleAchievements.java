package useless.legacyui.gui.console;

import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.achievements.data.AchievementPage;
import net.minecraft.client.gui.achievements.data.AchievementPage.AchievementEntry;
import net.minecraft.client.gui.achievements.data.AchievementPageRegistry;
import net.minecraft.client.input.InputType;
import net.minecraft.client.input.controller.ControllerInput;
import net.minecraft.client.render.item.model.ItemModelDispatcher;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.State;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.achievement.Achievement;
import net.minecraft.core.achievement.stat.StatsCounter;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.lang.I18n;
import net.minecraft.core.util.helper.LightIndexHelper;

import org.jetbrains.annotations.NotNull;
import org.lwjgl.input.Keyboard;

import useless.legacyui.LegacySounds;
import useless.legacyui.gui.Draw;
import useless.legacyui.gui.elements.options.LegacyOptionEntry;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GuiConsoleAchievements extends GuiConsolePanelScreen {
    private static final int SLOT = 26;
    private static final int SLOT_PITCH = 28;
    private static final int INFO_HEIGHT = 40;
    private static final int REPEAT_INITIAL_DELAY = 350;
    private static final int REPEAT_DELAY = 100;
    private final StatsCounter counter;
    private final List<AchievementPage> pages;
    private final List<Achievement> achievements = new ArrayList<>();
    private int selected = 0;
    private int scrollRow = 0;
    private int lastMouseX = -1;
    private int lastMouseY = -1;
    private final int[] heldDirection = new int[2];
    private final long[] nextRepeatTime = new long[2];

    public GuiConsoleAchievements(Screen parent, StatsCounter counter) {
        super(parent);
        this.counter = counter;
        this.pages = AchievementPageRegistry.getInstance().getPages();
        String[] names = new String[this.pages.size()];

        for (int i = 0; i < names.length; i++) {
            names[i] = this.pages.get(i).getName();
        }

        this.setTabs(names);
        this.loadPage();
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
    protected int getPreferredPanelWidth() {
        return 300;
    }

    @Override
    protected int getFixedListHeight() {
        return 170;
    }

    @Override
    protected void buildEntries(List<LegacyOptionEntry> entries) {}

    @Override
    protected void addPrompts() {
        this.addPrompt(translate("legacyui.prompt.back"), new int[] {1});
        if (this.pages.size() > 1) {
            this.addPrompt(translate("legacyui.prompt.tabselect"), new int[] {9, 10});
        }
    }

    @Override
    protected void onTabChanged() {
        this.loadPage();
    }

    private void loadPage() {
        this.achievements.clear();
        if (!this.pages.isEmpty()) {
            List<AchievementEntry> entries =
                    new ArrayList<>(this.pages.get(this.currentTab).getAchievementEntries());
            entries.sort(
                    Comparator.<AchievementEntry>comparingInt(e -> e.y).thenComparingInt(e -> e.x));

            for (AchievementEntry entry : entries) {
                this.achievements.add(entry.achievement);
            }

            this.selected = 0;
            this.scrollRow = 0;
        }
    }

    private int columns() {
        return Math.max(1, this.list.width / 28);
    }

    private int gridLeft() {
        return this.list.x + (this.list.width - this.columns() * 28) / 2 + 1;
    }

    private int gridTop() {
        return this.list.top + 2;
    }

    private int visibleRows() {
        return Math.max(1, (this.listAreaHeight - 40 - 4) / 28);
    }

    private int totalRows() {
        return (this.achievements.size() + this.columns() - 1) / this.columns();
    }

    private void ensureSelectedVisible() {
        int row = this.selected / this.columns();
        if (row < this.scrollRow) {
            this.scrollRow = row;
        }

        if (row >= this.scrollRow + this.visibleRows()) {
            this.scrollRow = row - this.visibleRows() + 1;
        }

        this.scrollRow =
                Math.max(
                        0,
                        Math.min(
                                this.scrollRow,
                                Math.max(0, this.totalRows() - this.visibleRows())));
    }

    private void moveSelection(int dx, int dy) {
        if (!this.achievements.isEmpty()) {
            int columns = this.columns();
            int next = this.selected;
            if (dx != 0) {
                next = Math.floorMod(this.selected + dx, this.achievements.size());
            } else if (dy != 0) {
                next = this.selected + dy * columns;
                if (next < 0 || next >= this.achievements.size()) {
                    int column = this.selected % columns;
                    if (dy > 0) {
                        next = column;
                    } else {
                        next = (this.totalRows() - 1) * columns + column;
                        if (next >= this.achievements.size()) {
                            next -= columns;
                        }
                    }
                }
            }

            if (next != this.selected && next >= 0 && next < this.achievements.size()) {
                this.selected = next;
                LegacySounds.focus(true);
            }

            this.ensureSelectedVisible();
        }
    }

    private int repeat(int axis, int direction) {
        long now = System.currentTimeMillis();
        if (direction == 0) {
            this.heldDirection[axis] = 0;
            return 0;
        } else if (direction != this.heldDirection[axis]) {
            this.heldDirection[axis] = direction;
            this.nextRepeatTime[axis] = now + 350L;
            return direction;
        } else if (now >= this.nextRepeatTime[axis]) {
            this.nextRepeatTime[axis] = now + 100L;
            return direction;
        } else {
            return 0;
        }
    }

    @Override
    public void guiSpecificControllerInput(@NotNull ControllerInput controller) {
        int vertical =
                this.repeat(
                        0,
                        ConsoleNavigator.axisDirection(
                                controller.digitalPad.up.isPressed(),
                                controller.digitalPad.down.isPressed(),
                                controller.joyLeft.getY()));
        int horizontal =
                this.repeat(
                        1,
                        ConsoleNavigator.axisDirection(
                                controller.digitalPad.left.isPressed(),
                                controller.digitalPad.right.isPressed(),
                                controller.joyLeft.getX()));
        if (vertical != 0) {
            this.moveSelection(0, vertical);
        }

        if (horizontal != 0) {
            this.moveSelection(horizontal, 0);
        }

        super.guiSpecificControllerInput(controller);
    }

    @Override
    public void keyPressed(char eventCharacter, int eventKey, int mx, int my) {
        boolean shifted =
                Keyboard.isKeyDown(Keyboard.KEY_LSHIFT) || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT);
        if (eventKey == Keyboard.KEY_UP) {
            this.moveSelection(0, -1);
        } else if (eventKey == Keyboard.KEY_DOWN) {
            this.moveSelection(0, 1);
        } else if (eventKey == Keyboard.KEY_LEFT && !shifted) {
            this.moveSelection(-1, 0);
        } else if (eventKey == Keyboard.KEY_RIGHT && !shifted) {
            this.moveSelection(1, 0);
        } else {
            super.keyPressed(eventCharacter, eventKey, mx, my);
        }
    }

    @Override
    protected void onMouseWheel(int rows) {
        this.scrollRow =
                Math.max(
                        0,
                        Math.min(
                                this.scrollRow + rows,
                                Math.max(0, this.totalRows() - this.visibleRows())));
    }

    private boolean isSecretUndiscovered(Achievement achievement) {
        return achievement.getType().hidden() && !this.counter.isUnlocked(achievement);
    }

    private int unlockedCount() {
        int count = 0;

        for (Achievement achievement : this.achievements) {
            if (this.counter.isUnlocked(achievement)) {
                count++;
            }
        }

        return count;
    }

    @Override
    protected void renderPanelExtras(int mx, int my) {
        int columns = this.columns();
        int left = this.gridLeft();
        int top = this.gridTop();
        boolean mouse =
                this.mc.inputType != InputType.CONTROLLER
                        && (mx != this.lastMouseX || my != this.lastMouseY);
        this.lastMouseX = mx;
        this.lastMouseY = my;
        int first = this.scrollRow * columns;
        int last = Math.min(this.achievements.size(), first + this.visibleRows() * columns);

        for (int i = first; i < last; i++) {
            int slotX = left + i % columns * 28;
            int slotY = top + (i / columns - this.scrollRow) * 28;
            if (mouse
                    && mx >= slotX
                    && mx < slotX + 26
                    && my >= slotY
                    && my < slotY + 26
                    && i != this.selected) {
                this.selected = i;
            }

            this.drawAchievement(this.achievements.get(i), slotX, slotY, i == this.selected);
        }

        GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        if (this.scrollRow > 0) {
            this.drawStringCenteredShadow(
                    this.fontRenderer, "▲", this.list.x + this.list.width - 6, top, 16777215);
        }

        if (this.scrollRow + this.visibleRows() < this.totalRows()) {
            this.drawStringCenteredShadow(
                    this.fontRenderer,
                    "▼",
                    this.list.x + this.list.width - 6,
                    top + this.visibleRows() * 28 - 10,
                    16777215);
        }

        this.drawInfo();
    }

    private void drawAchievement(Achievement achievement, int x, int y, boolean focused) {
        boolean unlocked = this.counter.isUnlocked(achievement);
        boolean secret = this.isSecretUndiscovered(achievement);
        boolean available = !secret && this.counter.canUnlock(achievement);
        float brightness = unlocked ? 1.0F : (available ? 0.7F : 0.3F);
        GLRenderer.enableState(State.BLEND);
        GLRenderer.setColor4f(brightness, brightness, brightness, 1.0F);
        this.drawGuiIcon(x, y, 26, 26, TextureRegistry.getTexture(achievement.getType().texture()));
        if (!secret) {
            float iconBrightness = unlocked ? 1.0F : (available ? 0.7F : 0.15F);
            GLRenderer.setColor4f(iconBrightness, iconBrightness, iconBrightness, 1.0F);
            this.drawItem(achievement.iconStack, x + 5, y + 5);
        } else {
            GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.drawStringCenteredShadow(this.fontRenderer, "?", x + 13, y + 9, 8421504);
        }

        GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        if (unlocked) {
            LegacyOptionEntry.bindTexture();
            Draw.drawTexturedStretched(
                    this,
                    (double) (x + 26 - 11),
                    (double) (y + 26 - 11),
                    10.0,
                    10.0,
                    80.0,
                    0.0,
                    12.0,
                    12.0,
                    0.00390625);
        }

        if (focused) {
            LegacyOptionEntry.bindTexture();
            Draw.drawNineSlice(this, x - 2, y - 2, 30, 30, 96, 0, 16, 16, 2, 0.00390625);
        }
    }

    private void drawItem(ItemStack stack, int x, int y) {
        GLRenderer.pushFrame();
        GLRenderer.globalSetLightEnabled(true);
        GLRenderer.enableState(State.CULL_FACE);
        GLRenderer.modelM4f().translate((float) x, (float) y, 0.0F);
        ItemModelDispatcher.getInstance()
                .getDispatch(stack)
                .renderGui(
                        GLRenderer.getTessellator(),
                        (Entity) null,
                        stack,
                        0,
                        0,
                        LightIndexHelper.lightIndex2i(15, 15),
                        1.0F);
        GLRenderer.globalSetLightEnabled(false);
        GLRenderer.popFrame();
    }

    private void drawInfo() {
        int boxX = this.list.x;
        int boxW = this.list.width;
        int boxY = this.list.top + this.listAreaHeight - 40;
        this.drawRect(boxX, boxY, boxX + boxW, boxY + 40, 1610612736);
        String progress = this.unlockedCount() + "/" + this.achievements.size();
        this.drawStringShadow(
                this.fontRenderer,
                progress,
                boxX + boxW - 4 - this.fontRenderer.stringWidth(progress),
                boxY + 3,
                16777215);
        if (!this.achievements.isEmpty() && this.selected < this.achievements.size()) {
            Achievement achievement = this.achievements.get(this.selected);
            I18n i18n = I18n.getInstance();
            int textWidth = boxW - 12 - this.fontRenderer.stringWidth(progress);
            String name;
            String description;
            String state;
            int nameColor;
            int stateColor;
            if (this.isSecretUndiscovered(achievement)) {
                name = i18n.translateKey("gui.achievements.label.secret");
                description = i18n.translateKey("gui.achievements.label.secret.desc");
                state = "";
                nameColor = achievement.getType().colorNameLocked();
                stateColor = 0;
            } else {
                boolean unlocked = this.counter.isUnlocked(achievement);
                boolean available = this.counter.canUnlock(achievement);
                name = achievement.getStatName();
                description = achievement.getDescription();
                nameColor =
                        available
                                ? achievement.getType().colorName()
                                : achievement.getType().colorNameLocked();
                if (unlocked) {
                    state = i18n.translateKey("gui.achievements.label.taken");
                    stateColor = 5635925;
                } else if (!available && achievement.parent != null) {
                    state =
                            i18n.translateKeyAndFormat(
                                    "gui.achievements.label.requires",
                                    new Object[] {achievement.parent.getStatName()});
                    stateColor = 16744576;
                } else {
                    state = translate("legacyui.menu.achievement_open");
                    stateColor = 12632256;
                }
            }

            this.drawStringShadow(
                    this.fontRenderer, name, boxX + 4, boxY + 3, nameColor | 0xFF000000);
            List<String> lines = this.wrap(description, textWidth);
            int lineY = boxY + 14;

            for (int i = 0; i < Math.min(2, lines.size()); i++) {
                this.drawStringShadow(this.fontRenderer, lines.get(i), boxX + 4, lineY, 14737632);
                lineY += 9;
            }

            if (!state.isEmpty()) {
                this.drawStringShadow(
                        this.fontRenderer,
                        state,
                        boxX + boxW - 4 - this.fontRenderer.stringWidth(state),
                        boxY + 40 - 11,
                        stateColor);
            }
        }
    }
}
