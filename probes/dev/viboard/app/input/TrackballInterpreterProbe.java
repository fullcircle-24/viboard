package dev.viboard.app.input;

import dev.viboard.app.ui.main.MainShellGeometry;

public final class TrackballInterpreterProbe {
    public static void main(String[] args) {
        assertMoveFromMainShell();
        assertClickActions();
        assertMoveSuppressesClick();
        assertOffTrackStartDoesNotStealTap();
        assertCancelResetsGesture();
        System.out.println("TrackballInterpreterProbe passed");
    }

    private static void assertMoveFromMainShell() {
        TrackballInterpreter interpreter = mainShell();
        interpreter.down(426f, 920f, 1000L);
        TrackballInterpreter.Action action = interpreter.move(446f, 912f, 1200L);
        assertKind(action, TrackballInterpreter.Action.Kind.MOVE, true);
        if (action.dx() != 13 || action.dy() != -5
                || action.rawDx() != 20f || action.rawDy() != -8f) {
            throw new AssertionError("Unexpected move action: "
                    + action.dx() + "," + action.dy()
                    + " raw " + action.rawDx() + "," + action.rawDy());
        }
    }

    private static void assertClickActions() {
        TrackballInterpreter left = mainShell();
        left.down(426f, 920f, 2000L);
        assertKind(left.up(426f, 920f, 2120L), TrackballInterpreter.Action.Kind.LEFT_CLICK, true);

        TrackballInterpreter right = mainShell();
        right.down(426f, 920f, 3000L);
        assertKind(right.up(426f, 920f, 3450L), TrackballInterpreter.Action.Kind.RIGHT_CLICK, true);
    }

    private static void assertMoveSuppressesClick() {
        TrackballInterpreter interpreter = mainShell();
        interpreter.down(426f, 920f, 4000L);
        assertKind(interpreter.move(438f, 920f, 4040L), TrackballInterpreter.Action.Kind.MOVE, true);
        assertKind(interpreter.up(438f, 920f, 4100L), TrackballInterpreter.Action.Kind.NONE, true);
    }

    private static void assertOffTrackStartDoesNotStealTap() {
        TrackballInterpreter interpreter = mainShell();
        assertKind(interpreter.down(100f, 100f, 5000L), TrackballInterpreter.Action.Kind.NONE, false);
        assertKind(interpreter.move(426f, 920f, 5040L), TrackballInterpreter.Action.Kind.NONE, false);
        assertKind(interpreter.up(426f, 920f, 5050L), TrackballInterpreter.Action.Kind.NONE, false);
    }

    private static void assertCancelResetsGesture() {
        TrackballInterpreter interpreter = mainShell();
        interpreter.down(426f, 920f, 6000L);
        assertKind(interpreter.cancel(), TrackballInterpreter.Action.Kind.NONE, true);
        assertKind(interpreter.up(426f, 920f, 6050L), TrackballInterpreter.Action.Kind.NONE, false);
    }

    private static void assertKind(
            TrackballInterpreter.Action action,
            TrackballInterpreter.Action.Kind expectedKind,
            boolean expectedConsumed) {
        if (action.kind() != expectedKind || action.consumed() != expectedConsumed) {
            throw new AssertionError("Unexpected action: " + action.kind()
                    + " consumed=" + action.consumed());
        }
    }

    private static TrackballInterpreter mainShell() {
        return MainShellGeometry.trackballInterpreter();
    }

    private TrackballInterpreterProbe() {
    }
}
