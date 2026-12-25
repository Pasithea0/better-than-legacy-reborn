package useless.legacyui.gui.console;

/**
 * Per-axis repeat timing for a held d-pad or stick direction. The first frame of a direction is
 * reported straight away, then the same direction is reported again after {@link
 * #REPEAT_INITIAL_DELAY} ms and every {@link #REPEAT_DELAY} ms after that, until the direction is
 * released.
 */
final class ConsoleRepeat {
    static final int REPEAT_INITIAL_DELAY = 350;
    static final int REPEAT_DELAY = 100;

    private final int[] heldDirection;
    private final long[] nextRepeatTime;
    private final int initialDelay;
    private final int repeatDelay;

    ConsoleRepeat(int axes) {
        this(axes, REPEAT_INITIAL_DELAY, REPEAT_DELAY);
    }

    /** Keeps the shared initial delay but repeats at {@code repeatDelay} ms afterwards. */
    ConsoleRepeat(int axes, int repeatDelay) {
        this(axes, REPEAT_INITIAL_DELAY, repeatDelay);
    }

    ConsoleRepeat(int axes, int initialDelay, int repeatDelay) {
        this.heldDirection = new int[axes];
        this.nextRepeatTime = new long[axes];
        this.initialDelay = initialDelay;
        this.repeatDelay = repeatDelay;
    }

    /**
     * Returns {@code direction} when this frame should act on it, or 0 while the direction is held
     * down between repeats.
     */
    int next(int axis, int direction) {
        long now = System.currentTimeMillis();
        if (direction == 0) {
            this.heldDirection[axis] = 0;
            return 0;
        } else if (direction != this.heldDirection[axis]) {
            this.heldDirection[axis] = direction;
            this.nextRepeatTime[axis] = now + this.initialDelay;
            return direction;
        } else if (now >= this.nextRepeatTime[axis]) {
            this.nextRepeatTime[axis] = now + this.repeatDelay;
            return direction;
        } else {
            return 0;
        }
    }
}
