package dev.viboard.app.input;

public final class EdgeGestureProbe {
    private int wheel, zoom, desktop, switches;
    private final EdgeGesture gesture = new EdgeGesture((kind, steps) -> {
        switch (kind) {
            case SCROLL: wheel += steps; break;
            case ZOOM: zoom += steps; break;
            case DESKTOP: desktop += steps; switches++; break;
        }
    });

    public static void main(String[] args) {
        for (int samples : new int[]{1, 6, 60, 144, 640}) {
            EdgeGestureProbe p = new EdgeGestureProbe();
            p.gesture.start(44, 180, true, false);
            for (int i = 1; i <= samples; i++) p.gesture.move(44, 180 - 88f * i / samples);
            assert p.wheel == 5 && p.switches == 0 && p.zoom == 0;
            p.gesture.start(44, 300, true, true);
            for (int i = 1; i <= samples; i++) p.gesture.move(44, 300 - 224f * i / samples);
            assert p.zoom == 6 : "Cap zoom per swipe, not per callback";
            p.gesture.start(44, 0, true, true);
            p.gesture.move(44, 28);
            assert p.zoom == 5;
        }
        EdgeGestureProbe p = new EdgeGestureProbe();
        p.gesture.start(310, 0, false, true);
        p.gesture.move(311, 10);
        p.gesture.move(160, 60);
        assert p.zoom == -2 && p.switches == 0;
        p.gesture.move(160, -1);
        assert p.zoom == 0;
        p.gesture.start(30, 0, true, true);
        p.gesture.move(65, 2);
        assert p.switches == 0;
        p.gesture.move(80, 5);
        p.gesture.move(270, 200);
        assert p.desktop == -1 && p.switches == 1 && p.zoom == 0;
        p.gesture.start(305, 10, false, true);
        p.gesture.move(201, 8);
        assert p.desktop == 0 && p.switches == 2;
        p.gesture.start(305, 10, false, true);
        p.gesture.move(355, 12);
        p.gesture.cancel();
        p.gesture.move(150, 12);
        p.gesture.start(10, 0, true, false);
        p.gesture.move(212, 0);
        assert p.switches == 2 && p.wheel == 0;
        System.out.println("EdgeGestureProbe passed");
    }
}
