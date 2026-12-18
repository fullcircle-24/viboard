package dev.viboard.app.bluetooth;

public final class ConnectionDiagnostics {
    private final boolean profileReady;
    private final boolean appRegistered;
    private final String activeHostLabel;
    private final String reconnectTargetLabel;
    private final String lastFailure;

    public ConnectionDiagnostics(
            boolean profileReady,
            boolean appRegistered,
            String activeHostLabel,
            String reconnectTargetLabel,
            String lastFailure) {
        this.profileReady = profileReady;
        this.appRegistered = appRegistered;
        this.activeHostLabel = activeHostLabel;
        this.reconnectTargetLabel = reconnectTargetLabel;
        this.lastFailure = safeText(lastFailure, "None");
    }

    public boolean profileReady() {
        return profileReady;
    }

    public boolean appRegistered() {
        return appRegistered;
    }

    public boolean hasActiveHost() {
        return activeHostLabel != null;
    }

    public boolean canReconnect() {
        return profileReady && appRegistered && !hasActiveHost() && reconnectTargetLabel != null;
    }

    public String statusText() {
        return "Profile: " + yesNo(profileReady)
                + "\nRegistered: " + yesNo(appRegistered)
                + "\nActive host: " + safeText(activeHostLabel, "None")
                + "\nReconnect target: " + safeText(reconnectTargetLabel, "None")
                + "\nLast failure: " + lastFailure;
    }

    private String yesNo(boolean value) {
        return value ? "yes" : "no";
    }

    private static String safeText(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value;
    }
}
