package dev.viboard.app.input;

public final class TrackballTuningProbe {
    public static void main(String[] args) {
        TrackballTuning base = TrackballTuning.DEFAULTS;
        TrackballTuning min = new TrackballTuning(-5, -10, -20, -30);
        TrackballTuning max = new TrackballTuning(999, 999, 999, 999);
        assert min.sensitivity == 40 && min.acceleration == 0 && min.damping == 0 && min.vibration == 0;
        assert max.sensitivity == 200 && max.acceleration == 200 && max.damping == 100 && max.vibration == 3;
        assert base.glideMillis() == 148 && min.glideMillis() > base.glideMillis() && max.glideMillis() == 0;
        assert travel(base, 1) == travel(new TrackballTuning(100, 0, 50, 1), 1);
        assert travel(base, 1) > travel(min, 1);
        assert travel(base, 10) > travel(new TrackballTuning(100, 0, 50, 2), 10);
        assert travel(base, 35) > travel(new TrackballTuning(100, 100, 100, 2), 35);
        assert travel(base, 35) < travel(new TrackballTuning(100, 100, 0, 2), 35);
        assert travel(base, 35) == travel(new TrackballTuning(100, 100, 50, 0), 35);
        System.out.println("TrackballTuningProbe passed");
    }

    private static int travel(TrackballTuning t, int step) {
        TrackballInterpreter input = new TrackballInterpreter(0, 0, 100, 1, 400);
        input.configure(t);
        input.down(0, 0, 0);
        int total = 0;
        for (int i = 1; i <= 30; i++) {
            int dx = input.move(i * step, 0, 10L * i).dx();
            assert dx >= 0 && dx <= 127;
            total += dx;
        }
        assert input.up(0, 0, 350).kind() == TrackballInterpreter.Action.Kind.NONE;
        return total;
    }
}
