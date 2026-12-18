package dev.viboard.app.input;

import java.util.ArrayList;
import java.util.List;

public final class PointerControllerProbe {
    private final List<Integer> buttons = new ArrayList<>();
    private final HoldState hold = new HoldState();
    private boolean typing;
    private int rejectCount;
    private int failAt = -1;
    private boolean offline;
    private final PointerController pointer = new PointerController(hold, () -> typing,
            () -> rejectCount++, (dx, dy, wheel, mask) -> {
                buttons.add(mask);
                return !offline && buttons.size() != failAt;
            });

    public static void main(String[] args) {
        for (int mask : new int[]{1, 2, 4}) {
            PointerControllerProbe p = new PointerControllerProbe();
            p.typing = true;
            assert !p.pointer.click(mask);
            assert !p.pointer.hold(p.hold.press(0));
            assert p.rejectCount == 2 && p.buttons.isEmpty() && !p.hold.isMouseDown();
            assert p.pointer.move(9, 0, 0, 0);
            p.typing = false;
            p.failAt = 3;
            assert !p.pointer.click(mask);
            assert p.buttons.equals(List.of(0, mask, 0, 0));
        }
        for (int failure : new int[]{1, 2, 3}) {
            PointerControllerProbe p = new PointerControllerProbe();
            p.failAt = failure;
            p.pointer.hold(p.hold.press(0));
            if (failure >= 2) p.pointer.hold(p.hold.release(500, false));
            if (failure == 3) p.pointer.hold(p.hold.unlock());
            assert !p.hold.isMouseDown() && p.buttons.get(p.buttons.size() - 1) == 0;
        }
        PointerControllerProbe p = new PointerControllerProbe();
        p.pointer.hold(p.hold.press(0));
        p.typing = true;
        p.failAt = 2;
        assert !p.pointer.hold(p.hold.release(100, true));
        assert p.buttons.equals(List.of(1, 0, 0));
        p.typing = false;
        assert p.pointer.hold(p.hold.press(700));
        p.offline = true;
        assert !p.pointer.hold(p.hold.release(800, true));
        assert p.buttons.size() == 7;
        p.pointer.unavailable();
        p.offline = false;
        p.pointer.flush();
        p.pointer.flush();
        assert p.buttons.size() == 8 && p.buttons.get(7) == 0;
        assert p.pointer.click(2);
        System.out.println("PointerControllerProbe passed");
    }
}
