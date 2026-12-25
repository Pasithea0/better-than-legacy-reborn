package useless.legacyui.controller;

import useless.legacyui.LegacyUI;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Detects a gamepad whose reported state never varies.
 *
 * <p>On macOS a Bluetooth DualShock 4 can enumerate as a mapped gamepad while GLFW returns the same
 * degenerate state forever - every axis exactly -1.0, a D-pad direction held. The pad is physically
 * idle but the game reads "stick slammed into the corner", so the player's view spins, the menu
 * cursor cannot be moved with it, and BTA keeps re-entering controller mode. The same values were
 * measured with the game running and with a standalone GLFW probe, so it is below the game and
 * below this mod.
 *
 * <p>A real stick at rest reads 0.0, and a real stick held at an extreme moves on the next poll, so
 * a state that is identical for two seconds is a broken pad, not a player. Such a pad is reported
 * as neutral: no axes, no buttons, no input. That turns an unusable controller into a harmless one
 * and leaves the mouse and keyboard in charge.
 */
public final class StuckPadGuard {
    /** Polls (20 per second) that a pad has to stay identical before it counts as stuck. */
    private static final int POLLS_BEFORE_STUCK = 40;

    /** Consecutive healthy polls required before a stuck pad is trusted again. */
    private static final int HEALTHY_POLLS_TO_RECOVER = 10;

    private static final Map<Object, Integer> identicalPolls = new IdentityHashMap<>();
    private static final Map<Object, Integer> healthyPolls = new IdentityHashMap<>();
    private static final Set<Object> stuckPads = Collections.newSetFromMap(new IdentityHashMap<>());
    private static boolean announced = false;

    private StuckPadGuard() {}

    public static boolean isStuck(final Object pad) {
        return stuckPads.contains(pad);
    }

    /** Feed the six mapped axes of one poll. */
    public static void observe(final Object pad, final float[] axes) {
        boolean allExtreme = axes.length > 0;
        for (final float axis : axes) {
            if (axis != -1.0f) {
                allExtreme = false;
                break;
            }
        }
        if (!allExtreme) {
            final int healthy = healthyPolls.getOrDefault(pad, 0) + 1;
            healthyPolls.put(pad, healthy);
            if (healthy >= HEALTHY_POLLS_TO_RECOVER) {
                identicalPolls.remove(pad);
                healthyPolls.remove(pad);
                if (stuckPads.remove(pad) && !announced) {
                    announced = true;
                    LegacyUI.LOGGER.info(
                            "{}pad started reporting real values again, no longer ignoring it",
                            ControllerDiagnostics.PREFIX);
                }
            }
            return;
        }
        healthyPolls.remove(pad);
        final int count = identicalPolls.getOrDefault(pad, 0) + 1;
        identicalPolls.put(pad, count);
        if (count >= POLLS_BEFORE_STUCK && stuckPads.add(pad) && !announced) {
            announced = true;
            LegacyUI.LOGGER.warn(
                    "{}pad reports a stuck state (every axis -1.0 for {} polls), ignoring its input"
                        + " so it cannot spin the camera. This is a GLFW/driver level problem: try"
                        + " a USB cable instead of Bluetooth.",
                    ControllerDiagnostics.PREFIX,
                    count);
        }
    }
}
