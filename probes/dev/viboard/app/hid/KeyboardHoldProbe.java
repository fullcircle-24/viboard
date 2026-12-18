package dev.viboard.app.hid;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public final class KeyboardHoldProbe {
    private final BlockingQueue<Runnable> ui = new LinkedBlockingQueue<>();
    private final KeyboardSendQueue queue = new KeyboardSendQueue(ui::add);
    private final List<Boolean> done = new ArrayList<>();

    public static void main(String[] args) throws Exception {
        new KeyboardHoldProbe().exercise();
        System.out.println("KeyboardHoldProbe passed");
    }

    private void exercise() throws Exception {
        List<Integer> reports = new ArrayList<>();
        try {
            check(!queue.beginHold(128, 0, done::add));
            queue.connect((m, k) -> reports.add(m * 256 + k));
            check(!queue.beginHold(256, 0, done::add) && !queue.beginHold(0, 0, done::add));
            for (int mask : new int[]{128, 16, 64, 192, 48, 0}) {
                int key = mask == 0 ? HidUsage.KEY_SPACE : 0;
                check(queue.beginHold(mask, key, done::add));
                drain();
                check(queue.holding() && reports.equals(List.of(0, mask * 256 + key)));
                check(!queue.beginHold(16, 0, done::add));
                check(!queue.submit(false, s -> s.shortcut(0, 40), done::add));
                queue.endHold();
                queue.endHold();
                drain();
                check(!queue.holding() && done.equals(List.of(true)));
                check(reports.equals(List.of(0, mask * 256 + key, 0)));
                reports.subList(1, 3).clear();
                done.clear();
            }

            check(queue.submit(true, s -> true, done::add));
            check(!queue.beginHold(16, 0, done::add));
            drain();
            check(queue.beginHold(1, 4, done::add));
            drain();
            queue.cancel();
            check(!queue.holding());
            check(queue.beginHold(64, 0, done::add));
            drain();
            List<Integer> next = new ArrayList<>();
            queue.connect((m, k) -> next.add(m * 256 + k));
            queue.endHold();
            check(queue.submit(false, s -> s.shortcut(0, 5), done::add));
            drain();
            check(reports.equals(List.of(0, 260, 0, 0, 16384, 0)));
            check(next.equals(List.of(0, 5, 0)) && done.equals(List.of(true, true)));

            // A failed press or release must never run the queued Enter.
            for (boolean failPress : new boolean[]{true, false}) {
                List<Integer> writes = new ArrayList<>();
                queue.connect((m, k) -> {
                    writes.add(m * 256 + k);
                    return writes.size() == 1 || (failPress ? m == 0 : m != 0);
                });
                done.clear();
                check(queue.beginHold(16, 0, done::add));
                if (!failPress) {
                    drain();
                    queue.endHold();
                    // The release may have already failed by the time we submit.
                    queue.submit(false, s -> s.shortcut(0, 40), done::add);
                }
                drain();
                check(done.equals(List.of(false)) && !queue.holding());
                queue.disconnect(() -> done.add(true));
                drain();
                check(!writes.contains(40) && writes.get(1) == 4096 && writes.get(2) == 0);
            }
        } finally {
            queue.close(null);
        }
    }

    private void drain() throws Exception {
        Runnable event = ui.poll(4, TimeUnit.SECONDS);
        check(event != null);
        event.run();
    }

    private static void check(boolean ok) {
        if (!ok) throw new AssertionError("Unexpected held key sequence");
    }
}
