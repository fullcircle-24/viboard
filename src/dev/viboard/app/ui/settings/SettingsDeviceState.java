package dev.viboard.app.ui.settings;

import dev.viboard.app.bluetooth.ConnectionDiagnostics;
import dev.viboard.app.diagnostics.HidDiagnostics;

public final class SettingsDeviceState {
    private final String connectionTitle;
    private final String hostLabel;
    private final String phoneName;
    private final String keyboardPresetText;
    private final String registeredText;
    private final String keyboardText;
    private final String mouseText;
    private final String lastReportText;
    private final boolean reconnectEnabled;
    private final boolean disconnectEnabled;
    private final boolean testKeyEnabled;
    private final boolean testClickEnabled;
    private final boolean testMoveEnabled;
    private final boolean connectedVisual;

    private SettingsDeviceState(
            String connectionTitle,
            String hostLabel,
            String phoneName,
            String keyboardPresetText,
            String registeredText,
            String keyboardText,
            String mouseText,
            String lastReportText,
            boolean reconnectEnabled,
            boolean disconnectEnabled,
            boolean testKeyEnabled,
            boolean testClickEnabled,
            boolean testMoveEnabled,
            boolean connectedVisual) {
        this.connectionTitle = safe(connectionTitle, "HID idle");
        this.hostLabel = safe(hostLabel, "No host paired");
        this.phoneName = safe(phoneName, "Android phone");
        this.keyboardPresetText = safe(keyboardPresetText, "Mac shortcuts");
        this.registeredText = safe(registeredText, "Waiting");
        this.keyboardText = safe(keyboardText, "Waiting");
        this.mouseText = safe(mouseText, "Waiting");
        this.lastReportText = safe(lastReportText, "None");
        this.reconnectEnabled = reconnectEnabled;
        this.disconnectEnabled = disconnectEnabled;
        this.testKeyEnabled = testKeyEnabled;
        this.testClickEnabled = testClickEnabled;
        this.testMoveEnabled = testMoveEnabled;
        this.connectedVisual = connectedVisual;
    }

    public static SettingsDeviceState initial() {
        return new SettingsDeviceState(
                "HID idle",
                "No host paired",
                "Android phone",
                "Mac shortcuts",
                "Waiting",
                "Waiting",
                "Waiting",
                "None",
                false,
                false,
                false,
                false,
                false,
                false);
    }

    public static SettingsDeviceState from(
            String hostLabel,
            String phoneName,
            HidDiagnostics diagnostics,
            ConnectionDiagnostics connection,
            boolean canSendReports,
            long nowMs) {
        return from(
                canSendReports ? "Connected" : hostLabel,
                hostLabel,
                phoneName,
                "Mac shortcuts",
                diagnostics,
                connection,
                canSendReports,
                nowMs);
    }

    public static SettingsDeviceState from(
            String connectionTitle,
            String hostLabel,
            String phoneName,
            HidDiagnostics diagnostics,
            ConnectionDiagnostics connection,
            boolean canSendReports,
            long nowMs) {
        return from(
                connectionTitle,
                hostLabel,
                phoneName,
                "Mac shortcuts",
                diagnostics,
                connection,
                canSendReports,
                nowMs);
    }

    public static SettingsDeviceState from(
            String connectionTitle,
            String hostLabel,
            String phoneName,
            String keyboardPresetText,
            HidDiagnostics diagnostics,
            ConnectionDiagnostics connection,
            boolean canSendReports,
            long nowMs) {
        HidDiagnostics safeDiagnostics = diagnostics == null ? HidDiagnostics.initial() : diagnostics;
        boolean registered = safeDiagnostics.registered();
        boolean keyboardReady = safeDiagnostics.keyboardReady();
        boolean mouseReady = safeDiagnostics.mouseReady();
        return new SettingsDeviceState(
                connectionTitle,
                hostLabel,
                phoneName,
                keyboardPresetText,
                registered ? "Ready" : "Waiting",
                keyboardReady ? "Online" : "Waiting",
                mouseReady ? "Online" : "Waiting",
                reportStatus(safeDiagnostics),
                connection != null && connection.canReconnect(),
                connection != null && connection.hasActiveHost(),
                canSendReports && keyboardReady,
                canSendReports && mouseReady,
                canSendReports && mouseReady,
                canSendReports);
    }

    private static String reportStatus(HidDiagnostics diagnostics) {
        switch (diagnostics.lastReportKind()) {
            case KEYBOARD: return diagnostics.lastReportSucceeded() ? "Keyboard · Sent" : "Keyboard · Failed";
            case MOUSE: return diagnostics.lastReportSucceeded() ? "Mouse · Sent" : "Mouse · Failed";
            default: return "None";
        }
    }

    public String connectionTitle() {
        return connectionTitle;
    }

    public String hostLabel() {
        return hostLabel;
    }

    public String phoneName() {
        return phoneName;
    }

    public String keyboardPresetText() {
        return keyboardPresetText;
    }

    public String registeredText() {
        return registeredText;
    }

    public String keyboardText() {
        return keyboardText;
    }

    public String mouseText() {
        return mouseText;
    }

    public String lastReportText() {
        return lastReportText;
    }

    public boolean reconnectEnabled() {
        return reconnectEnabled;
    }

    public boolean disconnectEnabled() {
        return disconnectEnabled;
    }

    public boolean testKeyEnabled() {
        return testKeyEnabled;
    }

    public boolean testClickEnabled() {
        return testClickEnabled;
    }

    public boolean testMoveEnabled() {
        return testMoveEnabled;
    }

    public boolean connectedVisual() {
        return connectedVisual;
    }

    private static String safe(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value;
    }
}
