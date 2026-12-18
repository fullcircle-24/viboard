package dev.viboard.app.hid;

import dev.viboard.app.input.EdgeGesture.Kind;
import dev.viboard.app.profile.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public final class GestureShortcutProbe {
    public static void main(String[] args) throws InterruptedException {
        KeyboardDeckProfile win = HostProfileDefaults.keyboardDeckPresetFor(HostProfileDefaults.WINDOWS_ID);
        assert !SideKey.Input.WIN_SPACE.conflicts(win);
        assert SideKey.Input.LEFT_SHIFT.conflicts(win.withAction(KeyboardDeckDefaults.KEY_MIC,
                KeyboardDeckSlot.NORMAL, KeyboardDeckAction.keyboardShortcut("Shift", 2, 0)));
        assert SideKey.Input.forHost(true, "CAPS") == SideKey.Input.LEFT_SHIFT;
        assert SideKey.Input.forHost(false, "WIN_SPACE") == SideKey.Input.CTRL_SPACE;
        BlockingQueue<Runnable> completions = new LinkedBlockingQueue<>();
        KeyboardSendQueue queue = new KeyboardSendQueue(completions::add);
        List<Integer> reports = new ArrayList<>();
        try {
            queue.connect((m, k) -> reports.add(m * 256 + k));
            SideKey.Input input = SideKey.Input.LEFT_SHIFT;
            List<KeyboardSendQueue.Operation> ops = List.of(
                    seq -> seq.shortcut(input.modifier, input.usage),
                    seq -> seq.shortcut(0, HidUsage.KEY_SLASH),
                    new GestureShortcut(true, Kind.ZOOM, 2),
                    new GestureShortcut(false, Kind.ZOOM, -1),
                    new GestureShortcut(true, Kind.DESKTOP, -1),
                    new GestureShortcut(false, Kind.DESKTOP, 1));
            for (KeyboardSendQueue.Operation op : ops) {
                if (!queue.submit(false, op, result -> {assert result;})) throw new AssertionError();
            }
            for (int i = 0; i < ops.size(); i++) {
                Runnable task = completions.poll(3, TimeUnit.SECONDS);
                if (task == null) throw new AssertionError();
                task.run();
            }
            assert reports.equals(List.of(0, 0x200, 0, 0x38, 0, 0x12e, 0, 0x12e, 0,
                    0x82d, 0, 0x950, 0, 0x14f, 0)) : reports;
        } finally {
            queue.close(null);
        }
        System.out.println("GestureShortcutProbe passed");
    }
}
