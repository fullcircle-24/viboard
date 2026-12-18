package dev.viboard.app.diagnostics;

import dev.viboard.app.bluetooth.ConnectionDiagnostics;

public final class HidDiagnostics {
    public enum ReportKind {
        NONE("none"),
        KEYBOARD("keyboard"),
        MOUSE("mouse");

        private final String label;

        ReportKind(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    private final boolean profileReady;
    private final boolean appRegistered;
    private final boolean hostConnected;
    private final boolean keyboardReportShapeValid;
    private final boolean mouseReportShapeValid;
    private final ReportKind lastReportKind;
    private final String lastReportLabel;
    private final boolean lastReportSucceeded;
    private final long lastReportAtMs;

    private HidDiagnostics(
            boolean profileReady,
            boolean appRegistered,
            boolean hostConnected,
            boolean keyboardReportShapeValid,
            boolean mouseReportShapeValid,
            ReportKind lastReportKind,
            String lastReportLabel,
            boolean lastReportSucceeded,
            long lastReportAtMs) {
        this.profileReady = profileReady;
        this.appRegistered = appRegistered;
        this.hostConnected = hostConnected;
        this.keyboardReportShapeValid = keyboardReportShapeValid;
        this.mouseReportShapeValid = mouseReportShapeValid;
        this.lastReportKind = lastReportKind;
        this.lastReportLabel = safeText(lastReportLabel, "None");
        this.lastReportSucceeded = lastReportSucceeded;
        this.lastReportAtMs = lastReportAtMs;
    }

    public static HidDiagnostics initial() {
        return new HidDiagnostics(
                false,
                false,
                false,
                false,
                false,
                ReportKind.NONE,
                "None",
                false,
                0L);
    }

    public HidDiagnostics withConnection(
            ConnectionDiagnostics connection,
            boolean keyboardReportShapeValid,
            boolean mouseReportShapeValid) {
        if (connection == null) {
            return new HidDiagnostics(
                    false,
                    false,
                    false,
                    keyboardReportShapeValid,
                    mouseReportShapeValid,
                    lastReportKind,
                    lastReportLabel,
                    lastReportSucceeded,
                    lastReportAtMs);
        }
        return new HidDiagnostics(
                connection.profileReady(),
                connection.appRegistered(),
                connection.hasActiveHost(),
                keyboardReportShapeValid,
                mouseReportShapeValid,
                lastReportKind,
                lastReportLabel,
                lastReportSucceeded,
                lastReportAtMs);
    }

    public HidDiagnostics recordKeyboard(String label, boolean succeeded, long nowMs) {
        return recordReport(ReportKind.KEYBOARD, label, succeeded, nowMs);
    }

    public HidDiagnostics recordMouse(String label, boolean succeeded, long nowMs) {
        return recordReport(ReportKind.MOUSE, label, succeeded, nowMs);
    }

    public HidDiagnostics recordReport(
            ReportKind kind,
            String label,
            boolean succeeded,
            long nowMs) {
        return new HidDiagnostics(
                profileReady,
                appRegistered,
                hostConnected,
                keyboardReportShapeValid,
                mouseReportShapeValid,
                kind == null ? ReportKind.NONE : kind,
                label,
                succeeded,
                Math.max(0L, nowMs));
    }

    public boolean registered() {
        return appRegistered;
    }

    public boolean keyboardReady() {
        return profileReady && appRegistered && keyboardReportShapeValid;
    }

    public boolean mouseReady() {
        return profileReady && appRegistered && mouseReportShapeValid;
    }

    public boolean hostConnected() {
        return hostConnected;
    }

    public ReportKind lastReportKind() {
        return lastReportKind;
    }

    public boolean lastReportAttempted() {
        return lastReportKind != ReportKind.NONE;
    }

    public boolean lastReportSucceeded() {
        return lastReportAttempted() && lastReportSucceeded;
    }

    public String lastReportSummary(long nowMs) {
        return lastReportText(nowMs);
    }

    public String statusText(long nowMs) {
        return "Registered: " + yesNo(appRegistered)
                + "\nKeyboard: " + readinessText(keyboardReportShapeValid)
                + "\nMouse: " + readinessText(mouseReportShapeValid)
                + "\nHost: " + (hostConnected ? "connected" : "not connected")
                + "\nLast report: " + lastReportText(nowMs);
    }

    private String readinessText(boolean reportShapeValid) {
        if (!profileReady) {
            return "waiting for HID profile";
        }
        if (!appRegistered) {
            return "waiting for registration";
        }
        if (!reportShapeValid) {
            return "invalid report buffer";
        }
        return "ready";
    }

    private String lastReportText(long nowMs) {
        if (!lastReportAttempted()) {
            return "None";
        }
        long ageMs = Math.max(0L, nowMs - lastReportAtMs);
        return lastReportKind.label()
                + " "
                + lastReportLabel
                + " "
                + (lastReportSucceeded ? "ok" : "failed")
                + " ("
                + ageMs
                + "ms ago)";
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
