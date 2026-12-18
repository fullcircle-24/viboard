package dev.viboard.app.input;

public final class PointerGainProbe {
    public static void main(String[] args) {
        int fine = travel(32, 320, 40);
        int fast = travel(280, 176, 22);
        int slow = travel(280, 880, 55);
        int coarse = travel(280, 176, 11);
        int fineRate = travel(280, 176, 44);
        require(fine >= 19 && fine <= 22, "fractional precision");
        require(fast > 520 && fast < 740 && slow < 320, "velocity ramp");
        require(Math.abs(fast - coarse) < 7 && Math.abs(fast - fineRate) < 7, "frame rate");
        require(Math.abs(travel(-280, 176, 22) + fast) < 2, "signed symmetry");
        require(travel(48, 30, 5) < 100, "short flick");
        TrackballInterpreter ball = new TrackballInterpreter(0, 0, 200, 1f, 400);
        ball.setViewportScale(2, 1);
        require(!ball.contains(105, 0) && ball.contains(0, 199), "circular screen hit");
        ball.down(0, 0, 0);
        ball.move(95, 0, 45);
        require(ball.move(215, 0, 90).dx() > 55, "rim crossing");
        require(Math.abs(ball.move(209, 0, 95).dx()) < 11, "reverse brake");
        require(ball.up(50, 0, 120).kind() == TrackballInterpreter.Action.Kind.NONE, "no click");
        ball.down(0, 0, 500);
        require(ball.move(3, 0, 540).dx() == 2, "no gain retained after lift");
        System.out.println("PointerGainProbe passed: fine=" + fine + " slow=" + slow + " fast=" + fast);
    }

    private static int travel(int length, int ms, int count) {
        TrackballInterpreter ball = new TrackballInterpreter(0, 0, 200, 1f, 400);
        ball.down(0, 0, 0);
        int x = 0;
        for (int i = 1; i <= count; i++) {
            x += ball.move((float) length * i / count, 0, ms * i / count).dx();
        }
        return x;
    }

    private static void require(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
