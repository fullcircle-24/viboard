package dev.viboard.app.input;

/** One finger starting on a side scale. Positions are physical display dp. */
public final class EdgeGesture {
    public enum Kind { SCROLL, ZOOM, DESKTOP }

    public interface Listener {
        void emit(Kind kind, int steps);
    }

    private enum Axis { PENDING, VERTICAL, HORIZONTAL, FINISHED }
    private static final float SLOP = 8f;
    private static final float DESKTOP_DISTANCE = 40f;
    private final Listener listener;
    private Axis axis = Axis.FINISHED;
    private float startX, startY, anchorY;
    private boolean left, locked;
    public static final int ZOOM_LIMIT = 6;
    private int remainingZoom;

    public EdgeGesture(Listener listener) {
        this.listener = listener;
    }

    public void start(float x, float y, boolean left, boolean locked) {
        startX = x;
        startY = anchorY = y;
        this.left = left;
        this.locked = locked;
        remainingZoom = ZOOM_LIMIT;
        axis = Axis.PENDING;
    }

    public void move(float x, float y) {
        if (axis == Axis.FINISHED) return;
        float dx = x - startX;
        float ax = Math.abs(dx), ay = Math.abs(y - startY);
        if (axis == Axis.PENDING) {
            if (Math.max(ax, ay) < SLOP) return;
            if (ax > ay * 1.35f) axis = Axis.HORIZONTAL;
            else if (ay > ax * 1.35f) axis = Axis.VERTICAL;
            else return;
        }
        if (axis == Axis.HORIZONTAL) {
            if (locked && (left ? dx : -dx) >= DESKTOP_DISTANCE) {
                axis = Axis.FINISHED;
                listener.emit(Kind.DESKTOP, left ? -1 : 1);
            }
            return;
        }
        // Carry fractional travel across frames. The result is independent of refresh rate.
        float pitch = locked ? 28f : 16f;
        int steps = (int) ((anchorY - y) / pitch);
        if (steps != 0) {
            anchorY -= steps * pitch;
            if (locked) {
                // One budget for the whole swipe, independent of Android event batching.
                steps = Math.max(-remainingZoom, Math.min(steps, remainingZoom));
                remainingZoom -= Math.abs(steps);
                if (remainingZoom == 0) axis = Axis.FINISHED;
            }
            listener.emit(locked ? Kind.ZOOM : Kind.SCROLL, steps);
        }
    }

    public void cancel() { axis = Axis.FINISHED; }
}
