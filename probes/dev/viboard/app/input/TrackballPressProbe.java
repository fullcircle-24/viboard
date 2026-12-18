package dev.viboard.app.input;

public final class TrackballPressProbe {
    private static final float SX = 1116f / 853f;
    private static final float SY = 2480f / 1896f;
    private static final TrackballInterpreter.Action.Kind NONE = TrackballInterpreter.Action.Kind.NONE;
    private static final TrackballInterpreter.Action.Kind LEFT = TrackballInterpreter.Action.Kind.LEFT_CLICK;
    private static final TrackballInterpreter.Action.Kind RIGHT = TrackballInterpreter.Action.Kind.RIGHT_CLICK;
    private static final TrackballInterpreter.Action.Kind MOVE = TrackballInterpreter.Action.Kind.MOVE;

    public static void main(String[] args) {
        for (int sensitivity : new int[]{40, 100, 200}) {
            for (int px : new int[]{0, 2, 8, 12, 18, 23}) {
                TrackballInterpreter t = ball();
                t.configure(new TrackballTuning(sensitivity, 200, 50, 0));
                t.down(0, 0, 0);
                for (int i = 1; i <= 30; i++) {
                    expect(t.move(px * i / (30f * SX), 0, 20L * i), NONE);
                    if (!t.pendingClick()) throw new AssertionError("drift cancelled hold");
                }
                expect(t.up(px / SX, 0, 601), RIGHT);
                expect(t.up(0, 0, 610), NONE);
            }
        }
        TrackballInterpreter t = ball();
        t.down(0, 0, 0);
        expect(t.up(0, 0, 399), LEFT);
        t.down(0, 0, 0);
        expect(t.up(0, 0, 400), RIGHT);
        t.down(0, 0, 0);
        expect(t.up(3 / SX, 4 / SY, 130), LEFT);
        t.down(0, 0, 0);
        expect(t.move(12 / SX, 0, 70), NONE);
        expect(t.up(12 / SX, 0, 80), MOVE);
        t.down(0, 0, 0);
        expect(t.move(18 / SX, 18 / SY, 210), MOVE);
        expect(t.move(0, 0, 450), MOVE);
        expect(t.up(0, 0, 530), NONE);
        t.down(0, 0, 0);
        expect(t.up(28 / SX, 0, 500), MOVE);
        t.down(0, 0, 0);
        expect(t.cancel(), NONE);
        expect(t.up(0, 0, 700), NONE);
        t.beginRelative(0, 0, 0);
        expect(t.move(3f, 0, 70), MOVE);
        expect(t.up(3f, 0, 650), NONE);
        t.setViewportScale(1f, 2f);
        t.down(0, 0, 0);
        expect(t.move(0, 13, 200), MOVE);
        expect(t.up(0, 13, 410), NONE);
        System.out.println("TrackballPressProbe passed");
    }

    private static TrackballInterpreter ball() {
        TrackballInterpreter t = new TrackballInterpreter(0, 0, 200, 1, 400);
        t.setViewportScale(SX, SY);
        t.setTouchSlop(24);
        return t;
    }

    private static void expect(TrackballInterpreter.Action action, TrackballInterpreter.Action.Kind expected) {
        if (action.kind() != expected) throw new AssertionError("expected " + expected + " got " + action.kind());
    }
}
