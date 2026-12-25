package useless.legacyui.gui.console;

import net.minecraft.client.gui.ButtonElement;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.ScrolledSelectionList;
import net.minecraft.client.gui.TextFieldElement;
import net.minecraft.client.gui.container.ScreenContainerAbstract;
import net.minecraft.client.gui.options.ScreenOptions;
import net.minecraft.client.input.controller.ControllerInput;

import org.lwjgl.input.Keyboard;

import useless.legacyui.LegacySounds;
import useless.legacyui.mixins.console.ScrolledSelectionListAccessor;
import useless.legacyui.settings.LegacySettings;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ConsoleNavigator {
    private static final int REPEAT_INITIAL_DELAY = 350;
    private static final int REPEAT_DELAY = 120;
    private static final float STICK_THRESHOLD = 0.5F;
    private static final Set<String> EXCLUDED_SCREENS =
            new HashSet<>(
                    Arrays.asList(
                            "ScreenChat",
                            "ScreenSleepMP",
                            "ScreenSleepSP",
                            "ScreenKeyboard",
                            "ScreenGuidebook",
                            "ScreenModelViewer",
                            "ScreenHudEditor",
                            "ScreenPhotoMode",
                            "ScreenSignEditor",
                            "ScreenLabelEditor",
                            "ScreenNBTEditor",
                            "ScreenConsole",
                            "ScreenTextureViewer",
                            "ScreenSoundTest",
                            "ScreenFontTest",
                            "ScreenAchievements",
                            "ScreenStats",
                            "ScreenCredits",
                            "ScreenPaintingPicker",
                            "ScreenMobPicker",
                            "ScreenWandMobPicker",
                            "ScreenControllerSetup",
                            "ScreenDownloadTerrain",
                            "ScreenBlank",
                            "ScreenWorldSettings",
                            "PopupScreen",
                            "ScreenSelectServer",
                            "ScreenPaged"));
    private static final Map<Class<?>, List<Field>> FIELD_CACHE = new HashMap<>();
    private static boolean cursorLocked = false;
    private static final int ACTIVATE_COOLDOWN = 250;
    private static long lastActivateTime = 0L;
    private final Screen screen;
    private final int[] heldDirection = new int[2];
    private final long[] nextRepeatTime = new long[2];
    private boolean active = false;
    private boolean aPressedHere = false;
    private Object focusedRef = null;
    private int focusedButtonId = Integer.MIN_VALUE;
    private String focusedButtonText = null;

    public ConsoleNavigator(Screen screen) {
        this.screen = screen;
    }

    public static boolean tryActivate() {
        long now = System.currentTimeMillis();
        if (now - lastActivateTime < 250L) {
            return false;
        } else {
            lastActivateTime = now;
            return true;
        }
    }

    public static void lockCursor(ControllerInput controller) {
        controller.lockCursor = true;
        cursorLocked = true;
    }

    public static void releaseCursor(ControllerInput controller) {
        if (cursorLocked && controller != null) {
            controller.lockCursor = false;
        }

        cursorLocked = false;
    }

    public boolean isActive() {
        return this.active;
    }

    public static boolean isEligible(Screen screen) {
        if (!(Boolean) LegacySettings.ENABLE_CONSOLE_MENUS.value) {
            return false;
        } else if (!(screen instanceof ScreenContainerAbstract)
                && !(screen instanceof ScreenOptions)
                && !(screen instanceof ISelfNavigatingScreen)) {
            Class<?> clazz = screen.getClass();
            return clazz.getName().startsWith("net.minecraft.client.gui.")
                    && !EXCLUDED_SCREENS.contains(clazz.getSimpleName());
        } else {
            return false;
        }
    }

    public boolean handle(ControllerInput controller) {
        this.active = false;
        List<ConsoleNavigator.Target> targets =
                isEligible(this.screen) ? this.collectTargets() : null;
        if (targets != null && !targets.isEmpty()) {
            this.active = true;
            controller.lockCursor = true;
            cursorLocked = true;
            ConsoleNavigator.Target focused = this.findFocused(targets);
            if (focused == null) {
                focused = targets.get(0);
                if (focused.list != null) {
                    this.enterList(focused.list, 1);
                }

                this.setFocus(focused);
            }

            int vertical =
                    this.repeat(
                            0,
                            axisDirection(
                                    controller.digitalPad.up.isPressed(),
                                    controller.digitalPad.down.isPressed(),
                                    controller.joyLeft.getY()));
            int horizontal =
                    this.repeat(
                            1,
                            axisDirection(
                                    controller.digitalPad.left.isPressed(),
                                    controller.digitalPad.right.isPressed(),
                                    controller.joyLeft.getX()));
            if (vertical != 0 || horizontal != 0) {
                ConsoleNavigator.Target next = this.move(targets, focused, horizontal, vertical);
                if (next != focused && next != null) {
                    if (next.list != null) {
                        this.enterList(next.list, vertical);
                    }

                    focused = next;
                    this.setFocus(next);
                    LegacySounds.focus(true);
                }
            }

            if (focused.list != null) {
                controller.cursorX = 0.0;
                controller.cursorY = 0.0;
            } else {
                controller.cursorX = (double) focused.centerX();
                controller.cursorY = (double) focused.centerY();
            }

            if (controller.buttonA.pressedThisFrame()) {
                this.aPressedHere = true;
            }

            if (this.aPressedHere && controller.buttonA.releasedThisFrame()) {
                this.aPressedHere = false;
                if (tryActivate()) {
                    if (focused.list != null) {
                        ScrolledSelectionListAccessor list =
                                (ScrolledSelectionListAccessor) focused.list;
                        int selected = selectedIndex(list);
                        if (selected >= 0) {
                            LegacySounds.press(true);
                            list.legacyui$selectItem(selected, true);
                        }
                    } else {
                        this.screen.mouseClicked(focused.centerX(), focused.centerY(), 0);
                        this.screen.mouseReleased(focused.centerX(), focused.centerY(), 0);
                    }
                }
            } else if (!controller.buttonA.isPressed()) {
                this.aPressedHere = false;
            }

            if (controller.buttonB.pressedThisFrame()) {
                LegacySounds.back(true);
                this.screen.keyPressed('\u0000', Keyboard.KEY_BACK, -1, -1);
            }

            if (controller.buttonStart.pressedThisFrame()) {
                this.screen.keyPressed('\u0000', Keyboard.KEY_ESCAPE, -1, -1);
            }

            return true;
        } else {
            if (cursorLocked) {
                controller.lockCursor = false;
                cursorLocked = false;
            }

            return false;
        }
    }

    private void setFocus(ConsoleNavigator.Target target) {
        this.focusedRef = target.ref();
        this.focusedButtonId = target.button != null ? target.button.id : Integer.MIN_VALUE;
        this.focusedButtonText = target.button != null ? target.button.displayString : null;
    }

    private ConsoleNavigator.Target findFocused(List<ConsoleNavigator.Target> targets) {
        for (ConsoleNavigator.Target target : targets) {
            if (target.ref() == this.focusedRef) {
                return target;
            }
        }

        if (this.focusedButtonId != Integer.MIN_VALUE) {
            for (ConsoleNavigator.Target targetx : targets) {
                if (targetx.button != null
                        && targetx.button.id == this.focusedButtonId
                        && (this.focusedButtonText == null
                                || this.focusedButtonText.equals(targetx.button.displayString))) {
                    return targetx;
                }
            }
        }

        return null;
    }

    private List<ConsoleNavigator.Target> collectTargets() {
        List<ConsoleNavigator.Target> targets = new ArrayList<>();

        for (Field field : navigationFields(this.screen.getClass())) {
            try {
                Object value = field.get(this.screen);
                if (value instanceof ScrolledSelectionList) {
                    ScrolledSelectionListAccessor list = (ScrolledSelectionListAccessor) value;
                    if (list.legacyui$getItemCount() > 0) {
                        int x0 = list.legacyui$getX0();
                        int y0 = list.legacyui$getY0();
                        targets.add(
                                new ConsoleNavigator.Target(
                                        x0,
                                        y0,
                                        list.legacyui$getX1() - x0,
                                        list.legacyui$getY1() - y0,
                                        null,
                                        null,
                                        (ScrolledSelectionList) value));
                    }
                } else if (value instanceof TextFieldElement textField && textField.isEnabled) {
                    targets.add(
                            new ConsoleNavigator.Target(
                                    textField.xPosition,
                                    textField.yPosition,
                                    textField.width,
                                    textField.height,
                                    null,
                                    textField,
                                    null));
                }
            } catch (IllegalAccessException var8) {
            }
        }

        for (ButtonElement button : this.screen.buttons) {
            if (button.visible && button.enabled && button.width > 0 && button.height > 0) {
                targets.add(
                        new ConsoleNavigator.Target(
                                button.xPosition,
                                button.yPosition,
                                button.width,
                                button.height,
                                button,
                                null,
                                null));
            }
        }

        targets.sort((a, b) -> a.y != b.y ? Integer.compare(a.y, b.y) : Integer.compare(a.x, b.x));
        return targets;
    }

    private static List<Field> navigationFields(Class<?> screenClass) {
        return FIELD_CACHE.computeIfAbsent(
                screenClass,
                clazz -> {
                    List<Field> fields = new ArrayList<>();

                    for (Class<?> c = (Class<?>) clazz;
                            c != null && c != Screen.class;
                            c = c.getSuperclass()) {
                        for (Field field : c.getDeclaredFields()) {
                            if (TextFieldElement.class.isAssignableFrom(field.getType())
                                    || ScrolledSelectionList.class.isAssignableFrom(
                                            field.getType())) {
                                try {
                                    field.setAccessible(true);
                                    fields.add(field);
                                } catch (RuntimeException var8) {
                                }
                            }
                        }
                    }

                    return fields;
                });
    }

    private ConsoleNavigator.Target move(
            List<ConsoleNavigator.Target> targets, ConsoleNavigator.Target from, int dx, int dy) {
        if (from.list != null && dy != 0) {
            ScrolledSelectionListAccessor list = (ScrolledSelectionListAccessor) from.list;
            int selected = selectedIndex(list);
            int next = selected + dy;
            if (selected >= 0 && next >= 0 && next < list.legacyui$getItemCount()) {
                list.legacyui$selectItem(next, false);
                scrollIntoView(list, next);
                LegacySounds.focus(true);
                return from;
            }
        }

        if (dy != 0) {
            ConsoleNavigator.Target inColumn = nearestInColumn(targets, from, dy);
            if (inColumn != null) {
                return inColumn;
            }

            ConsoleNavigator.Target wrapped = farthestInColumn(targets, from, -dy);
            if (wrapped != null) {
                return wrapped;
            }
        }

        ConsoleNavigator.Target best = null;
        long bestScore = Long.MAX_VALUE;

        for (ConsoleNavigator.Target target : targets) {
            if (target != from) {
                int gap;
                int offset;
                if (dy > 0) {
                    gap = target.y - (from.y + from.h);
                    offset = axisOffset(target.x, target.w, from.x, from.w);
                } else if (dy < 0) {
                    gap = from.y - (target.y + target.h);
                    offset = axisOffset(target.x, target.w, from.x, from.w);
                } else if (dx > 0) {
                    gap = target.x - (from.x + from.w);
                    offset = axisOffset(target.y, target.h, from.y, from.h);
                } else {
                    gap = from.x - (target.x + target.w);
                    offset = axisOffset(target.y, target.h, from.y, from.h);
                }

                if (gap >= -2) {
                    long score = (long) Math.max(0, gap) + 3L * (long) offset;
                    if (score < bestScore) {
                        bestScore = score;
                        best = target;
                    }
                }
            }
        }

        return best;
    }

    private static boolean sameColumn(ConsoleNavigator.Target a, ConsoleNavigator.Target b) {
        return axisOffset(a.x, a.w, b.x, b.w) == 0;
    }

    private static ConsoleNavigator.Target nearestInColumn(
            List<ConsoleNavigator.Target> targets, ConsoleNavigator.Target from, int dy) {
        ConsoleNavigator.Target best = null;
        int bestGap = Integer.MAX_VALUE;

        for (ConsoleNavigator.Target target : targets) {
            if (target != from && sameColumn(target, from)) {
                int gap = dy > 0 ? target.y - (from.y + from.h) : from.y - (target.y + target.h);
                if (gap >= -2 && gap < bestGap) {
                    bestGap = gap;
                    best = target;
                }
            }
        }

        return best;
    }

    private static ConsoleNavigator.Target farthestInColumn(
            List<ConsoleNavigator.Target> targets, ConsoleNavigator.Target from, int dy) {
        ConsoleNavigator.Target best = null;

        for (ConsoleNavigator.Target target : targets) {
            if (target != from
                    && sameColumn(target, from)
                    && (best == null || (dy > 0 ? target.y > best.y : target.y < best.y))) {
                best = target;
            }
        }

        return best;
    }

    private static int axisOffset(int start, int size, int otherStart, int otherSize) {
        if (start + size < otherStart) {
            return otherStart - (start + size);
        } else {
            return otherStart + otherSize < start ? start - (otherStart + otherSize) : 0;
        }
    }

    private void enterList(ScrolledSelectionList scrolledList, int direction) {
        ScrolledSelectionListAccessor list = (ScrolledSelectionListAccessor) scrolledList;
        int selected = selectedIndex(list);
        if (selected < 0) {
            selected = direction < 0 ? list.legacyui$getItemCount() - 1 : 0;
            list.legacyui$selectItem(selected, false);
        }

        scrollIntoView(list, selected);
    }

    private static int selectedIndex(ScrolledSelectionListAccessor list) {
        int count = list.legacyui$getItemCount();

        for (int i = 0; i < count; i++) {
            if (list.legacyui$isSelectedItem(i)) {
                return i;
            }
        }

        return -1;
    }

    private static void scrollIntoView(ScrolledSelectionListAccessor list, int index) {
        int itemHeight = list.legacyui$getItemHeight();
        int top =
                list.legacyui$getY0()
                        + list.legacyui$getHeaderHeight()
                        + 4
                        + index * itemHeight
                        - (int) list.legacyui$getAmountScrolled();
        int visibleTop = list.legacyui$getY0() + 4;
        int visibleBottom = list.legacyui$getY1() - 4;
        float amount = list.legacyui$getAmountScrolled();
        if (top < visibleTop) {
            amount -= (float) (visibleTop - top);
        } else if (top + itemHeight > visibleBottom) {
            amount += (float) (top + itemHeight - visibleBottom);
        }

        list.legacyui$setAmountScrolled(amount);
        list.legacyui$capYPosition();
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
            this.nextRepeatTime[axis] = now + 120L;
            return direction;
        } else {
            return 0;
        }
    }

    static int axisDirection(boolean negative, boolean positive, float stick) {
        if (negative || stick <= -0.5F) {
            return -1;
        } else {
            return !positive && !(stick >= 0.5F) ? 0 : 1;
        }
    }

    private static final class Target {
        final int x;
        final int y;
        final int w;
        final int h;
        final ButtonElement button;
        final TextFieldElement field;
        final ScrolledSelectionList list;

        Target(
                int x,
                int y,
                int w,
                int h,
                ButtonElement button,
                TextFieldElement field,
                ScrolledSelectionList list) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.button = button;
            this.field = field;
            this.list = list;
        }

        Object ref() {
            return this.button != null
                    ? this.button
                    : (this.field != null ? this.field : this.list);
        }

        int centerX() {
            return this.x + this.w / 2;
        }

        int centerY() {
            return this.y + this.h / 2;
        }
    }
}
