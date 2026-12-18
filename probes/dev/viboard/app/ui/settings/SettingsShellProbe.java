package dev.viboard.app.ui.settings;

import dev.viboard.app.bluetooth.ConnectionDiagnostics;
import dev.viboard.app.diagnostics.HidDiagnostics;

public final class SettingsShellProbe {
    public static void main(String[] args) {
        SettingsShellModel.Tab[] tabs = SettingsShellModel.visibleTabs();
        assertEquals(4, tabs.length, "device, keys, trackball, display");
        assertEquals(SettingsShellModel.Tab.TRACKBALL, tabs[2], "trackball tab");
        assertEquals(SettingsShellModel.Tab.APP, tabs[3], "display tab");
        assertEquals("zh", SettingsAppAction.selectLanguage("zh").id(), "Chinese setting");
        assertEquals("warm_code", SettingsAppAction.selectTheme("warm_code").id(), "theme setting");
        assertDeviceStateActions();
        System.out.println("SettingsShellProbe passed");
    }

    private static void assertDeviceStateActions() {
        ConnectionDiagnostics connected = new ConnectionDiagnostics(true, true, "Workstation", null, "None");
        HidDiagnostics readyDiagnostics = HidDiagnostics.initial()
                .withConnection(connected, true, true)
                .recordMouse("test move right", true, 1000L);
        SettingsDeviceState connectedState = SettingsDeviceState.from(
                "Workstation",
                "Android-Phone-A",
                readyDiagnostics,
                connected,
                true,
                1010L);
        assertEquals("Ready", connectedState.registeredText(), "registered text");
        assertEquals("Online", connectedState.keyboardText(), "keyboard text");
        assertEquals("Online", connectedState.mouseText(), "mouse text");
        assertEquals("Connected", connectedState.connectionTitle(), "connected title");
        assertEquals("Mac shortcuts", connectedState.keyboardPresetText(), "keyboard preset fallback");
        assertTrue(connectedState.connectedVisual(), "connected visual");
        assertTrue(connectedState.disconnectEnabled(), "disconnect enabled");
        assertFalse(connectedState.reconnectEnabled(), "reconnect disabled while connected");
        assertTrue(connectedState.testKeyEnabled(), "test key enabled");
        assertTrue(connectedState.testClickEnabled(), "test click enabled");
        assertTrue(connectedState.testMoveEnabled(), "test move enabled");
        assertEquals("Mouse · Sent", connectedState.lastReportText(), "only type and outcome");
        ConnectionDiagnostics reconnectable = new ConnectionDiagnostics(true, true, null, "Workstation", "None");
        SettingsDeviceState reconnectState = SettingsDeviceState.from(
                "HID disconnected",
                "Profile ready",
                "Android-Phone-B",
                readyDiagnostics.withConnection(reconnectable, true, true),
                reconnectable,
                false,
                1010L);
        assertEquals("HID disconnected", reconnectState.connectionTitle(), "disconnected title");
        assertFalse(reconnectState.connectedVisual(), "disconnected visual");
        assertTrue(reconnectState.reconnectEnabled(), "reconnect enabled");
        assertFalse(reconnectState.disconnectEnabled(), "disconnect disabled");
        assertFalse(reconnectState.testMoveEnabled(), "test disabled without send");
    }

    private static void assertEquals(Object expected, Object actual, String label) {
        if (!expected.equals(actual)) throw new AssertionError(label + ": " + actual);
    }

    private static void assertTrue(boolean value, String label) {
        if (!value) throw new AssertionError(label);
    }

    private static void assertFalse(boolean value, String label) {
        if (value) throw new AssertionError(label);
    }
}
