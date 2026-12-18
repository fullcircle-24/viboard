package dev.viboard.app.input;

/** Right-side key. Each contact either taps, locks or unlocks, never more than one. */
public final class ModeMoveState {
    public static final long LOCK_MS = 450;
    public enum Action { NONE, TAP, LOCK, UNLOCK }

    private boolean locked;
    private boolean pressed;
    private long downAt;

    public boolean isLocked() { return locked; }

    public void press(long nowMs) {
        downAt = nowMs;
        pressed = true;
    }

    public Action timeout(long nowMs) {
        if (!pressed || locked || nowMs - downAt < LOCK_MS) return Action.NONE;
        pressed = false;
        locked = true;
        return Action.LOCK;
    }

    public Action release(long nowMs) {
        if (!pressed) return Action.NONE;
        if (timeout(nowMs) == Action.LOCK) return Action.LOCK;
        pressed = false;
        if (!locked) return Action.TAP;
        locked = false;
        return Action.UNLOCK;
    }

    public void cancelPress() { pressed = false; }

    public void reset() {
        pressed = false;
        locked = false;
    }
}
