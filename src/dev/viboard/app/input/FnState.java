package dev.viboard.app.input;

public final class FnState {
    public enum Mode {
        OFF("Off"),
        MOMENTARY("Hold"),
        LOCKED("Locked");

        private final String label;

        Mode(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    public static final long TAP_MAX_MS = 300L;
    private Mode mode = Mode.OFF;
    private long pressAtMs;
    private boolean pressedFromLocked;

    public void press(long nowMs) {
        pressAtMs = Math.max(0L, nowMs);
        pressedFromLocked = mode == Mode.LOCKED;
        if (!pressedFromLocked) {
            mode = Mode.MOMENTARY;
        }
    }

    public void release(long nowMs) {
        long releasedAtMs = Math.max(0L, nowMs);
        if (pressedFromLocked) {
            mode = Mode.OFF;
            pressedFromLocked = false;
            return;
        }
        boolean tap = releasedAtMs - pressAtMs <= TAP_MAX_MS;
        if (tap) {
            mode = Mode.LOCKED;
        } else {
            mode = Mode.OFF;
        }
        pressedFromLocked = false;
    }

    public void cancel() {
        if (mode == Mode.MOMENTARY) {
            mode = Mode.OFF;
        }
        pressedFromLocked = false;
    }

    public Mode mode() {
        return mode;
    }

    public boolean isActive() {
        return mode != Mode.OFF;
    }

    public boolean isMomentary() {
        return mode == Mode.MOMENTARY;
    }

    public boolean isLocked() {
        return mode == Mode.LOCKED;
    }
}
