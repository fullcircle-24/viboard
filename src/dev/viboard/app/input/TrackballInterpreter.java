package dev.viboard.app.input;

import dev.viboard.app.hid.HidReports;

public final class TrackballInterpreter {
    public static final float DEFAULT_MOVE_SCALE = 1.0f;
    public static final long RIGHT_CLICK_HOLD_MS = 400L;
    private static final float MOVE_ACCELERATION_START = 8f;
    private static final float MOVE_ACCELERATION_PER_PIXEL = 0.015f;
    private static final float MAX_MOVE_SCALE_MULTIPLIER = 1.65f;

    private final PointerGain gain = new PointerGain();
    private float centerX;
    private float centerY;
    private float radius;
    private float slopPixels;
    private float viewportScale = 1f;
    private float hitScaleX = 1f;
    private float hitScaleY = 1f;
    private final float moveScale;
    private final long rightClickHoldMs;
    private float lastX;
    private float lastY;
    private boolean active;
    private boolean moved;
    private long downAtMs;

    public TrackballInterpreter(
            float centerX,
            float centerY,
            float radius,
            float moveScale,
            long rightClickHoldMs) {
        this.centerX = centerX;
        this.centerY = centerY;
        this.radius = radius;
        this.moveScale = moveScale;
        this.rightClickHoldMs = rightClickHoldMs;
    }

    public void configure(TrackballTuning tuning) {
        gain.configure(tuning);
    }

    public void setGeometry(float centerX, float centerY, float radius) {
        this.centerX = centerX;
        this.centerY = centerY;
        this.radius = radius;
    }

    /** Match a circular face in a non-uniform viewport without scaling pointer deltas. */
    public void setViewportScale(float scaleX, float scaleY) {
        float scale = Math.min(scaleX, scaleY);
        if (scale > 0) {
            viewportScale = scale;
            hitScaleX = scaleX / scale;
            hitScaleY = scaleY / scale;
        }
    }

    /** Only the clickable dome uses the device's touch tolerance. */
    public void setTouchSlop(float pixels) {
        slopPixels = Math.max(0f, pixels);
    }

    public boolean pendingClick() {
        return active && !moved;
    }

    private float driftPixels(float x, float y) {
        return (float) Math.hypot((x - lastX) * hitScaleX, (y - lastY) * hitScaleY) * viewportScale;
    }

    public Action down(float x, float y, long nowMs) {
        beginRelative(x, y, nowMs);
        active = contains(x, y);
        moved = false;
        return Action.none(active);
    }

    /** Relative drags skip click recognition and start moving immediately. */
    public void beginRelative(float x, float y, long nowMs) {
        gain.reset(nowMs);
        active = true;
        moved = true;
        lastX = x;
        lastY = y;
        downAtMs = nowMs;
    }

    public Action move(float x, float y, long nowMs) {
        if (!active) {
            return Action.none(false);
        }
        if (!moved && slopPixels > 0f) {
            // Keep the original contact as the anchor. A slow swipe still escapes the radius.
            if (driftPixels(x, y) <= slopPixels) return Action.none(true);
            moved = true;
        }
        return movement(x, y, nowMs);
    }

    private Action movement(float x, float y, long nowMs) {
        float rawDx = x - lastX;
        float rawDy = y - lastY;
        if (Math.abs(rawDx) + Math.abs(rawDy) < .001f) {
            return Action.none(true);
        }
        // A swipe starting on the dome owns the gesture until release, even past the rim.
        float factor = gain.sample(rawDx, rawDy, nowMs) * moveScale;
        int dx = gain.x(rawDx * factor);
        int dy = gain.y(rawDy * factor);
        lastX = x;
        lastY = y;
        if (dx == 0 && dy == 0) {
            return Action.none(true);
        }
        moved = true;
        return Action.move(dx, dy, rawDx, rawDy);
    }

    public Action up(float x, float y, long nowMs) {
        if (!active) {
            reset();
            return Action.none(false);
        }
        boolean held = nowMs - downAtMs >= rightClickHoldMs;
        // A quick, short nudge should still move the pointer instead of becoming a tap.
        if (!moved && slopPixels > 0f && driftPixels(x, y) > slopPixels * (held ? 1f : .35f)) {
            Action nudge = movement(x, y, nowMs);
            reset();
            return nudge;
        }
        boolean click = !moved && contains(x, y);
        reset();
        if (!click) return Action.none(true);
        return held ? Action.rightClick() : Action.leftClick();
    }

    public Action cancel() {
        boolean wasActive = active;
        reset();
        return Action.none(wasActive);
    }

    public boolean contains(float x, float y) {
        if (radius <= 0f) {
            return false;
        }
        float dx = (x - centerX) * hitScaleX;
        float dy = (y - centerY) * hitScaleY;
        return Math.sqrt(dx * dx + dy * dy) < radius;
    }

    public static int scaledRelativeDelta(float rawDx, float rawDy, float rawComponent) {
        return scaledRelativeDelta(rawDx, rawDy, rawComponent, DEFAULT_MOVE_SCALE);
    }

    public static int scaledRelativeDelta(
            float rawDx,
            float rawDy,
            float rawComponent,
            float moveScale) {
        float magnitude = (float) Math.sqrt(rawDx * rawDx + rawDy * rawDy);
        float multiplier = 1f;
        if (magnitude > MOVE_ACCELERATION_START) {
            multiplier += (magnitude - MOVE_ACCELERATION_START) * MOVE_ACCELERATION_PER_PIXEL;
            multiplier = Math.min(MAX_MOVE_SCALE_MULTIPLIER, multiplier);
        }
        return HidReports.clampRelativeReportValue(Math.round(rawComponent * moveScale * multiplier));
    }

    private void reset() {
        active = false;
        moved = false;
        downAtMs = 0L;
    }

    public static final class Action {
        public enum Kind {
            NONE,
            MOVE,
            LEFT_CLICK,
            RIGHT_CLICK
        }

        private static final Action NONE_NOT_CONSUMED =
                new Action(Kind.NONE, false, 0, 0, 0f, 0f);
        private static final Action NONE_CONSUMED =
                new Action(Kind.NONE, true, 0, 0, 0f, 0f);

        private final Kind kind;
        private final boolean consumed;
        private final int dx;
        private final int dy;
        private final float rawDx;
        private final float rawDy;

        private Action(Kind kind, boolean consumed, int dx, int dy, float rawDx, float rawDy) {
            this.kind = kind;
            this.consumed = consumed;
            this.dx = dx;
            this.dy = dy;
            this.rawDx = rawDx;
            this.rawDy = rawDy;
        }

        static Action none(boolean consumed) {
            return consumed ? NONE_CONSUMED : NONE_NOT_CONSUMED;
        }

        static Action move(int dx, int dy, float rawDx, float rawDy) {
            return new Action(Kind.MOVE, true, dx, dy, rawDx, rawDy);
        }

        static Action leftClick() {
            return new Action(Kind.LEFT_CLICK, true, 0, 0, 0f, 0f);
        }

        static Action rightClick() {
            return new Action(Kind.RIGHT_CLICK, true, 0, 0, 0f, 0f);
        }

        public Kind kind() {
            return kind;
        }

        public boolean consumed() {
            return consumed;
        }

        public int dx() {
            return dx;
        }

        public int dy() {
            return dy;
        }

        public float rawDx() {
            return rawDx;
        }

        public float rawDy() {
            return rawDy;
        }
    }
}
