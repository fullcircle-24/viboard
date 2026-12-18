package dev.viboard.app.input;

import dev.viboard.app.hid.HidMouseSender;

public final class PointerReleaseGuardProbe {
    public static void main(String[] args) {
        assertSentReleaseClearsTrackedButton();
        assertUnavailableCreatesPendingRelease();
        assertAppStateCanCreatePendingRelease();
        assertFailedSafetyReleaseStaysPending();
        System.out.println("PointerReleaseGuardProbe passed");
    }

    private static void assertSentReleaseClearsTrackedButton() {
        PointerReleaseGuard guard = new PointerReleaseGuard(HidMouseSender.BUTTON_LEFT);
        guard.recordSentButtons(HidMouseSender.BUTTON_LEFT);
        assertTrue(guard.buttonMayBeDown(), "left button should be tracked after press");
        guard.recordSentButtons(0);
        assertFalse(guard.buttonMayBeDown(), "all-up report clears tracked button");
        assertFalse(guard.markSendUnavailable(false), "no pending release after confirmed all-up");
    }

    private static void assertUnavailableCreatesPendingRelease() {
        PointerReleaseGuard guard = new PointerReleaseGuard(HidMouseSender.BUTTON_LEFT);
        guard.recordSentButtons(HidMouseSender.BUTTON_LEFT);
        assertTrue(guard.markSendUnavailable(false), "disconnect after press needs safety release");
        assertTrue(guard.needsSafetyRelease(), "pending safety release should be set");
        assertFalse(guard.buttonMayBeDown(), "local tracked state is cleared while waiting for reconnect");
        guard.recordSafetyReleaseResult(true);
        assertFalse(guard.needsSafetyRelease(), "successful safety release clears pending state");
    }

    private static void assertAppStateCanCreatePendingRelease() {
        PointerReleaseGuard guard = new PointerReleaseGuard(HidMouseSender.BUTTON_LEFT);
        assertTrue(guard.markSendUnavailable(true), "app drag state should force safety release");
        assertTrue(guard.needsSafetyRelease(), "app drag state creates pending release");
    }

    private static void assertFailedSafetyReleaseStaysPending() {
        PointerReleaseGuard guard = new PointerReleaseGuard(HidMouseSender.BUTTON_LEFT);
        guard.markSendUnavailable(true);
        guard.recordSafetyReleaseResult(false);
        assertTrue(guard.needsSafetyRelease(), "failed release remains pending");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionError(message);
        }
    }

    private PointerReleaseGuardProbe() {
    }
}
