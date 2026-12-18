package dev.viboard.app;

import android.os.Build;

import dev.viboard.app.bluetooth.ConnectionDiagnostics;
import dev.viboard.app.bluetooth.ConnectionState;
import dev.viboard.app.bluetooth.HidConnectionManager;
import dev.viboard.app.diagnostics.HidDiagnostics;
import dev.viboard.app.hid.HidKeyboardSender;
import dev.viboard.app.hid.HidMouseSender;
import dev.viboard.app.hid.HidReports;
import dev.viboard.app.profile.HostProfileDefaults;
import dev.viboard.app.ui.settings.PairingHostsState;
import dev.viboard.app.ui.settings.SettingsDeviceState;
import dev.viboard.app.ui.settings.SettingsShellView;

import java.util.Locale;

/** Builds the two device settings screens from the same live HID state. */
final class DeviceStatusPresenter {
    private final HostDirectory hosts;
    private final HidKeyboardSender keyboardSender;
    private final HidMouseSender mouseSender;
    private HidDiagnostics hidDiagnostics = HidDiagnostics.initial();

    DeviceStatusPresenter(HostDirectory hosts, HidKeyboardSender keyboard, HidMouseSender mouse) {
        this.hosts = hosts;
        keyboardSender = keyboard;
        mouseSender = mouse;
    }

    void keyboard(String label, boolean ok) {
        hidDiagnostics = hidDiagnostics.recordKeyboard(label, ok, System.currentTimeMillis());
    }

    void mouse(String label, boolean ok) {
        hidDiagnostics = hidDiagnostics.recordMouse(label, ok, System.currentTimeMillis());
    }

    void render(SettingsShellView settings, HidConnectionManager manager, String profileId) {
        ConnectionState state = manager.connectionState();
        ConnectionDiagnostics connection = manager.diagnostics();
        HidDiagnostics diagnostics = hidDiagnostics.withConnection(
                connection, isKeyboardReportShapeValid(), isMouseReportShapeValid());
        String preset = HostProfileDefaults.WINDOWS_ID.equals(profileId)
                ? "Win/Linux shortcuts" : "Mac shortcuts";
        settings.setDeviceState(SettingsDeviceState.from(
                settingsConnectionTitle(state), compactConnectionText(state), Build.MODEL,
                preset, diagnostics, connection, state.canSendReports(), System.currentTimeMillis()));
        boolean ready = connection != null && connection.profileReady() && connection.appRegistered();
        settings.setPairingHostsState(PairingHostsState.of(
                ready ? "HID service ready" : settingsConnectionTitle(state),
                "Bluetooth HID keyboard + mouse",
                diagnostics.registered() ? "Ready" : "Waiting",
                diagnostics.keyboardReady() ? "Online" : "Waiting",
                diagnostics.mouseReady() ? "Online" : "Waiting",
                pairingDiagnosticText(state), ready,
                hosts.pairingHostItems(connection, state, manager.hostDevice())));
    }

    private String compactConnectionText(ConnectionState state) {
        if (state == null) {
            return "No host";
        }
        // Keep complete status messages intact for translation. Only parse host labels.
        if (state.title().equals(state.detail())) {
            return state.title();
        }
        if (state.kind() == ConnectionState.Kind.CONNECTED
                || state.kind() == ConnectionState.Kind.REGISTERED
                || state.kind() == ConnectionState.Kind.CONNECTING
                || state.kind() == ConnectionState.Kind.DISCONNECTED) {
            String detail = state.detail();
            String hostName = hostNameFromConnectionDetail(detail);
            if (hostName != null) {
                return hostName;
            }
        }
        return state.title();
    }

    private String hostNameFromConnectionDetail(String detail) {
        if (detail == null) {
            return null;
        }
        String value = detail.trim();
        if (value.startsWith("Disconnecting ")) {
            value = value.substring("Disconnecting ".length()).trim();
        }
        if (value.startsWith("Connecting ")) {
            value = value.substring("Connecting ".length()).trim();
        }
        if (value.endsWith(".")) {
            value = value.substring(0, value.length() - 1).trim();
        }
        if (isConnectionStatusDetail(value)) {
            return null;
        }
        int addressStart = value.indexOf(" [");
        if (addressStart > 0) {
            return value.substring(0, addressStart).trim();
        }
        return value.length() == 0 ? null : value;
    }

    private boolean isConnectionStatusDetail(String value) {
        if (value == null || value.length() == 0) {
            return true;
        }
        String lower = value.toLowerCase(Locale.US);
        return lower.contains("bonded computer")
                || lower.contains("bluetooth connect permission")
                || lower.contains("bluetooth hid_device profile")
                || lower.contains("hid app registration")
                || lower.contains("reports can be sent")
                || lower.contains("no connect attempt")
                || lower.contains("waiting")
                || lower.contains("turn on bluetooth")
                || lower.contains("permission required")
                || lower.contains("profile unavailable")
                || lower.contains("registration failed")
                || lower.contains("connect timed out")
                || lower.contains("connect failed");
    }

    private String pairingDiagnosticText(ConnectionState state) {
        if (state == null) {
            return "No connect attempt yet.";
        }
        String detail = state.detail() == null ? "" : state.detail();
        if (detail.isEmpty() || detail.equals(state.title())) {
            return state.title();
        }
        return state.title() + ": " + detail;
    }

    private String settingsConnectionTitle(ConnectionState state) {
        if (state == null) {
            return "HID idle";
        }
        return state.canSendReports() ? "Connected" : state.title();
    }

    private boolean isKeyboardReportShapeValid() {
        byte[] report = keyboardSender.currentReport();
        return report != null && report.length == HidReports.KEYBOARD_REPORT_SIZE;
    }

    private boolean isMouseReportShapeValid() {
        byte[] report = mouseSender.currentReport();
        return report != null && report.length == HidReports.MOUSE_REPORT_SIZE;
    }
}
