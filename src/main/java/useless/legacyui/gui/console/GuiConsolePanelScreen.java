package useless.legacyui.gui.console;

import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.keyboard.ScreenKeyboard;
import net.minecraft.client.input.InputType;
import net.minecraft.client.input.controller.ControllerInput;
import net.minecraft.client.input.glfw.GlfwGamepad;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.core.lang.I18n;

import org.jetbrains.annotations.NotNull;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import useless.legacyui.LegacySounds;
import useless.legacyui.gui.Draw;
import useless.legacyui.gui.elements.GuiButtonPrompt;
import useless.legacyui.gui.elements.options.LegacyButtonEntry;
import useless.legacyui.gui.elements.options.LegacyKeyBindingEntry;
import useless.legacyui.gui.elements.options.LegacyOptionEntry;
import useless.legacyui.gui.elements.options.LegacyTextFieldEntry;
import useless.legacyui.input.ControllerMapping;
import useless.legacyui.settings.LegacySettings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public abstract class GuiConsolePanelScreen extends Screen implements ISelfNavigatingScreen {
    protected static final double TEX_SCALE = 0.00390625;
    private static final int PANEL_CORNER = 6;
    private static final int TITLE_HEIGHT = 22;
    private static final int SIDE_PADDING = 12;
    private static final int TOP_PADDING = 10;
    private static final int BOTTOM_PADDING = 8;
    private static final int TAB_HEIGHT = 24;
    private static final int SELECTED_TAB_HEIGHT = 30;
    private static final int TOP_MARGIN = 8;
    private static final int RECESS_PADDING = 4;
    private static final int REPEAT_INITIAL_DELAY = 350;
    private static final int REPEAT_DELAY = 100;
    private static final int DIALOG_MIN_WIDTH = 200;
    private static final int STANDARD_PANEL_HEIGHT = 196;
    protected final ConsoleEntryList list = new ConsoleEntryList();
    protected final List<GuiButtonPrompt> prompts = new ArrayList<>();
    private final List<String> tabs = new ArrayList<>();
    protected int currentTab = 0;
    protected int panelX;
    protected int panelY;
    protected int panelWidth;
    protected int panelHeight;
    protected int listAreaHeight;
    private GuiConsolePanelScreen.Dialog dialog = null;
    private boolean aPressedHere = false;
    private LegacyKeyBindingEntry waitingKeyEntry = null;
    private final boolean[] physicalDown = new boolean[ControllerMapping.Physical.values().length];
    private LegacyOptionEntry draggedEntry = null;
    private boolean draggingScrollBar = false;
    private int lastMouseX = -1;
    private int lastMouseY = -1;
    private final int[] heldDirection = new int[3];
    private final long[] nextRepeatTime = new long[3];

    protected GuiConsolePanelScreen(Screen parent) {
        super(parent);
    }

    protected abstract String getTitle();

    protected abstract void buildEntries(List<LegacyOptionEntry> var1);

    protected int getPreferredPanelWidth() {
        return 320;
    }

    protected int getRowPitch() {
        return 22;
    }

    protected boolean useRecessedList() {
        return false;
    }

    protected int getFixedListHeight() {
        return 0;
    }

    protected boolean centerOnScreen() {
        return false;
    }

    protected int getMaxRows() {
        return Integer.MAX_VALUE;
    }

    protected int getFooterHeight() {
        return 0;
    }

    protected boolean useFullHeight() {
        return !this.tabs.isEmpty();
    }

    protected void setTabs(String... labels) {
        this.tabs.clear();
        this.tabs.addAll(Arrays.asList(labels));
    }

    protected boolean isTabEnabled(int tab) {
        return true;
    }

    protected void onTabChanged() {}

    protected void addPrompts() {
        this.addPrompt(translate("legacyui.prompt.select"), 0);
        this.addPrompt(translate("legacyui.prompt.back"), 1);
        if (!this.tabs.isEmpty()) {
            this.addPrompt(translate("legacyui.prompt.tabselect"), 9, 10);
        }
    }

    protected boolean onButtonX(LegacyOptionEntry focused) {
        return focused != null && focused.secondaryAction();
    }

    protected boolean onButtonY(LegacyOptionEntry focused) {
        return false;
    }

    protected void goBack() {
        LegacySounds.back(true);
        this.mc.displayScreen(this.getParentScreen());
    }

    protected static String translate(String key) {
        return I18n.getInstance().translateKey(key);
    }

    protected void addPrompt(String text, int... buttons) {
        int x =
                this.prompts.isEmpty()
                        ? 50
                        : this.prompts.get(this.prompts.size() - 1).xPosition
                                + this.prompts.get(this.prompts.size() - 1).width
                                + 3;
        this.prompts.add(
                new GuiButtonPrompt(
                        100 + this.prompts.size(), x, this.height - 30, 3, text, buttons));
    }

    protected void refreshEntries() {
        List<LegacyOptionEntry> entries = new ArrayList<>();
        this.buildEntries(entries);
        this.list.setEntries(entries);
        this.layoutPanel();
    }

    protected void selectTab(int tab, boolean playSound) {
        if (!this.tabs.isEmpty()) {
            int newTab = Math.floorMod(tab, this.tabs.size());

            for (int i = 0; i < this.tabs.size() && !this.isTabEnabled(newTab); i++) {
                newTab = Math.floorMod(newTab + (tab < this.currentTab ? -1 : 1), this.tabs.size());
            }

            if (this.isTabEnabled(newTab) && newTab != this.currentTab) {
                if (playSound) {
                    LegacySounds.focus(true);
                }

                this.currentTab = newTab;
                this.list.focusedIndex = -1;
                this.list.scrollRow = 0;
                this.onTabChanged();
                this.refreshEntries();
            }
        }
    }

    protected void openDialog(String title, List<String> lines, List<LegacyOptionEntry> entries) {
        this.dialog = new GuiConsolePanelScreen.Dialog(title, lines, entries);
        this.layoutDialog();
    }

    protected void closeDialog() {
        if (this.dialog != null) {
            LegacyOptionEntry focused = this.dialog.list.focused();
            if (focused != null) {
                focused.onFocusLost();
            }
        }

        this.dialog = null;
    }

    protected boolean hasDialog() {
        return this.dialog != null;
    }

    protected void openConfirm(String message, String yesLabel, Runnable onYes) {
        List<LegacyOptionEntry> entries = new ArrayList<>();
        entries.add(
                new LegacyButtonEntry(
                        yesLabel,
                        () -> {
                            this.closeDialog();
                            onYes.run();
                        }));
        entries.add(
                new LegacyButtonEntry(translate("legacyui.options.reset.no"), this::closeDialog));
        this.openDialog(null, this.wrap(message, 280), entries);
        this.dialog.list.setFocus(1);
    }

    protected List<String> wrap(String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        if (text == null) {
            return lines;
        } else {
            for (String paragraph : text.split("\n")) {
                StringBuilder line = new StringBuilder();

                for (String word : paragraph.split(" ")) {
                    String candidate = line.length() == 0 ? word : line + " " + word;
                    if (line.length() > 0 && this.fontRenderer.stringWidth(candidate) > maxWidth) {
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

    private void layoutDialog() {
        if (this.dialog != null) {
            int contentWidth = 200;
            if (this.dialog.title != null) {
                contentWidth =
                        Math.max(contentWidth, this.fontRenderer.stringWidth(this.dialog.title));
            }

            for (String line : this.dialog.lines) {
                contentWidth = Math.max(contentWidth, this.fontRenderer.stringWidth(line));
            }

            this.dialog.width = Math.min(this.width - 16, contentWidth + 24 + 8 + 4);
            int textHeight =
                    (this.dialog.title != null ? 14 : 0) + this.dialog.lines.size() * 10 + 6;
            int rowPitch = 22;
            int maxRows = Math.max(1, (this.height - 40 - textHeight - 20) / 22);
            int rows = Math.min(this.dialog.list.entries.size(), maxRows);
            this.dialog.height = 10 + textHeight + rows * 22 + 8;
            this.dialog.x = (this.width - this.dialog.width) / 2;
            this.dialog.y = (this.height - this.dialog.height) / 2;
            this.dialog.list.setBounds(
                    this.dialog.x + 12,
                    this.dialog.y + 10 + textHeight,
                    this.dialog.width - 24,
                    rows,
                    22);
        }
    }

    private ConsoleEntryList activeList() {
        return this.dialog != null ? this.dialog.list : this.list;
    }

    public void init() {
        super.init();
        Keyboard.enableRepeatEvents(true);
        this.prompts.clear();
        this.addPrompts();
        tickFields(this.list);
        List<LegacyOptionEntry> entries = new ArrayList<>();
        this.buildEntries(entries);
        this.list.setEntries(entries);
        this.layoutPanel();
        this.layoutDialog();
    }

    private void layoutPanel() {
        this.panelWidth = Math.min(this.getPreferredPanelWidth(), this.width - 16);
        int tabSpace = this.tabs.isEmpty() ? 0 : 24;
        int titleSpace = this.getTitle() != null ? 22 : 10;
        int recess = this.useRecessedList() ? 4 : 0;
        int extra = 2 * recess + this.getFooterHeight();
        int available = this.height - 34 - 8 - tabSpace - titleSpace - 8 - extra;
        int pitch = this.getRowPitch();
        int fixedHeight = Math.min(this.getFixedListHeight(), available);
        int cappedHeight = Math.min(available, 196 - titleSpace - 8 - extra);
        int maxRows =
                Math.max(
                        1,
                        Math.min(
                                this.getMaxRows(),
                                (fixedHeight > 0 ? fixedHeight : cappedHeight) / pitch));
        int rows =
                !this.useFullHeight() && fixedHeight <= 0
                        ? Math.max(1, Math.min(this.list.entries.size(), maxRows))
                        : maxRows;
        this.listAreaHeight = fixedHeight > 0 ? fixedHeight : rows * pitch;
        int listSpace =
                fixedHeight > 0 || !this.useFullHeight() && this.list.entries.size() <= rows
                        ? this.listAreaHeight
                        : cappedHeight;
        int listOffset = (listSpace - this.listAreaHeight) / 2;
        this.panelHeight = titleSpace + listSpace + 8 + extra;
        this.panelX = (this.width - this.panelWidth) / 2;
        if (this.centerOnScreen()) {
            this.panelY = Math.max(8 + tabSpace, (this.height - this.panelHeight) / 2);
        } else {
            this.panelY =
                    Math.max(
                            8 + tabSpace,
                            tabSpace + (this.height - 34 - tabSpace - this.panelHeight) / 2);
        }

        this.list.setBounds(
                this.panelX + 12 + recess,
                this.panelY + titleSpace + recess + listOffset,
                this.panelWidth - 24 - 2 * recess,
                rows,
                pitch);
        this.list.ensureFocusedVisible();
    }

    public void removed() {
        super.removed();
        Keyboard.enableRepeatEvents(false);
        LegacyOptionEntry focused = this.list.focused();
        if (focused != null) {
            focused.onFocusLost();
        }
    }

    public void tick() {
        super.tick();
        tickFields(this.list);
        if (this.dialog != null) {
            tickFields(this.dialog.list);
        }
    }

    private static void tickFields(ConsoleEntryList entries) {
        for (LegacyOptionEntry entry : entries.entries) {
            if (entry instanceof LegacyTextFieldEntry) {
                ((LegacyTextFieldEntry) entry).tick();
            }
        }
    }

    private void activate(ConsoleEntryList target) {
        LegacyOptionEntry entry = target.focused();
        if (entry != null) {
            if (ConsoleNavigator.tryActivate()) {
                if (entry.activate()) {
                    LegacySounds.press(true);
                    if (entry instanceof LegacyKeyBindingEntry) {
                        this.waitingKeyEntry = (LegacyKeyBindingEntry) entry;
                    }
                }
            }
        }
    }

    private void adjust(ConsoleEntryList target, int direction) {
        LegacyOptionEntry entry = target.focused();
        if (entry != null && entry.adjust(direction)) {
            LegacySounds.scroll(true);
        }
    }

    private void move(ConsoleEntryList target, int direction) {
        if (target.moveFocus(direction)) {
            LegacySounds.focus(true);
        }
    }

    private void back() {
        if (this.dialog != null) {
            LegacySounds.back(true);
            this.closeDialog();
        } else {
            this.goBack();
        }
    }

    private void cancelKeyWait() {
        ControllerMapping.setCapturing(false);
        if (this.waitingKeyEntry != null) {
            this.waitingKeyEntry.waitingForKey = false;
            this.waitingKeyEntry = null;
        }
    }

    private LegacyTextFieldEntry editingField() {
        LegacyOptionEntry focused = this.activeList().focused();
        return focused instanceof LegacyTextFieldEntry
                        && ((LegacyTextFieldEntry) focused).isEditing()
                ? (LegacyTextFieldEntry) focused
                : null;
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

    public void guiSpecificControllerInput(@NotNull ControllerInput controller) {
        ConsoleNavigator.lockCursor(controller);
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
        int scroll =
                this.repeat(
                        2,
                        ConsoleNavigator.axisDirection(false, false, controller.joyRight.getY()));
        GlfwGamepad pad = controller.getController();
        ControllerMapping.Physical pressed = null;

        for (ControllerMapping.Physical physical : ControllerMapping.Physical.values()) {
            boolean down = pad != null && physical.read(pad);
            if (down && !this.physicalDown[physical.ordinal()] && pressed == null) {
                pressed = physical;
            }

            this.physicalDown[physical.ordinal()] = down;
        }

        ControllerMapping.setCapturing(this.waitingKeyEntry != null);
        if (this.waitingKeyEntry != null) {
            if (pressed != null) {
                this.waitingKeyEntry.bindController(pressed);
                this.waitingKeyEntry = null;
                ControllerMapping.setCapturing(false);
                LegacySounds.press(true);
                controller.cancelButtonPresses();
            }
        } else {
            ConsoleEntryList target = this.activeList();
            if (vertical != 0) {
                this.move(target, vertical);
            }

            if (horizontal != 0) {
                this.adjust(target, horizontal);
            }

            if (scroll != 0) {
                target.scroll(scroll);
            }

            if (controller.buttonA.pressedThisFrame()) {
                this.aPressedHere = true;
            } else if (this.aPressedHere && controller.buttonA.releasedThisFrame()) {
                this.aPressedHere = false;
                this.activate(target);
            } else if (!controller.buttonA.isPressed()) {
                this.aPressedHere = false;
            }

            if (controller.buttonB.pressedThisFrame()) {
                this.back();
            }

            if (this.dialog == null) {
                if (controller.buttonX.pressedThisFrame() && this.onButtonX(this.list.focused())) {
                    LegacySounds.press(true);
                }

                if (controller.buttonY.pressedThisFrame() && this.onButtonY(this.list.focused())) {
                    LegacySounds.press(true);
                }

                if (controller.buttonStart.pressedThisFrame()) {
                    this.goBack();
                }

                if (controller.buttonRightShoulder.pressedThisFrame()) {
                    this.selectTab(this.currentTab + 1, true);
                }

                if (controller.buttonLeftShoulder.pressedThisFrame()) {
                    this.selectTab(this.currentTab - 1, true);
                }
            }
        }
    }

    public void playControllerButtonSound(@NotNull ControllerInput controller) {}

    public void drawControllerCursor() {}

    private static boolean isKey(int key, int arrowKey, KeyBinding binding) {
        return key == arrowKey || key == binding.getKeyCode();
    }

    public void keyPressed(char eventCharacter, int eventKey, int mx, int my) {
        if (this.waitingKeyEntry != null) {
            if (eventKey == Keyboard.KEY_ESCAPE) {
                this.cancelKeyWait();
            } else if (eventKey == Keyboard.KEY_BACK) {
                this.waitingKeyEntry.unbind();
                this.waitingKeyEntry = null;
            } else if (eventKey != 0) {
                this.waitingKeyEntry.bindKeyboard(eventKey);
                this.waitingKeyEntry = null;
            }
        } else {
            ConsoleEntryList target = this.activeList();
            LegacyTextFieldEntry editing = this.editingField();
            if (editing != null) {
                if (eventKey == Keyboard.KEY_ESCAPE
                        || eventKey == Keyboard.KEY_RETURN
                        || eventKey == Keyboard.KEY_TAB) {
                    editing.setEditing(false);
                } else if (eventKey != Keyboard.KEY_UP && eventKey != Keyboard.KEY_DOWN) {
                    editing.keyTyped(eventCharacter, eventKey);
                } else {
                    editing.setEditing(false);
                    this.move(target, eventKey == Keyboard.KEY_UP ? -1 : 1);
                }
            } else {
                boolean shifted =
                        Keyboard.isKeyDown(Keyboard.KEY_LSHIFT)
                                || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT);
                boolean repeat = Keyboard.isRepeatEvent();
                if (!repeat
                        || eventKey == Keyboard.KEY_UP
                        || eventKey == Keyboard.KEY_DOWN
                        || eventKey == Keyboard.KEY_LEFT
                        || eventKey == Keyboard.KEY_RIGHT) {
                    if (eventKey == Keyboard.KEY_ESCAPE || eventKey == Keyboard.KEY_BACK) {
                        this.back();
                    } else if (isKey(eventKey, Keyboard.KEY_UP, GameSettings.KEY_FORWARD)) {
                        this.move(target, -1);
                    } else if (isKey(eventKey, Keyboard.KEY_DOWN, GameSettings.KEY_BACK)) {
                        this.move(target, 1);
                    } else if (isKey(eventKey, Keyboard.KEY_LEFT, GameSettings.KEY_LEFT)) {
                        if (shifted && this.dialog == null) {
                            this.selectTab(this.currentTab - 1, true);
                        } else {
                            this.adjust(target, -1);
                        }
                    } else if (isKey(eventKey, Keyboard.KEY_RIGHT, GameSettings.KEY_RIGHT)) {
                        if (shifted && this.dialog == null) {
                            this.selectTab(this.currentTab + 1, true);
                        } else {
                            this.adjust(target, 1);
                        }
                    } else if (eventKey == Keyboard.KEY_TAB && this.dialog == null) {
                        this.selectTab(this.currentTab + (shifted ? -1 : 1), true);
                    } else if (eventKey != Keyboard.KEY_RETURN && eventKey != Keyboard.KEY_SPACE) {
                        if (this.dialog != null
                                || eventKey != Keyboard.KEY_X && eventKey != Keyboard.KEY_DELETE) {
                            if (this.dialog == null
                                    && (eventKey == Keyboard.KEY_Y || eventKey == Keyboard.KEY_R)
                                    && this.onButtonY(this.list.focused())) {
                                LegacySounds.press(true);
                            }
                        } else if (this.onButtonX(this.list.focused())) {
                            LegacySounds.press(true);
                        }
                    } else {
                        this.activate(target);
                    }
                }
            }
        }
    }

    public void mouseClicked(int mx, int my, int buttonNum) {
        if (this.waitingKeyEntry != null) {
            this.waitingKeyEntry.bindMouse(buttonNum);
            this.waitingKeyEntry = null;
        } else {
            ConsoleEntryList target = this.activeList();
            if (this.dialog != null || buttonNum != 0 || !this.clickTab(mx, my)) {
                if (buttonNum == 0 && target.isOverScrollBar(mx, my)) {
                    this.draggingScrollBar = true;
                    target.scrollToMouse(my);
                } else {
                    target.layout();
                    LegacyTextFieldEntry editing = this.editingField();

                    for (int i = 0; i < target.entries.size(); i++) {
                        LegacyOptionEntry entry = target.entries.get(i);
                        if (entry.isFocusable() && entry.y >= 0 && entry.isHovered(mx, my)) {
                            target.setFocus(i);
                            if (buttonNum == 1) {
                                if (this.dialog == null && this.onButtonX(entry)) {
                                    LegacySounds.press(true);
                                }

                                return;
                            }

                            if (buttonNum != 0) {
                                return;
                            }

                            if (entry.isDraggable()) {
                                this.draggedEntry = entry;
                            }

                            if (entry.mouseClicked(mx, my)) {
                                LegacySounds.press(true);
                                if (entry instanceof LegacyKeyBindingEntry) {
                                    this.waitingKeyEntry = (LegacyKeyBindingEntry) entry;
                                }
                            }

                            return;
                        }
                    }

                    if (editing != null) {
                        editing.setEditing(false);
                    }
                }
            }
        }
    }

    private boolean clickTab(int mx, int my) {
        if (!this.tabs.isEmpty() && my >= this.panelY - 24 && my < this.panelY) {
            int tabWidth = this.panelWidth / this.tabs.size();
            if (mx >= this.panelX && mx < this.panelX + tabWidth * this.tabs.size()) {
                this.selectTab((mx - this.panelX) / tabWidth, true);
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public void mouseReleased(int mx, int my, int buttonNum) {
        if (this.draggedEntry != null) {
            this.draggedEntry.onFocusLost();
        }

        this.draggedEntry = null;
        this.draggingScrollBar = false;
    }

    private void handleMouse(int mx, int my) {
        ConsoleEntryList target = this.activeList();
        if (this.mc.inputType == InputType.CONTROLLER) {
            Mouse.getDWheel();
        } else {
            int wheel = Mouse.getDWheel();
            if (wheel != 0) {
                if (this.dialog == null) {
                    this.onMouseWheel(-Integer.signum(wheel));
                } else {
                    target.scroll(-Integer.signum(wheel));
                }
            }

            if (this.draggingScrollBar && Mouse.isButtonDown(0)) {
                target.scrollToMouse(my);
            }

            target.layout();
            if (this.draggedEntry != null && Mouse.isButtonDown(0)) {
                this.draggedEntry.mouseDragged(mx, my);
            }

            if ((mx != this.lastMouseX || my != this.lastMouseY)
                    && this.draggedEntry == null
                    && this.waitingKeyEntry == null
                    && this.editingField() == null) {
                for (int i = 0; i < target.entries.size(); i++) {
                    LegacyOptionEntry entry = target.entries.get(i);
                    if (entry.isFocusable() && entry.y >= 0 && entry.isHovered(mx, my)) {
                        target.setFocus(i);
                        break;
                    }
                }
            }

            this.lastMouseX = mx;
            this.lastMouseY = my;
        }
    }

    public void render(int mx, int my, float partialTick) {
        this.handleMouse(mx, my);
        this.list.layout();
        ConsoleScreens.renderMenuBackground(this);
        this.drawTabs(false);
        LegacyOptionEntry.bindTexture();
        Draw.drawNineSlice(
                this,
                this.panelX,
                this.panelY,
                this.panelWidth,
                this.panelHeight,
                0,
                0,
                32,
                32,
                6,
                0.00390625);
        this.drawTabs(true);
        if (this.useRecessedList()) {
            this.drawRecess(
                    this.list.x - 4,
                    this.list.top - 4,
                    this.list.width + 8,
                    this.listAreaHeight + 8);
        }

        String title = this.getTitle();
        if (title != null) {
            this.drawStringCenteredNoShadow(
                    this.fontRenderer,
                    title,
                    this.panelX + this.panelWidth / 2,
                    this.panelY + 8,
                    LegacySettings.guiTextColor());
        }

        this.renderPanelExtras(mx, my);
        boolean interactive = this.dialog == null;
        boolean mouse = this.mc.inputType != InputType.CONTROLLER;
        int hoverX = mouse ? mx : -1;
        int hoverY = mouse ? my : -1;
        this.list.render(interactive ? hoverX : -1, interactive ? hoverY : -1, interactive);
        this.list.renderScrollBar(this);
        if (this.waitingKeyEntry != null) {
            this.drawStringCenteredShadow(
                    this.fontRenderer,
                    translate("legacyui.options.press_key"),
                    this.width / 2,
                    this.panelY + this.panelHeight + 4,
                    16777045);
        }

        if (!(this.mc.currentScreen instanceof ScreenKeyboard)) {
            for (GuiButtonPrompt prompt : this.prompts) {
                prompt.drawPrompt(this.mc, mx, my);
            }
        }

        if (this.dialog != null) {
            this.renderDialog(mx, my);
        }

        GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    protected void onMouseWheel(int rows) {
        this.list.scroll(rows);
    }

    protected void drawRecess(int x, int y, int w, int h) {
        LegacyOptionEntry.bindTexture();
        Draw.drawNineSlice(this, x, y, w, h, 32, 0, 16, 16, 1, 0.00390625);
    }

    protected int listBottom() {
        return this.list.top + this.listAreaHeight + (this.useRecessedList() ? 4 : 0);
    }

    protected void renderPanelExtras(int mx, int my) {}

    private void drawTabs(boolean selected) {
        if (!this.tabs.isEmpty()) {
            int tabWidth = this.panelWidth / this.tabs.size();

            for (int i = 0; i < this.tabs.size(); i++) {
                int x = this.panelX + tabWidth * i;
                boolean isCurrent = i == this.currentTab;
                if (selected == isCurrent) {
                    LegacyOptionEntry.bindTexture();
                    if (isCurrent) {
                        Draw.drawNineSlice(
                                this,
                                x,
                                this.panelY - 24 - 2,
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
                                this,
                                x,
                                this.panelY - 24,
                                tabWidth,
                                24,
                                0,
                                32,
                                35,
                                24,
                                4,
                                0.00390625);
                    }

                    int color = !this.isTabEnabled(i) ? 8421504 : LegacySettings.guiTextColor();
                    this.drawStringCenteredNoShadow(
                            this.fontRenderer,
                            this.tabs.get(i),
                            x + tabWidth / 2,
                            this.panelY - 24 + (isCurrent ? 7 : 9),
                            color);
                }
            }
        }
    }

    private void renderDialog(int mx, int my) {
        this.drawRect(0, 0, this.width, this.height, Integer.MIN_VALUE);
        this.layoutDialog();
        LegacyOptionEntry.bindTexture();
        Draw.drawNineSlice(
                this,
                this.dialog.x,
                this.dialog.y,
                this.dialog.width,
                this.dialog.height,
                0,
                0,
                32,
                32,
                6,
                0.00390625);
        int textY = this.dialog.y + 10;
        if (this.dialog.title != null) {
            this.drawStringCenteredNoShadow(
                    this.fontRenderer,
                    this.dialog.title,
                    this.width / 2,
                    textY,
                    LegacySettings.guiTextColor());
            textY += 14;
        }

        for (String line : this.dialog.lines) {
            this.drawStringCenteredNoShadow(
                    this.fontRenderer, line, this.width / 2, textY, LegacySettings.guiTextColor());
            textY += 10;
        }

        this.dialog.list.layout();
        boolean mouse = this.mc.inputType != InputType.CONTROLLER;
        this.dialog.list.render(mouse ? mx : -1, mouse ? my : -1, true);
        this.dialog.list.renderScrollBar(this);
    }

    protected static final class Dialog {
        final String title;
        final List<String> lines;
        final ConsoleEntryList list = new ConsoleEntryList();
        int x;
        int y;
        int width;
        int height;

        Dialog(String title, List<String> lines, List<LegacyOptionEntry> entries) {
            this.title = title;
            this.lines = lines;
            this.list.setEntries(entries);
        }
    }
}
