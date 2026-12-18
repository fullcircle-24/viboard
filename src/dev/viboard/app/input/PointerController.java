package dev.viboard.app.input;

import java.util.function.BooleanSupplier;

import dev.viboard.app.hid.HidMouseSender;

/** UI-thread owner of mouse button transitions, including diagnostic clicks. */
public final class PointerController {
    public interface Sink {
        boolean send(int dx, int dy, int wheel, int buttons);
    }

    private final PointerReleaseGuard guard = new PointerReleaseGuard(
            HidMouseSender.BUTTON_LEFT | HidMouseSender.BUTTON_RIGHT | HidMouseSender.BUTTON_MIDDLE);
    private final HoldState hold;
    private final BooleanSupplier typing;
    private final Runnable rejected;
    private final Sink sink;

    public PointerController(HoldState hold, BooleanSupplier typing, Runnable rejected, Sink sink) {
        this.hold = hold;
        this.typing = typing;
        this.rejected = rejected;
        this.sink = sink;
    }

    public boolean click(int button) {
        if (rejectPress() || !send(0, 0, 0, button)) return false;
        return send(0, 0, 0, 0);
    }

    public boolean hold(HoldState.Action action) {
        switch (action.kind()) {
            case PRESS_LEFT:
                if (rejectPress()) {
                    hold.reset();
                    return false;
                }
                return send(0, 0, 0, HidMouseSender.BUTTON_LEFT);
            case LOCK_LEFT:
                return send(0, 0, 0, HidMouseSender.BUTTON_LEFT);
            case UNLOCK_LEFT:
            case RELEASE_LEFT:
                return send(0, 0, 0, 0);
            default:
                return true;
        }
    }

    private boolean rejectPress() {
        if (!typing.getAsBoolean()) return false;
        rejected.run();
        return true;
    }

    public boolean move(int dx, int dy, int wheel, int buttons) {
        return send(dx, dy, wheel, buttons);
    }

    private boolean send(int dx, int dy, int wheel, int buttons) {
        // Never start a new press or drag over an unconfirmed release.
        if (!flush()) {
            hold.reset();
            return false;
        }
        if (sink.send(dx, dy, wheel, buttons)) {
            guard.recordSentButtons(buttons);
            return true;
        }
        // A rejected press can still have reached the peer. Never retry the press itself.
        guard.markSendUnavailable(buttons != 0 || hold.isMouseDown());
        hold.reset();
        flush();
        return false;
    }

    public void unavailable() {
        guard.markSendUnavailable(hold.isMouseDown());
        hold.reset();
    }

    public void release() {
        unavailable();
        flush();
    }

    /** Two bounded attempts. Reconnect or the next report will retry if both fail. */
    public boolean flush() {
        for (int i = 0; i < 2 && guard.needsSafetyRelease(); i++) {
            guard.recordSafetyReleaseResult(sink.send(0, 0, 0, 0));
        }
        return !guard.needsSafetyRelease();
    }
}
