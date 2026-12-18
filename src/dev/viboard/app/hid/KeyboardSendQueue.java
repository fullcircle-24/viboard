package dev.viboard.app.hid;

import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

import dev.viboard.app.input.TextTyper;

/**
 * Calls to the queue and completions belong to the UI thread. Only the serial
 * worker sends reports. A sequence is bound to one connection for its lifetime.
 */
public final class KeyboardSendQueue {
    private static final int MAX_PENDING = 16;
    private static final int SHORTCUT_HOLD_MS = 30;

    public interface Operation {
        boolean run(Sequence sequence);
    }

    private final ExecutorService worker = Executors.newSingleThreadExecutor(
            runnable -> new Thread(runnable, "Viboard keyboard"));
    private final Executor ui;
    private Sequence current;
    private boolean closed;

    public KeyboardSendQueue(Executor ui) {
        this.ui = ui;
    }

    public void connect(TextTyper.KeyEmitter target) {
        if (closed) return;
        disconnect(null);
        current = new Sequence(target);
        Sequence connected = current;
        // Clear a possible stuck key from the previous connection before any press.
        worker.execute(() -> {
            if (connected.valid) connected.release();
        });
    }

    public boolean typing() {
        return current != null && current.textCount > 0;
    }

    public boolean submit(boolean text, Operation operation, Consumer<Boolean> completion) {
        Sequence seq = current;
        if (seq == null || !seq.valid || seq.hold != null || seq.pending >= MAX_PENDING) return false;
        schedule(seq, text, false, operation, completion);
        return true;
    }

    /** Reserve the keyboard until key-up. Never queue a hold behind a draft or a shortcut. */
    public boolean beginHold(int modifier, int usage, Consumer<Boolean> completion) {
        Sequence seq = current;
        if (seq == null || !seq.valid || seq.hold != null || seq.pending != 0
                || completion == null || !HidReports.validShortcut(modifier, usage)) return false;
        seq.hold = completion;
        schedule(seq, false, true, keys -> keys.send(modifier, usage), ok -> {
            if (!ok) completion.accept(false);
        });
        return true;
    }

    public boolean holding() {
        return current != null && current.hold != null;
    }

    public void endHold() {
        if (!holding()) return;
        Sequence seq = current;
        Consumer<Boolean> completion = seq.hold;
        seq.hold = null;
        // The worker releases any down key before running the next operation.
        schedule(seq, false, false, keys -> true, completion);
    }

    private void schedule(Sequence seq, boolean text, boolean keepDown, Operation operation,
            Consumer<Boolean> completion) {
        seq.pending++;
        if (text) seq.textCount++;
        worker.execute(() -> {
            if (!seq.valid) return;
            boolean ok = false;
            try {
                if (!seq.down || seq.release()) ok = operation.run(seq);
            } catch (RuntimeException unavailable) {
                // Invalid commands or a revoked Bluetooth permission abort this batch.
                ok = false;
            } finally {
                if (seq.down && (!keepDown || !ok)) seq.release();
            }
            if (!seq.valid) return;
            // Never follow a partial command with a queued Enter.
            if (!ok) seq.valid = false;
            boolean success = ok;
            ui.execute(() -> {
                if (current != seq) return;
                seq.pending--;
                if (text) seq.textCount--;
                if (!success) cancel();
                completion.accept(success);
            });
        });
    }

    public void cancel() {
        if (current != null && (current.hold != null || current.pending > 0 || !current.valid)) {
            connect(current.target);
        }
    }

    /** Invalidate immediately. Release on the old link before the caller tears it down. */
    public void disconnect(Runnable afterRelease) {
        Sequence previous = current;
        current = null;
        if (previous != null) previous.valid = false;
        if (closed || (previous == null && afterRelease == null)) return;
        worker.execute(() -> {
            if (previous != null && previous.down) previous.release();
            if (afterRelease != null) ui.execute(afterRelease);
        });
    }

    public void close(Runnable afterRelease) {
        if (closed) return;
        disconnect(afterRelease);
        closed = true;
        worker.shutdown();
    }

    public static final class Sequence implements TextTyper.KeyEmitter {
        private final TextTyper.KeyEmitter target;
        private volatile boolean valid = true;
        // Worker only. Failed reports can still leave the host with a pressed key.
        private boolean down = true;
        // UI thread only.
        private Consumer<Boolean> hold;
        private int pending;
        private int textCount;

        private Sequence(TextTyper.KeyEmitter target) {
            this.target = target;
        }

        @Override
        public boolean send(int modifier, int usage) {
            boolean press = modifier != 0 || usage != 0;
            if (!valid && (press || !down)) return false;
            if (press) down = true;
            try {
                boolean accepted = target.send(modifier, usage);
                if (accepted && !press) down = false;
                return accepted;
            } catch (RuntimeException disconnected) {
                return false;
            }
        }

        private boolean release() {
            for (int i = 0; i < 3; i++) {
                if (send(0, 0)) return true;
            }
            return false;
        }

        public boolean shortcut(int modifier, int usage) {
            boolean pressed = send(modifier, usage);
            if (pressed) {
                try {
                    Thread.sleep(SHORTCUT_HOLD_MS);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    pressed = false;
                }
            }
            return release() && pressed;
        }
    }
}
