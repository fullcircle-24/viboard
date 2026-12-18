package dev.viboard.app.input;

public final class HoldState {
    public static final long DEFAULT_LOCK_HOLD_MS = 450L;
    public static final long DEFAULT_DOUBLE_TAP_MS = 280L;

    public enum ButtonState {
        UP,
        MOMENTARY,
        LOCKED
    }

    private final long lockHoldMs;
    private final long doubleTapMs;
    private ButtonState state = ButtonState.UP;
    private long pressedAtMs;
    private long lastTapUpMs = Long.MIN_VALUE;

    public HoldState() {
        this(DEFAULT_LOCK_HOLD_MS, DEFAULT_DOUBLE_TAP_MS);
    }

    public HoldState(long lockHoldMs, long doubleTapMs) {
        this.lockHoldMs = lockHoldMs;
        this.doubleTapMs = doubleTapMs;
    }

    public Action press(long nowMs) {
        if (state == ButtonState.LOCKED) {
            state = ButtonState.UP;
            lastTapUpMs = Long.MIN_VALUE;
            return Action.unlockLeft();
        }
        if (state == ButtonState.MOMENTARY) {
            return Action.none();
        }
        state = ButtonState.MOMENTARY;
        pressedAtMs = nowMs;
        return Action.pressLeft();
    }

    public Action release(long nowMs, boolean dragged) {
        if (state != ButtonState.MOMENTARY) {
            return Action.none();
        }
        boolean doubleTap = !dragged && isDoubleTap(nowMs);
        boolean longHold = !dragged && nowMs - pressedAtMs >= lockHoldMs;
        if (doubleTap || longHold) {
            state = ButtonState.LOCKED;
            lastTapUpMs = Long.MIN_VALUE;
            return Action.lockLeft(doubleTap ? Reason.DOUBLE_TAP : Reason.LONG_HOLD);
        }
        state = ButtonState.UP;
        lastTapUpMs = nowMs;
        return Action.releaseLeft();
    }

    public Action unlock() {
        if (state == ButtonState.UP) {
            return Action.none();
        }
        state = ButtonState.UP;
        lastTapUpMs = Long.MIN_VALUE;
        return Action.unlockLeft();
    }

    public void reset() {
        state = ButtonState.UP;
        pressedAtMs = 0L;
        lastTapUpMs = Long.MIN_VALUE;
    }

    public boolean isMouseDown() {
        return state == ButtonState.MOMENTARY || state == ButtonState.LOCKED;
    }

    public boolean isLocked() {
        return state == ButtonState.LOCKED;
    }

    public boolean isMomentary() {
        return state == ButtonState.MOMENTARY;
    }

    public ButtonState state() {
        return state;
    }

    private boolean isDoubleTap(long nowMs) {
        return lastTapUpMs != Long.MIN_VALUE && nowMs - lastTapUpMs <= doubleTapMs;
    }

    public enum Reason {
        NONE,
        LONG_HOLD,
        DOUBLE_TAP
    }

    public static final class Action {
        public enum Kind {
            NONE,
            PRESS_LEFT,
            RELEASE_LEFT,
            LOCK_LEFT,
            UNLOCK_LEFT
        }

        private static final Action NONE = new Action(Kind.NONE, Reason.NONE);

        private final Kind kind;
        private final Reason reason;

        private Action(Kind kind, Reason reason) {
            this.kind = kind;
            this.reason = reason;
        }

        static Action none() {
            return NONE;
        }

        static Action pressLeft() {
            return new Action(Kind.PRESS_LEFT, Reason.NONE);
        }

        static Action releaseLeft() {
            return new Action(Kind.RELEASE_LEFT, Reason.NONE);
        }

        static Action lockLeft(Reason reason) {
            return new Action(Kind.LOCK_LEFT, reason);
        }

        static Action unlockLeft() {
            return new Action(Kind.UNLOCK_LEFT, Reason.NONE);
        }

        public Kind kind() {
            return kind;
        }

        public Reason reason() {
            return reason;
        }
    }
}
