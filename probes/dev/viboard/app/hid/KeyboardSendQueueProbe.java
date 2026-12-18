package dev.viboard.app.hid;

import dev.viboard.app.input.TextTyper;
import dev.viboard.app.input.PointerController;
import dev.viboard.app.input.HoldState;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public final class KeyboardSendQueueProbe {
    private final BlockingQueue<Runnable> ui = new LinkedBlockingQueue<>();
    private final KeyboardSendQueue queue = new KeyboardSendQueue(ui::add);
    private final List<Integer> reports = new ArrayList<>();
    private final List<Boolean> results = new ArrayList<>();
    private final TextTyper typer = TextTyper.hidPaced();

    public static void main(String[] args) throws Exception {
        new KeyboardSendQueueProbe().verify();
        System.out.println("KeyboardSendQueueProbe passed");
    }

    private void verify() throws Exception {
        Thread caller = Thread.currentThread();
        CountDownLatch gate = new CountDownLatch(1);
        CountDownLatch resume = new CountDownLatch(1);
        CountDownLatch fail = new CountDownLatch(1);
        try {
            queue.connect((mod, key) -> {
                if (Thread.currentThread() == caller) throw new AssertionError("caller thread");
                reports.add(mod * 256 + key);
                return true;
            });
            queue.submit(true, tx -> typer.type("ab", tx), results::add);
            queue.submit(false, tx -> tx.shortcut(4, 0), results::add);
            check(queue.typing());
            consume();
            consume();
            check(!queue.typing() && results.equals(List.of(true, true)));
            check(reports.equals(List.of(0, 0, 0, 4, 0, 5, 0, 1024, 0)));

            // Switch hosts while a press is in flight. Never transfer remaining text or Enter.
            CountDownLatch pressed = new CountDownLatch(1);
            queue.connect((mod, key) -> {
                reports.add(key);
                if (key != 0) {
                    pressed.countDown();
                    await(gate);
                }
                return true;
            });
            queue.submit(true, tx -> typer.type("abc", tx), results::add);
            queue.submit(false, tx -> tx.shortcut(0, 40), results::add);
            await(pressed);
            List<Integer> next = new ArrayList<>();
            queue.connect((mod, key) -> next.add(key));
            gate.countDown();
            queue.submit(false, tx -> tx.shortcut(0, 9), results::add);
            consume();
            check(reports.subList(9, reports.size()).equals(List.of(0, 0, 0, 4, 0)));
            check(next.equals(List.of(0, 9, 0)) && results.size() == 3);

            // Cancel after key-down, then check failed presses are also released.
            CountDownLatch held = new CountDownLatch(1);
            queue.connect((mod, key) -> {
                next.add(key);
                if (key == 4) {
                    held.countDown();
                    await(resume);
                }
                if (key == 7) throw new SecurityException();
                return true;
            });
            queue.submit(true, tx -> typer.type("abc", tx), results::add);
            await(held);
            // A click during text must never move the remainder into another field.
            List<Integer> buttons = new ArrayList<>();
            PointerController pointer = new PointerController(new HoldState(), queue::typing,
                    () -> buttons.add(-1), (x, y, wheel, mask) -> buttons.add(mask));
            check(!pointer.click(HidMouseSender.BUTTON_LEFT) && buttons.equals(List.of(-1)));
            queue.cancel();
            resume.countDown();
            check(!queue.typing());
            check(pointer.click(HidMouseSender.BUTTON_LEFT) && buttons.equals(List.of(-1, 1, 0)));
            queue.submit(false, tx -> tx.shortcut(0, 7), results::add);
            consume();
            check(!results.get(3) && !next.contains(5) && next.get(next.size() - 1) == 0);
            // Fail a press while Enter is already queued. The first release also fails.
            List<Integer> failed = new ArrayList<>();
            queue.connect((mod, key) -> {
                failed.add(key);
                if (key == 8) {
                    await(fail);
                    return false;
                }
                return failed.size() != 3;
            });
            check(queue.submit(false, tx -> tx.shortcut(0, 8), results::add));
            check(queue.submit(false, tx -> tx.shortcut(0, 40), results::add));
            fail.countDown();
            consume();
            check(!results.get(4));
            queue.disconnect(() -> results.add(true));
            consume();
            check(failed.subList(0, 4).equals(List.of(0, 8, 0, 0)));
            check(!failed.contains(40) && results.size() == 6);
            check(!queue.submit(true, tx -> true, results::add));
        } finally {
            gate.countDown();
            resume.countDown();
            fail.countDown();
            queue.close(null);
        }
    }

    private void consume() throws Exception {
        Runnable event = ui.poll(4, TimeUnit.SECONDS);
        check(event != null);
        event.run();
    }

    private static void await(CountDownLatch latch) {
        try {
            check(latch.await(4, TimeUnit.SECONDS));
        } catch (InterruptedException interrupted) {
            throw new AssertionError(interrupted);
        }
    }

    private static void check(boolean value) {
        if (!value) throw new AssertionError("unexpected queue state or report order");
    }
}
