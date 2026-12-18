package dev.viboard.app.bluetooth;

import java.util.ArrayList;
import java.util.List;

public final class BluetoothPermissionPolicy {
    public static final String BLUETOOTH_CONNECT = "android.permission.BLUETOOTH_CONNECT";
    public static final String BLUETOOTH_SCAN = "android.permission.BLUETOOTH_SCAN";
    public static final String BLUETOOTH_ADVERTISE = "android.permission.BLUETOOTH_ADVERTISE";
    public static final String POST_NOTIFICATIONS = "android.permission.POST_NOTIFICATIONS";
    private static final int PERMISSION_GRANTED = 0;

    public static List<String> deniedRequiredPermissions(String[] permissions, int[] grantResults) {
        List<String> denied = new ArrayList<>();
        if (permissions == null || grantResults == null) {
            return denied;
        }
        int count = Math.min(permissions.length, grantResults.length);
        for (int i = 0; i < count; i++) {
            if (grantResults[i] != PERMISSION_GRANTED && isRequiredBluetoothPermission(permissions[i])) {
                denied.add(permissions[i]);
            }
        }
        return denied;
    }

    public static boolean isRequiredBluetoothPermission(String permission) {
        return BLUETOOTH_CONNECT.equals(permission)
                || BLUETOOTH_SCAN.equals(permission)
                || BLUETOOTH_ADVERTISE.equals(permission);
    }

    public static String summary(List<String> permissions) {
        if (permissions == null || permissions.isEmpty()) {
            return "Bluetooth permissions are ready.";
        }
        StringBuilder builder = new StringBuilder("Required Bluetooth permissions: ");
        for (int i = 0; i < permissions.size(); i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(label(permissions.get(i)));
        }
        return builder.append('.').toString();
    }

    private static String label(String permission) {
        if (BLUETOOTH_CONNECT.equals(permission)) {
            return "Connect";
        }
        if (BLUETOOTH_SCAN.equals(permission)) {
            return "Scan";
        }
        if (BLUETOOTH_ADVERTISE.equals(permission)) {
            return "Advertise";
        }
        if (POST_NOTIFICATIONS.equals(permission)) {
            return "Notifications";
        }
        if (permission == null || permission.length() == 0) {
            return "Unknown";
        }
        int dot = permission.lastIndexOf('.');
        return dot >= 0 ? permission.substring(dot + 1) : permission;
    }

    private BluetoothPermissionPolicy() {
    }
}
