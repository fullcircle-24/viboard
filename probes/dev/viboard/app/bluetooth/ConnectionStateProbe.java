package dev.viboard.app.bluetooth;

import java.util.List;

public final class ConnectionStateProbe {
    public static void main(String[] args) {
        assertPermissionStatesDoNotSend();
        assertDegradedRuntimeStatesDoNotSend();
        assertNotificationDenialDoesNotBlockHid();
        System.out.println("ConnectionStateProbe passed");
    }

    private static void assertPermissionStatesDoNotSend() {
        ConnectionState required = ConnectionState.permissionRequired("Need connect.");
        assertEquals(ConnectionState.Kind.PERMISSION_REQUIRED, required.kind(), "required kind");
        assertEquals("Permission required", required.title(), "required title");
        assertFalse(required.canSendReports(), "required cannot send");

        ConnectionState denied = ConnectionState.permissionDenied("Required Bluetooth permissions: Connect.");
        assertEquals(ConnectionState.Kind.PERMISSION_DENIED, denied.kind(), "denied kind");
        assertContains(denied.statusText(), "Connect", "denied detail");
        assertFalse(denied.canSendReports(), "denied cannot send");
    }

    private static void assertDegradedRuntimeStatesDoNotSend() {
        assertEquals(ConnectionState.Kind.BLUETOOTH_OFF,
                ConnectionState.bluetoothOff().kind(),
                "bluetooth off kind");
        assertFalse(ConnectionState.bluetoothOff().canSendReports(), "bluetooth off cannot send");
        assertEquals(ConnectionState.Kind.ADAPTER_UNAVAILABLE,
                ConnectionState.adapterUnavailable().kind(),
                "adapter unavailable kind");
        ConnectionState timeout = ConnectionState.profileTimeout();
        assertEquals(ConnectionState.Kind.PROFILE_TIMEOUT, timeout.kind(), "timeout is transient");
        assertFalse(timeout.canSendReports(), "profile timeout cannot send");
        assertContains(timeout.statusText(), "timed out", "profile timeout title");
        assertEquals(ConnectionState.Kind.HID_UNSUPPORTED,
                ConnectionState.hidUnsupported("Profile refused.").kind(),
                "hid unsupported kind");
    }

    private static void assertNotificationDenialDoesNotBlockHid() {
        String[] permissions = {
                BluetoothPermissionPolicy.BLUETOOTH_CONNECT,
                BluetoothPermissionPolicy.POST_NOTIFICATIONS
        };
        int[] grantResults = {0, -1};
        List<String> denied = BluetoothPermissionPolicy.deniedRequiredPermissions(permissions, grantResults);
        assertTrue(denied.isEmpty(), "notification denial is optional for HID");

        int[] deniedConnect = {-1, 0};
        denied = BluetoothPermissionPolicy.deniedRequiredPermissions(permissions, deniedConnect);
        assertEquals(1, denied.size(), "connect denial count");
        assertEquals(BluetoothPermissionPolicy.BLUETOOTH_CONNECT, denied.get(0), "connect denial name");
    }

    private static void assertContains(String text, String expected, String label) {
        if (!text.contains(expected)) {
            throw new AssertionError(label + " expected to contain " + expected + " but was " + text);
        }
    }

    private static void assertEquals(Object expected, Object actual, String label) {
        if (!expected.equals(actual)) {
            throw new AssertionError(label + " expected " + expected + " but was " + actual);
        }
    }

    private static void assertFalse(boolean value, String label) {
        if (value) {
            throw new AssertionError(label);
        }
    }

    private static void assertTrue(boolean value, String label) {
        if (!value) {
            throw new AssertionError(label);
        }
    }

    private ConnectionStateProbe() {
    }
}
