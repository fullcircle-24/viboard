package dev.viboard.app.input;

public final class PointerReleaseGuard {
    private final int trackedButtonMask;
    private boolean buttonMayBeDown;
    private boolean pendingSafetyRelease;

    public PointerReleaseGuard(int trackedButtonMask) {
        this.trackedButtonMask = trackedButtonMask;
    }

    public void recordSentButtons(int buttons) {
        buttonMayBeDown = (buttons & trackedButtonMask) != 0;
        if (!buttonMayBeDown && pendingSafetyRelease && buttons == 0) {
            pendingSafetyRelease = false;
        }
    }

    public boolean markSendUnavailable(boolean appStateSaysButtonDown) {
        if (!buttonMayBeDown && !appStateSaysButtonDown) {
            return false;
        }
        buttonMayBeDown = false;
        pendingSafetyRelease = true;
        return true;
    }

    public boolean needsSafetyRelease() {
        return pendingSafetyRelease;
    }

    public void recordSafetyReleaseResult(boolean sent) {
        if (sent) {
            pendingSafetyRelease = false;
            buttonMayBeDown = false;
        }
    }

    public boolean buttonMayBeDown() {
        return buttonMayBeDown;
    }
}
