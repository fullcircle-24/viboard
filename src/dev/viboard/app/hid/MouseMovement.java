package dev.viboard.app.hid;

/** Balanced segments fit the signed relative HID axes and preserve the trajectory. */
final class MouseMovement {
    static int count(int dx, int dy) {
        long extent = Math.max(Math.abs((long) dx), Math.abs((long) dy));
        return (int) Math.max(1, (extent + 126) / 127);
    }

    static int component(int total, int index, int count) {
        return (int) (Math.round((double) total * (index + 1) / count)
                - Math.round((double) total * index / count));
    }

    private MouseMovement() {
    }
}
