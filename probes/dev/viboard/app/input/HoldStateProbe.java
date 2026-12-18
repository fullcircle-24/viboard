package dev.viboard.app.input;

public final class HoldStateProbe {
    public static void main(String[] args) {
        assertMomentaryPressRelease();
        assertLongHoldLocksOnlyWhenNotDragged();
        assertDoubleTapLocks();
        assertLockedPressUnlocks();
        assertTrackballClickUnlocks();
        System.out.println("HoldStateProbe passed");
    }

    private static void assertMomentaryPressRelease() {
        HoldState hold = new HoldState();
        assertAction(hold.press(1000L), HoldState.Action.Kind.PRESS_LEFT, HoldState.Reason.NONE);
        if (!hold.isMouseDown() || !hold.isMomentary()) {
            throw new AssertionError("Hold should be momentary after press.");
        }
        assertAction(hold.release(1100L, false), HoldState.Action.Kind.RELEASE_LEFT, HoldState.Reason.NONE);
        if (hold.isMouseDown() || hold.state() != HoldState.ButtonState.UP) {
            throw new AssertionError("Hold should be up after release.");
        }
    }

    private static void assertLongHoldLocksOnlyWhenNotDragged() {
        HoldState hold = new HoldState(400L, 280L);
        hold.press(2000L);
        assertAction(hold.release(2450L, false), HoldState.Action.Kind.LOCK_LEFT, HoldState.Reason.LONG_HOLD);
        if (!hold.isLocked() || !hold.isMouseDown()) {
            throw new AssertionError("Long hold should keep the mouse button locked down.");
        }

        hold = new HoldState(400L, 280L);
        hold.press(3000L);
        assertAction(hold.release(3500L, true), HoldState.Action.Kind.RELEASE_LEFT, HoldState.Reason.NONE);
        if (hold.isMouseDown()) {
            throw new AssertionError("Dragged hold should release instead of locking.");
        }
    }

    private static void assertDoubleTapLocks() {
        HoldState hold = new HoldState(450L, 280L);
        hold.press(4000L);
        hold.release(4060L, false);
        assertAction(hold.press(4200L), HoldState.Action.Kind.PRESS_LEFT, HoldState.Reason.NONE);
        assertAction(hold.release(4260L, false), HoldState.Action.Kind.LOCK_LEFT, HoldState.Reason.DOUBLE_TAP);
        if (!hold.isLocked()) {
            throw new AssertionError("Double tap should lock hold.");
        }
    }

    private static void assertLockedPressUnlocks() {
        HoldState hold = lockedHold();
        assertAction(hold.press(5200L), HoldState.Action.Kind.UNLOCK_LEFT, HoldState.Reason.NONE);
        if (hold.isMouseDown()) {
            throw new AssertionError("Tap while locked should release the mouse button.");
        }
        assertAction(hold.release(5260L, false), HoldState.Action.Kind.NONE, HoldState.Reason.NONE);
    }

    private static void assertTrackballClickUnlocks() {
        HoldState hold = lockedHold();
        assertAction(hold.unlock(), HoldState.Action.Kind.UNLOCK_LEFT, HoldState.Reason.NONE);
        if (hold.isMouseDown()) {
            throw new AssertionError("Trackball click unlock should release hold.");
        }
    }

    private static HoldState lockedHold() {
        HoldState hold = new HoldState(400L, 280L);
        hold.press(5000L);
        hold.release(5450L, false);
        return hold;
    }

    private static void assertAction(
            HoldState.Action action,
            HoldState.Action.Kind expectedKind,
            HoldState.Reason expectedReason) {
        if (action.kind() != expectedKind || action.reason() != expectedReason) {
            throw new AssertionError("Unexpected hold action: "
                    + action.kind() + " reason=" + action.reason());
        }
    }

    private HoldStateProbe() {
    }
}
