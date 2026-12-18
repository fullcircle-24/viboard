package dev.viboard.app.hid;

public final class MouseMovementProbe {
    public static void main(String[] args) {
        int[] totals = {0, 1, 126, 127, 128, -127, -128, 251, 254, -255, 792, -2049, 4197};
        for (int x : totals) {
            for (int y : totals) {
                int steps = MouseMovement.count(x, y);
                int sx = 0, sy = 0;
                for (int i = 0; i < steps; i++) {
                    int dx = MouseMovement.component(x, i, steps);
                    int dy = MouseMovement.component(y, i, steps);
                    if (Math.abs(dx) > 127 || Math.abs(dy) > 127) throw new AssertionError("overflow");
                    sx += dx;
                    sy += dy;
                }
                if (sx != x || sy != y || steps < 1) throw new AssertionError("lost movement");
            }
        }
        System.out.println("MouseMovementProbe passed");
    }
}
