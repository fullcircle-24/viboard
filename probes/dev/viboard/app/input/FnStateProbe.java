package dev.viboard.app.input;

public final class FnStateProbe {
    public static void main(String[] args) {
        assertSingleTapLocks();
        assertTapWhileLockedUnlocks();
        assertLongPressIsMomentaryOnly();
        assertCancelClearsMomentary();
        System.out.println("FnStateProbe passed");
    }

    private static void assertSingleTapLocks() {
        FnState state = new FnState();
        state.press(1000L);
        assertMode(state, FnState.Mode.MOMENTARY);
        state.release(1120L);
        assertMode(state, FnState.Mode.LOCKED);
    }

    private static void assertTapWhileLockedUnlocks() {
        FnState state = new FnState();
        state.press(3000L);
        state.release(3100L);
        assertMode(state, FnState.Mode.LOCKED);
        state.press(3500L);
        assertMode(state, FnState.Mode.LOCKED);
        state.release(3600L);
        assertMode(state, FnState.Mode.OFF);
    }

    private static void assertLongPressIsMomentaryOnly() {
        FnState state = new FnState();
        state.press(4000L);
        assertMode(state, FnState.Mode.MOMENTARY);
        state.release(4401L);
        assertMode(state, FnState.Mode.OFF);
    }

    private static void assertCancelClearsMomentary() {
        FnState state = new FnState();
        state.press(5000L);
        assertMode(state, FnState.Mode.MOMENTARY);
        state.cancel();
        assertMode(state, FnState.Mode.OFF);
    }

    private static void assertMode(FnState state, FnState.Mode expected) {
        if (state.mode() != expected) {
            throw new AssertionError("Unexpected FN mode: " + state.mode());
        }
    }

    private FnStateProbe() {
    }
}
