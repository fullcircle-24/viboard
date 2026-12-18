package dev.viboard.app.input;

import dev.viboard.app.hid.HidMouseSender;

public final class TrackballModeStateProbe {
    public static void main(String[] args) {
        assertCycleOrder();
        assertMoveModeOutput();
        assertHoldOverridesMode();
        assertSelectPressMoveRelease();
        System.out.println("TrackballModeStateProbe passed");
    }

    private static void assertCycleOrder() {
        TrackballModeState state = new TrackballModeState();
        assertMode(state.mode(), TrackballModeState.Mode.MOVE);
        assertMode(state.cycle(), TrackballModeState.Mode.SELECT);
        assertMode(state.cycle(), TrackballModeState.Mode.MOVE);
    }

    private static void assertMoveModeOutput() {
        TrackballModeState state = new TrackballModeState();
        TrackballModeState.Output output = state.move(12, -5, false);
        assertMouse(output, 12, -5, 0, 0);
    }

    private static void assertHoldOverridesMode() {
        TrackballModeState state = new TrackballModeState();
        state.cycle();
        assertMode(state.mode(), TrackballModeState.Mode.SELECT);
        TrackballModeState.Output output = state.move(9, 11, true);
        assertMouse(output, 9, 11, 0, HidMouseSender.BUTTON_LEFT);
    }

    private static void assertSelectPressMoveRelease() {
        TrackballModeState state = new TrackballModeState();
        state.cycle();
        assertMode(state.mode(), TrackballModeState.Mode.SELECT);
        TrackballModeState.Output output = state.move(7, 4, false);
        assertMouse(output, 7, 4, 0, HidMouseSender.BUTTON_LEFT);
        if (!state.isSelectDragActive()) {
            throw new AssertionError("Select drag should be active after first move.");
        }
        output = state.finishGesture();
        assertMouse(output, 0, 0, 0, 0);
        if (state.isSelectDragActive()) {
            throw new AssertionError("Select drag should release at gesture end.");
        }
    }

    private static void assertMode(TrackballModeState.Mode actual, TrackballModeState.Mode expected) {
        if (actual != expected) {
            throw new AssertionError("Unexpected mode: " + actual + " expected " + expected);
        }
    }

    private static void assertMouse(
            TrackballModeState.Output output,
            int dx,
            int dy,
            int wheel,
            int buttons) {
        if (output.kind() != TrackballModeState.Output.Kind.MOUSE
                || output.dx() != dx
                || output.dy() != dy
                || output.wheel() != wheel
                || output.buttons() != buttons) {
            throw new AssertionError("Unexpected output: kind=" + output.kind()
                    + " dx=" + output.dx()
                    + " dy=" + output.dy()
                    + " wheel=" + output.wheel()
                    + " buttons=" + output.buttons());
        }
    }

    private static void assertNone(TrackballModeState.Output output) {
        if (output.kind() != TrackballModeState.Output.Kind.NONE) {
            throw new AssertionError("Expected no output, got kind=" + output.kind()
                    + " dx=" + output.dx()
                    + " dy=" + output.dy()
                    + " wheel=" + output.wheel()
                    + " buttons=" + output.buttons());
        }
    }

    private TrackballModeStateProbe() {
    }
}
