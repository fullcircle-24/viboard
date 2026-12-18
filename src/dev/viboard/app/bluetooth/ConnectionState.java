package dev.viboard.app.bluetooth;

public final class ConnectionState {
    public static final String PROFILE_TIMEOUT_TITLE = "HID timed out";

    public enum Kind {
        IDLE,
        REQUESTING_PROFILE,
        PROFILE_TIMEOUT,
        PROFILE_READY,
        REGISTERED,
        CONNECTING,
        CONNECTED,
        DISCONNECTING,
        DISCONNECTED,
        PERMISSION_REQUIRED,
        PERMISSION_DENIED,
        BLUETOOTH_OFF,
        ADAPTER_UNAVAILABLE,
        HID_UNSUPPORTED,
        ERROR
    }

    private final Kind kind;
    private final String title;
    private final String detail;
    private final boolean canSendReports;

    private ConnectionState(Kind kind, String title, String detail, boolean canSendReports) {
        this.kind = kind;
        this.title = title;
        this.detail = detail;
        this.canSendReports = canSendReports;
    }

    public static ConnectionState idle() {
        return new ConnectionState(
                Kind.IDLE,
                "HID idle",
                "Register HID before sending reports.",
                false);
    }

    public static ConnectionState requestingProfile() {
        return new ConnectionState(
                Kind.REQUESTING_PROFILE,
                "Requesting HID profile",
                "Waiting for Android to provide the HID device proxy.",
                false);
    }

    public static ConnectionState profileTimeout() {
        return new ConnectionState(
                Kind.PROFILE_TIMEOUT,
                PROFILE_TIMEOUT_TITLE,
                "Android did not return the HID Device profile in time.",
                false);
    }

    public static ConnectionState profileReady() {
        return new ConnectionState(
                Kind.PROFILE_READY,
                "HID profile ready",
                "Registering the keyboard and mouse app.",
                false);
    }

    public static ConnectionState registered(String targetLabel) {
        return new ConnectionState(
                Kind.REGISTERED,
                "HID registered",
                targetOrFallback(targetLabel, "Choose a bonded computer to connect."),
                false);
    }

    public static ConnectionState connecting(String targetLabel) {
        return new ConnectionState(
                Kind.CONNECTING,
                "Connecting host",
                targetOrFallback(targetLabel, "Waiting for the host connection."),
                false);
    }

    public static ConnectionState connected(String targetLabel) {
        return new ConnectionState(
                Kind.CONNECTED,
                "HID connected",
                targetOrFallback(targetLabel, "Reports can be sent now."),
                true);
    }

    public static ConnectionState disconnecting(String label) {
        return new ConnectionState(Kind.DISCONNECTING, "Disconnecting host", label, false);
    }

    public static ConnectionState switchFailed() {
        String message = "Previous host still connected. Disconnect it and retry.";
        return new ConnectionState(Kind.DISCONNECTED, message, message, false);
    }

    public static ConnectionState connectFailed() {
        String message = "Connection failed. Retry from Paired computers.";
        return new ConnectionState(Kind.DISCONNECTED, message, message, false);
    }

    public static ConnectionState disconnected(String targetLabel) {
        return new ConnectionState(
                Kind.DISCONNECTED,
                "HID disconnected",
                targetOrFallback(targetLabel, "Reconnect the computer before sending reports."),
                false);
    }

    public static ConnectionState permissionRequired(String detail) {
        return new ConnectionState(
                Kind.PERMISSION_REQUIRED,
                "Permission required",
                safeDetail(detail, "Allow Nearby devices permissions to enable HID."),
                false);
    }

    public static ConnectionState permissionDenied(String detail) {
        return new ConnectionState(
                Kind.PERMISSION_DENIED,
                "Permission denied",
                safeDetail(detail, "Nearby devices permission is required before HID can start."),
                false);
    }

    public static ConnectionState bluetoothOff() {
        return new ConnectionState(
                Kind.BLUETOOTH_OFF,
                "Bluetooth off",
                "Turn on Bluetooth, then reopen Viboard or reconnect from Device settings.",
                false);
    }

    public static ConnectionState adapterUnavailable() {
        return new ConnectionState(
                Kind.ADAPTER_UNAVAILABLE,
                "Bluetooth unavailable",
                "This Android device does not expose a Bluetooth adapter.",
                false);
    }

    public static ConnectionState hidUnsupported(String detail) {
        return new ConnectionState(
                Kind.HID_UNSUPPORTED,
                "HID unsupported",
                safeDetail(detail, "This Android build did not provide the HID device profile."),
                false);
    }

    public static ConnectionState error(String detail) {
        return new ConnectionState(
                Kind.ERROR,
                "HID unavailable",
                safeDetail(detail, "Check Bluetooth permissions and device support."),
                false);
    }

    public Kind kind() {
        return kind;
    }

    public String title() {
        return title;
    }

    public String detail() {
        return detail;
    }

    public boolean canSendReports() {
        return canSendReports;
    }

    public String statusText() {
        return title + "\n" + detail;
    }

    private static String targetOrFallback(String targetLabel, String fallback) {
        return safeDetail(targetLabel, fallback);
    }

    private static String safeDetail(String detail, String fallback) {
        if (detail == null || detail.trim().isEmpty()) {
            return fallback;
        }
        return detail;
    }
}
