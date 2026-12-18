package dev.viboard.app.input;

import static dev.viboard.app.input.ModeMoveState.Action.*;

public final class ModeMoveStateProbe {
    public static void main(String[] args) {
        ModeMoveState m = new ModeMoveState();
        m.press(0);
        assert m.timeout(449) == NONE;
        assert m.release(449) == TAP;
        m.press(480);
        assert m.release(505) == TAP && !m.isLocked();
        m.press(600);
        assert m.timeout(1050) == LOCK && m.isLocked();
        assert m.release(1100) == NONE;
        m.press(1150);
        assert m.release(1180) == UNLOCK && !m.isLocked();
        m.press(1200);
        m.cancelPress();
        assert m.timeout(1800) == NONE && m.release(1801) == NONE;
        m.press(1900);
        assert m.release(2350) == LOCK;
        m.reset();
        assert !m.isLocked() && m.release(2460) == NONE;
        System.out.println("ModeMoveStateProbe passed");
    }
}
