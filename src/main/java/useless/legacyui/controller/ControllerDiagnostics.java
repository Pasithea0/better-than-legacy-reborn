package useless.legacyui.controller;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.input.InputHandler;
import net.minecraft.client.input.controller.ControllerInput;
import net.minecraft.client.input.glfw.GlfwGamepad;
import net.minecraft.client.option.GameSettings;

import org.lwjgl.glfw.GLFW;

import useless.legacyui.LegacyUI;

/**
 * Diagnostic plumbing for the "BTA detects my controller but nothing works" reports.
 *
 * <p>Everything in here is best effort: no method is allowed to throw, because these calls sit on
 * the input hot path and a broken diagnostic must never take the game down with it. Every entry
 * point is wrapped in a Throwable catch for that reason.
 *
 * <p>The lines are deliberately greppable. Ask the user for the lines starting with {@code
 * [controller-diag]} and nothing else.
 */
public final class ControllerDiagnostics {
    public static final String PREFIX = "[controller-diag] ";

    /** Only repeat an identical update() failure once per window, the rest are counted. */
    private static final long REPEAT_WINDOW_MS = 5000L;

    private static String lastFailureKey = "";
    private static long lastFailureTime = 0L;
    private static int suppressedFailures = 0;

    private ControllerDiagnostics() {}

    /* ------------------------------------------------------------------ */
    /* Pad description                                                     */
    /* ------------------------------------------------------------------ */

    /** GUID of the pad behind the given controller, or null. Never throws. */
    public static String guidOf(final ControllerInput controller) {
        if (controller == null) {
            return null;
        }
        try {
            final GlfwGamepad gamepad = controller.getController();
            return gamepad == null ? null : gamepad.getGuid();
        } catch (final Throwable t) {
            return null;
        }
    }

    /** One line describing a pad: slot, GUID, name, VID/PID, resolved type, presence. */
    public static String describePad(final ControllerInput controller) {
        if (controller == null) {
            return "pad=<null>";
        }
        try {
            final GlfwGamepad gamepad = controller.getController();
            if (gamepad == null) {
                return "pad=<null gamepad>";
            }
            final int slot = gamepad.getId();
            final StringBuilder sb = new StringBuilder();
            sb.append("slot=").append(slot);
            sb.append(" guid=").append(valueOrUnknown(gamepad.getGuid()));
            sb.append(" name=").append(quote(valueOrUnknown(gamepad.getName())));
            sb.append(
                    String.format(
                            " vid=0x%04x pid=0x%04x",
                            gamepad.getVendorId(), gamepad.getDeviceId()));
            sb.append(" type=").append(controller.getType());
            sb.append(" isPad=").append(isGamepadSlot(slot));
            sb.append(" present=").append(gamepad.isPresent());
            return sb.toString();
        } catch (final Throwable t) {
            return "pad=<unreadable: " + t + ">";
        }
    }

    /** Which of GLFW's joystick slots currently hold a controller BTA knows about. */
    public static String describeSlots() {
        try {
            final ControllerInput[] all = InputHandler.controllers;
            if (all == null) {
                return "slots=<not initialised>";
            }
            final StringBuilder sb = new StringBuilder("slots=[");
            boolean any = false;
            for (int i = 0; i < all.length; i++) {
                if (all[i] == null) {
                    continue;
                }
                if (any) {
                    sb.append(' ');
                }
                sb.append(i).append('=').append(valueOrUnknown(guidOf(all[i])));
                any = true;
            }
            if (!any) {
                sb.append("empty");
            }
            sb.append(']');
            return sb.toString();
        } catch (final Throwable t) {
            return "slots=<unreadable: " + t + ">";
        }
    }

    /** Full input state: what BTA is bound to, what options.txt says, cursor lock flags. */
    public static String describeState() {
        try {
            final Minecraft mc = Minecraft.getMinecraft();
            if (mc == null) {
                return "mc=<null>";
            }
            final ControllerInput controller = mc.controllerInput;
            final Screen screen = mc.currentScreen;
            final StringBuilder sb = new StringBuilder();
            sb.append("inputType=").append(mc.inputType == null ? "null" : mc.inputType.name());
            sb.append(" selectedController=").append(quote(selectedControllerGuid()));
            sb.append(" controllerInput=");
            if (controller == null) {
                sb.append("<null: BTA controller input is OFF>");
            } else {
                sb.append(describePad(controller));
                sb.append(" lockCursor=").append(controller.lockCursor);
                sb.append(" hideCursor=").append(controller.hideCursor);
                sb.append(" cursor=")
                        .append((int) controller.cursorX)
                        .append(',')
                        .append((int) controller.cursorY);
            }
            sb.append(" currentScreen=")
                    .append(screen == null ? "<in-game>" : screen.getClass().getSimpleName());
            sb.append(' ').append(describeSlots());
            return sb.toString();
        } catch (final Throwable t) {
            return "<state unreadable: " + t + ">";
        }
    }

    /** The GUID stored in options.txt as selectedController. */
    public static String selectedControllerGuid() {
        try {
            final String value = GameSettings.SELECTED_CONTROLLER.value;
            return value == null ? "" : value;
        } catch (final Throwable t) {
            return "";
        }
    }

    /* ------------------------------------------------------------------ */
    /* Log points                                                          */
    /* ------------------------------------------------------------------ */

    /** Called whenever BTA constructs a ControllerInput for a pad. */
    public static void logControllerInitialized(final ControllerInput controller) {
        try {
            final String guid = guidOf(controller);
            final String selected = selectedControllerGuid();
            LegacyUI.LOGGER.info(
                    "{}controller initialised: {} selectedController={} selectedMatchesPad={}",
                    PREFIX,
                    describePad(controller),
                    quote(selected),
                    guid != null && guid.equalsIgnoreCase(selected));
        } catch (final Throwable t) {
            logDiagnosticFailure("logControllerInitialized", t);
        }
    }

    /**
     * Called once a world has started, i.e. after BTA has resolved options.txt selectedController
     * against the pads it found.
     */
    public static void logStartup(final ControllerInput bound) {
        try {
            final String selected = selectedControllerGuid();
            final String slots = describeSlots();
            if (bound == null) {
                final ControllerInput[] all = InputHandler.controllers;
                boolean padsExist = false;
                if (all != null) {
                    for (final ControllerInput candidate : all) {
                        if (candidate != null) {
                            padsExist = true;
                            break;
                        }
                    }
                }
                if (padsExist) {
                    LegacyUI.LOGGER.warn(
                            "{}no controller bound at world start (BTA controller input is OFF"
                                + " until a pad reports input). selectedController={} {} - if the"
                                + " game never reacts, send this line.",
                            PREFIX,
                            quote(selected),
                            slots);
                } else {
                    LegacyUI.LOGGER.info(
                            "{}no controller bound at world start, no pads present."
                                    + " selectedController={}",
                            PREFIX,
                            quote(selected));
                }
                return;
            }
            LegacyUI.LOGGER.info(
                    "{}world start: selectedController={} bound={} {}",
                    PREFIX,
                    quote(selected),
                    describePad(bound),
                    slots);
        } catch (final Throwable t) {
            logDiagnosticFailure("logStartup", t);
        }
    }

    /**
     * options.txt names a pad that getController() could not resolve. This is the one case where
     * BTA silently starts with no controller at all.
     */
    public static void logNoControllerMatch(final String wantedGuid, final String ignored) {
        try {
            LegacyUI.LOGGER.warn(
                    "{}options.txt selectedController={} does not match any detected pad {}. "
                            + "BTA will run without controller input until a pad reports input.",
                    PREFIX,
                    quote(wantedGuid),
                    describeSlots());
        } catch (final Throwable t) {
            logDiagnosticFailure("logNoControllerMatch", t);
        }
    }

    /**
     * Logged from the wrapper around ControllerInput.update(), i.e. BEFORE BTA's own catch nulls
     * controllerInput and kills controller input for the rest of the session.
     */
    public static void logUpdateFailure(final ControllerInput controller, final Throwable thrown) {
        try {
            final String key =
                    (thrown == null
                                    ? "null"
                                    : thrown.getClass().getName() + ':' + thrown.getMessage())
                            + '|'
                            + guidOf(controller);
            final long now = System.currentTimeMillis();
            if (key.equals(lastFailureKey) && now - lastFailureTime < REPEAT_WINDOW_MS) {
                suppressedFailures++;
                return;
            }
            final String repeat =
                    suppressedFailures == 0
                            ? ""
                            : " (" + suppressedFailures + " identical failures suppressed)";
            suppressedFailures = 0;
            lastFailureKey = key;
            lastFailureTime = now;
            LegacyUI.LOGGER.error(
                    "{}ControllerInput.update() threw {} - BTA is about to disable controller input"
                            + " for this session.{} state: {}",
                    PREFIX,
                    thrown,
                    repeat,
                    describeState(),
                    thrown);
        } catch (final Throwable t) {
            logDiagnosticFailure("logUpdateFailure", t);
        }
    }

    /** Last resort: never let the diagnostics themselves break anything. */
    public static void logDiagnosticFailure(final String where, final Throwable t) {
        try {
            LegacyUI.LOGGER.warn(
                    "{}diagnostic hook {} failed (ignored): {}", PREFIX, where, t.toString());
        } catch (final Throwable ignored) {
            // nothing sensible left to do
        }
    }

    /* ------------------------------------------------------------------ */
    /* Small helpers                                                       */
    /* ------------------------------------------------------------------ */

    private static boolean isGamepadSlot(final int slot) {
        try {
            return GLFW.glfwJoystickIsGamepad(slot);
        } catch (final Throwable t) {
            return false;
        }
    }

    private static String valueOrUnknown(final String value) {
        return value == null || value.isEmpty() ? "<none>" : value;
    }

    private static String quote(final String value) {
        return "'" + (value == null ? "" : value) + "'";
    }
}
