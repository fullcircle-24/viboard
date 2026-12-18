package dev.viboard.app.bluetooth;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothHidDevice;
import android.bluetooth.BluetoothHidDeviceAppQosSettings;
import android.bluetooth.BluetoothHidDeviceAppSdpSettings;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import dev.viboard.app.hid.HidDescriptor;
import dev.viboard.app.hid.HidReports;

import java.util.concurrent.Executor;

public final class HidConnectionManager {
    private static final int MAX_REGISTER_RETRIES = 4;
    private static final long REGISTER_RETRY_DELAY_MS = 1200L;
    private static final long PROFILE_TIMEOUT_MS = 10000L;

    public interface ReportProvider {
        byte[] keyboardReport();

        byte[] mouseReport();
    }

    public interface Listener {
        void onLog(String message);

        void onAppStatusChanged(boolean registered, BluetoothDevice pluggedDevice);

        void onStateChanged(ConnectionState state);

        void onDiagnosticsChanged(ConnectionDiagnostics diagnostics);
    }

    private final Context context;
    private final BluetoothAdapter bluetoothAdapter;
    private final Executor callbackExecutor;
    private final ReportProvider reportProvider;
    private final Listener listener;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private BluetoothHidDevice hidDevice;
    private final HidHostSession<BluetoothDevice> session;
    private boolean closed;
    private int registerRetryCount;
    private byte protocolMode = BluetoothHidDevice.PROTOCOL_REPORT_MODE;
    private boolean appRegistered;
    private String lastFailure = "None";
    private ConnectionState connectionState = ConnectionState.idle();

    // Android can accept getProfileProxy but never bind the device service.
    // Only change the displayed state. A late service callback can still register HID.
    private final Runnable profileTimeout = () -> {
        if (hidDevice == null && connectionState.kind() == ConnectionState.Kind.REQUESTING_PROFILE) {
            updateConnectionState(ConnectionState.profileTimeout());
        }
    };

    private final BluetoothProfile.ServiceListener serviceListener = new BluetoothProfile.ServiceListener() {
        @Override
        public void onServiceConnected(int profile, BluetoothProfile proxy) {
            if (closed) return;
            if (profile != BluetoothProfile.HID_DEVICE) {
                log("Unexpected profile connected: " + profile);
                return;
            }
            hidDevice = (BluetoothHidDevice) proxy;
            log("HID profile proxy acquired.");
            updateConnectionState(ConnectionState.profileReady());
            registerHidApp();
        }

        @Override
        public void onServiceDisconnected(int profile) {
            if (!closed && profile == BluetoothProfile.HID_DEVICE) {
                hidDevice = null;
                session.reset();
                appRegistered = false;
                log("HID profile proxy disconnected.");
                updateConnectionState(ConnectionState.disconnected("HID profile proxy disconnected."));
            }
        }
    };

    private final BluetoothHidDevice.Callback hidCallback = new BluetoothHidDevice.Callback() {
        @Override
        public void onAppStatusChanged(BluetoothDevice pluggedDevice, boolean registered) {
            if (closed || hidDevice == null) return;
            appRegistered = registered;
            log("HID app registered = " + registered);
            if (registered) {
                registerRetryCount = 0;
                if (pluggedDevice != null) {
                    session.onState(pluggedDevice, BluetoothProfile.STATE_CONNECTED);
                } else if (!session.busy() && session.active() == null) {
                    updateConnectionState(ConnectionState.registered(null));
                }
            } else {
                session.reset();
                updateConnectionState(ConnectionState.disconnected("HID app registration cleared."));
            }
            listener.onAppStatusChanged(registered, pluggedDevice);
        }

        @Override
        public void onConnectionStateChanged(BluetoothDevice device, int state) {
            if (closed || !appRegistered || hidDevice == null) return;
            log("Host state: " + stateLabel(state));
            session.onState(device, state);
        }

        @Override
        public void onGetReport(BluetoothDevice device, byte type, byte id, int bufferSize) {
            if (hidDevice == null || device == null || closed) return;
            boolean active = device.equals(session.active());
            // A host can request reports during negotiation. Only the live host may see held keys.
            if (id == HidDescriptor.REPORT_ID_KEYBOARD
                    || (id == 0 && type == BluetoothHidDevice.REPORT_TYPE_INPUT)) {
                hidDevice.replyReport(device, type, id, active
                        ? reportProvider.keyboardReport() : new byte[HidReports.KEYBOARD_REPORT_SIZE]);
            } else if (id == HidDescriptor.REPORT_ID_MOUSE) {
                hidDevice.replyReport(device, type, id, active
                        ? reportProvider.mouseReport() : new byte[HidReports.MOUSE_REPORT_SIZE]);
            } else {
                hidDevice.reportError(device, BluetoothHidDevice.ERROR_RSP_INVALID_RPT_ID);
            }
        }

        @Override
        public void onSetReport(BluetoothDevice device, byte type, byte id, byte[] data) {
            log("SET_REPORT");
            if (hidDevice != null) {
                hidDevice.reportError(device, BluetoothHidDevice.ERROR_RSP_SUCCESS);
            }
        }

        @Override
        public void onSetProtocol(BluetoothDevice device, byte protocol) {
            log("SET_PROTOCOL");
            if (hidDevice != null) {
                if (protocol == BluetoothHidDevice.PROTOCOL_BOOT_MODE) {
                    protocolMode = BluetoothHidDevice.PROTOCOL_REPORT_MODE;
                    log("Boot protocol is unsupported.");
                    hidDevice.reportError(device, BluetoothHidDevice.ERROR_RSP_UNSUPPORTED_REQ);
                    return;
                }
                if (protocol == BluetoothHidDevice.PROTOCOL_REPORT_MODE) {
                    protocolMode = protocol;
                    hidDevice.reportError(device, BluetoothHidDevice.ERROR_RSP_SUCCESS);
                    return;
                }
                log("Unknown HID protocol requested.");
                hidDevice.reportError(device, BluetoothHidDevice.ERROR_RSP_UNSUPPORTED_REQ);
            }
        }

        @Override
        public void onInterruptData(BluetoothDevice device, byte reportId, byte[] data) {
            log("INTERRUPT_DATA");
        }

        @Override
        public void onVirtualCableUnplug(BluetoothDevice device) {
            onConnectionStateChanged(device, BluetoothProfile.STATE_DISCONNECTED);
        }
    };

    public HidConnectionManager(
            Context context,
            BluetoothAdapter bluetoothAdapter,
            Executor callbackExecutor,
            ReportProvider reportProvider,
            Listener listener) {
        this.context = context;
        this.bluetoothAdapter = bluetoothAdapter;
        this.callbackExecutor = callbackExecutor;
        this.reportProvider = reportProvider;
        this.listener = listener;
        session = new HidHostSession<>(new HidHostSession.Transport<BluetoothDevice>() {
            @Override public boolean connect(BluetoothDevice host) {
                return hidDevice != null && hidDevice.connect(host);
            }
            @Override public boolean disconnect(BluetoothDevice host) {
                return hidDevice != null && hidDevice.disconnect(host);
            }
            @Override public int state(BluetoothDevice host) {
                return hidDevice == null ? -1 : hidDevice.getConnectionState(host);
            }
        }, this::stateDeviceLabel, state -> {
            if (state.kind() == ConnectionState.Kind.DISCONNECTED && state.title().equals(state.detail())) {
                lastFailure = state.detail();
            } else if (state.canSendReports()) {
                lastFailure = "None";
            }
            updateConnectionState(state);
        }, mainHandler::postDelayed, android.os.SystemClock::elapsedRealtime);
    }

    public void requestProfileProxy() {
        if (closed || connectionState.kind() == ConnectionState.Kind.REQUESTING_PROFILE) return;
        if (bluetoothAdapter == null) {
            log("No Bluetooth adapter.");
            updateFailureState(ConnectionState.adapterUnavailable());
            return;
        }
        if (!bluetoothAdapter.isEnabled()) {
            log("Bluetooth is disabled.");
            updateFailureState(ConnectionState.bluetoothOff());
            return;
        }
        if (hidDevice != null) {
            log("HID profile proxy already acquired.");
            if (!appRegistered) {
                registerRetryCount = 0;
                updateConnectionState(ConnectionState.profileReady());
                registerHidApp();
                return;
            }
            updateConnectionState(currentOperationalState());
            return;
        }
        updateConnectionState(ConnectionState.requestingProfile());
        log("Requesting HID_DEVICE profile proxy...");
        boolean requested = bluetoothAdapter.getProfileProxy(
                context,
                serviceListener,
                BluetoothProfile.HID_DEVICE);
        log("getProfileProxy returned " + requested + ".");
        if (!requested) {
            updateFailureState(ConnectionState.hidUnsupported("Android refused the HID profile proxy request."));
        }
    }

    public void reportPermissionRequired(String detail) {
        log("Bluetooth permission required.");
        updateFailureState(ConnectionState.permissionRequired(detail));
    }

    public void reportPermissionDenied(String detail) {
        log("Bluetooth permission denied.");
        updateFailureState(ConnectionState.permissionDenied(detail));
    }

    public void connectHost(BluetoothDevice device) {
        if (device == null) {
            log("Cannot connect: host device is null.");
            updateFailureState("Host device is null.");
            return;
        }
        if (closed) return;
        if (hidDevice == null || !appRegistered) {
            updateFailureState("Register HID before connecting a host.");
            return;
        }
        if (device.equals(session.active())) {
            updateConnectionState(currentOperationalState());
            return;
        }
        session.select(device);
    }

    public void disconnectHost() {
        session.disconnect();
    }

    public boolean busy() {
        return session.busy();
    }

    public void reconnectLastHost() {
        if (session.last() != null && !busy()) connectHost(session.last());
    }

    public boolean canSend(boolean logFailure) {
        if (!connectionState.canSendReports() || hidDevice == null || session.active() == null) {
            if (logFailure) {
                log("No connected HID host yet.");
            }
            return false;
        }
        return true;
    }

    public ConnectionState connectionState() {
        return connectionState;
    }

    public ConnectionDiagnostics diagnostics() {
        return new ConnectionDiagnostics(
                hidDevice != null,
                appRegistered,
                stateDeviceLabel(session.active()),
                busy() ? null : stateDeviceLabel(session.last()),
                lastFailure);
    }

    public BluetoothHidDevice hidDevice() {
        return hidDevice;
    }

    public BluetoothDevice hostDevice() {
        return session.active();
    }

    public BluetoothDevice lastHostDevice() {
        return session.last();
    }

    public void close() {
        closed = true;
        session.reset();
        mainHandler.removeCallbacksAndMessages(null);
        if (bluetoothAdapter == null || hidDevice == null) {
            return;
        }
        try {
            hidDevice.unregisterApp();
            bluetoothAdapter.closeProfileProxy(BluetoothProfile.HID_DEVICE, hidDevice);
        } catch (Throwable ignored) {
            // Best effort cleanup for a spike app.
        }
    }

    private void registerHidApp() {
        if (hidDevice == null) {
            log("Cannot register: HID proxy is null.");
            updateFailureState("Cannot register: HID proxy is null.");
            return;
        }
        if (appRegistered) {
            log("HID app is already registered.");
            updateConnectionState(currentOperationalState());
            return;
        }
        BluetoothHidDeviceAppSdpSettings sdp = new BluetoothHidDeviceAppSdpSettings(
                "Viboard",
                "Viboard Bluetooth HID Keyboard + Mouse",
                "Viboard",
                BluetoothHidDevice.SUBCLASS1_COMBO,
                HidDescriptor.KEYBOARD_MOUSE_DESCRIPTOR);
        BluetoothHidDeviceAppQosSettings qosOut = new BluetoothHidDeviceAppQosSettings(
                BluetoothHidDeviceAppQosSettings.SERVICE_BEST_EFFORT,
                800,
                9,
                0,
                11250,
                BluetoothHidDeviceAppQosSettings.MAX);
        boolean ok = hidDevice.registerApp(sdp, null, qosOut, callbackExecutor, hidCallback);
        log("registerApp returned " + ok + ".");
        if (!ok) {
            lastFailure = "Android rejected HID app registration.";
            updateConnectionState(ConnectionState.profileReady());
            scheduleRegisterRetry();
        }
    }

    private void scheduleRegisterRetry() {
        if (registerRetryCount >= MAX_REGISTER_RETRIES) {
            log("HID app registration retry limit reached.");
            return;
        }
        registerRetryCount++;
        long delayMs = REGISTER_RETRY_DELAY_MS * registerRetryCount;
        log("Scheduling HID app registration retry " + registerRetryCount + " in " + delayMs + "ms.");
        mainHandler.postDelayed(() -> {
            if (hidDevice != null && !appRegistered) {
                registerHidApp();
            }
        }, delayMs);
    }

    private void log(String message) {
        listener.onLog(message);
    }

    private void updateConnectionState(ConnectionState state) {
        if (connectionState.kind() == ConnectionState.Kind.REQUESTING_PROFILE) {
            mainHandler.removeCallbacks(profileTimeout);
        }
        connectionState = state;
        if (state.kind() == ConnectionState.Kind.REQUESTING_PROFILE) {
            mainHandler.postDelayed(profileTimeout, PROFILE_TIMEOUT_MS);
        }
        listener.onStateChanged(state);
        listener.onDiagnosticsChanged(diagnostics());
    }

    private void updateFailureState(String detail) {
        updateFailureState(ConnectionState.error(detail));
    }

    private void updateFailureState(ConnectionState state) {
        lastFailure = state.detail();
        session.reset();
        updateConnectionState(state);
    }

    private ConnectionState currentOperationalState() {
        if (session.busy()) return connectionState;
        if (session.active() != null) {
            return ConnectionState.connected(stateDeviceLabel(session.active()));
        }
        if (appRegistered) {
            return ConnectionState.registered(null);
        }
        if (hidDevice != null) {
            return ConnectionState.profileReady();
        }
        return ConnectionState.idle();
    }

    private String deviceLabel(BluetoothDevice device) {
        if (device == null) {
            return "null";
        }
        String name;
        try {
            name = device.getName();
        } catch (SecurityException ignored) {
            name = null;
        }
        if (name == null || name.trim().isEmpty()) {
            name = "(unknown)";
        }
        return name + " [" + device.getAddress() + "]";
    }

    private String stateDeviceLabel(BluetoothDevice device) {
        if (device == null) {
            return null;
        }
        return deviceLabel(device);
    }

    private String stateLabel(int state) {
        switch (state) {
            case BluetoothProfile.STATE_CONNECTED:
                return "CONNECTED";
            case BluetoothProfile.STATE_CONNECTING:
                return "CONNECTING";
            case BluetoothProfile.STATE_DISCONNECTED:
                return "DISCONNECTED";
            case BluetoothProfile.STATE_DISCONNECTING:
                return "DISCONNECTING";
            default:
                return String.valueOf(state);
        }
    }
}
