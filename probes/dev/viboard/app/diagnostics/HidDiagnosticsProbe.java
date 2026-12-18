package dev.viboard.app.diagnostics;

import dev.viboard.app.bluetooth.ConnectionDiagnostics;

public final class HidDiagnosticsProbe {
    public static void main(String[] args) {
        HidDiagnostics initial = HidDiagnostics.initial();
        assertState(initial, false, false, false, HidDiagnostics.ReportKind.NONE, false);
        assertContains(initial.statusText(0L), "Registered: no");
        assertContains(initial.statusText(0L), "Last report: None");

        ConnectionDiagnostics connected = new ConnectionDiagnostics(
                true,
                true,
                "Workstation [AA:BB:CC:DD:EE:FF]",
                "Workstation [AA:BB:CC:DD:EE:FF]",
                "None");
        HidDiagnostics ready = initial.withConnection(connected, true, true);
        assertState(ready, true, true, true, HidDiagnostics.ReportKind.NONE, false);
        assertContains(ready.statusText(1000L), "Keyboard: ready");
        assertContains(ready.statusText(1000L), "Mouse: ready");

        HidDiagnostics keyboardOk = ready.recordKeyboard("modifier=2 key1=0x6", true, 1200L);
        assertState(keyboardOk, true, true, true, HidDiagnostics.ReportKind.KEYBOARD, true);
        assertContains(keyboardOk.statusText(1300L), "keyboard modifier=2 key1=0x6 ok (100ms ago)");

        HidDiagnostics mouseFail = keyboardOk.recordMouse("dx=30 dy=0 wheel=0 buttons=0", false, 1500L);
        assertState(mouseFail, true, true, true, HidDiagnostics.ReportKind.MOUSE, false);
        assertContains(mouseFail.statusText(1550L), "mouse dx=30 dy=0 wheel=0 buttons=0 failed (50ms ago)");

        ConnectionDiagnostics disconnected = new ConnectionDiagnostics(
                true,
                true,
                null,
                "Workstation [AA:BB:CC:DD:EE:FF]",
                "None");
        HidDiagnostics preservedLastReport = mouseFail.withConnection(disconnected, true, true);
        assertState(preservedLastReport, true, true, true, HidDiagnostics.ReportKind.MOUSE, false);
        assertContains(preservedLastReport.statusText(1600L), "Host: not connected");

        System.out.println(ready.statusText(1000L));
        System.out.println(keyboardOk.statusText(1300L));
        System.out.println(mouseFail.statusText(1550L));
    }

    private static void assertState(
            HidDiagnostics diagnostics,
            boolean expectedRegistered,
            boolean expectedKeyboardReady,
            boolean expectedMouseReady,
            HidDiagnostics.ReportKind expectedLastKind,
            boolean expectedLastSucceeded) {
        if (diagnostics.registered() != expectedRegistered
                || diagnostics.keyboardReady() != expectedKeyboardReady
                || diagnostics.mouseReady() != expectedMouseReady
                || diagnostics.lastReportKind() != expectedLastKind
                || diagnostics.lastReportSucceeded() != expectedLastSucceeded) {
            throw new AssertionError("Unexpected HID diagnostics state:\n" + diagnostics.statusText(0L));
        }
    }

    private static void assertContains(String text, String expected) {
        if (!text.contains(expected)) {
            throw new AssertionError("Expected to find: " + expected + "\nIn:\n" + text);
        }
    }
}
