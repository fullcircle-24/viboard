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

import java.util.concurrent.Executor;

public final class HidConnectionManager {
    private static final int MAX_REGISTER_RETRIES = 4;
    private static final long REGISTER_RETRY_DELAY_MS = 1200L;
    private static final long PROFILE_TIMEOUT_MS = 10000L;
    private static final long CONNECT_TIMEOUT_MS = 12000L;
    private static final long DISCONNECT_TIMEOUT_MS = 1500L;
    private static final long TARGET_HOST_LOCK_MS = 15000L;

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
    private BluetoothDevice hostDevice;
    private BluetoothDevice connectingHostDevice;
    private BluetoothDevice disconnectingHostDevice;
    private BluetoothDevice lastHostDevice;
    private BluetoothDevice targetHostDevice;
    private long targetHostLockUntilMs;
    private Runnable connectTimeoutRunnable;
    private Runnable disconnectTimeoutRunnable;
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
            if (profile == BluetoothProfile.HID_DEVICE) {
                hidDevice = null;
                hostDevice = null;
                connectingHostDevice = null;
                disconnectingHostDevice = null;
                clearTargetHostLock();
                clearConnectTimeout();
                clearDisconnectTimeout();
                appRegistered = false;
                log("HID profile proxy disconnected.");
                updateConnectionState(ConnectionState.disconnected("HID profile proxy disconnected."));
            }
        }
    };

    private final BluetoothHidDevice.Callback hidCallback = new BluetoothHidDevice.Callback() {
        @Override
        public void onAppStatusChanged(BluetoothDevice pluggedDevice, boolean registered) {
            appRegistered = registered;
            log("HID app registered = " + registered);
            if (registered) {
                registerRetryCount = 0;
                if (pluggedDevice != null) {
                    if (shouldRejectConnectedHost(pluggedDevice)) {
                        log("Rejecting unexpected plugged HID host.");
                        if (hidDevice != null) {
                            hidDevice.disconnect(pluggedDevice);
                        }
                        updateConnectionState(ConnectionState.registered(null));
                        listener.onAppStatusChanged(true, pluggedDevice);
                        return;
                    }
                    hostDevice = pluggedDevice;
                    connectingHostDevice = null;
                    clearConnectTimeout();
                    lastHostDevice = pluggedDevice;
                    clearFailure();
                    updateConnectionState(ConnectionState.connected(stateDeviceLabel(pluggedDevice)));
                } else {
                    hostDevice = null;
                    updateConnectionState(ConnectionState.registered(null));
                }
            } else {
                hostDevice = null;
                updateConnectionState(ConnectionState.disconnected("HID app registration cleared."));
            }
            listener.onAppStatusChanged(registered, pluggedDevice);
        }

        @Override
        public void onConnectionStateChanged(BluetoothDevice device, int state) {
            log("Host state: " + stateLabel(state));
            if (state == BluetoothProfile.STATE_CONNECTED) {
                if (shouldRejectConnectedHost(device)) {
                    log("Rejecting unexpected host-initiated connection.");
                    if (hidDevice != null) {
                        hidDevice.disconnect(device);
                    }
                    return;
                }
                hostDevice = device;
                connectingHostDevice = null;
                if (sameDevice(device, disconnectingHostDevice)) {
                    disconnectingHostDevice = null;
                    clearDisconnectTimeout();
                }
                clearConnectTimeout();
                lastHostDevice = device;
                clearFailure();
            } else if (state == BluetoothProfile.STATE_DISCONNECTED) {
                boolean wasHost = sameDevice(device, hostDevice);
                boolean wasConnecting = sameDevice(device, connectingHostDevice);
                boolean wasDisconnecting = sameDevice(device, disconnectingHostDevice);
                if (wasHost) {
                    hostDevice = null;
                }
                if (wasConnecting) {
                    connectingHostDevice = null;
                    clearConnectTimeout();
                }
                if (wasDisconnecting) {
                    disconnectingHostDevice = null;
                    clearDisconnectTimeout();
                }
                if (sameDevice(device, targetHostDevice)) {
                    clearTargetHostLock();
                }
                if (!wasHost && !wasConnecting && !wasDisconnecting) {
                    log("Ignoring stale disconnect for inactive host.");
                    return;
                }
            } else if (state == BluetoothProfile.STATE_DISCONNECTING
                    && !sameDevice(device, hostDevice)
                    && !sameDevice(device, disconnectingHostDevice)) {
                log("Ignoring stale disconnecting state for inactive host.");
                return;
            }
            updateConnectionState(stateFromProfileEvent(device, state));
        }

        @Override
        public void onGetReport(BluetoothDevice device, byte type, byte id, int bufferSize) {
            if (hidDevice == null) {
                return;
            }
            log("GET_REPORT");
            if (id == HidDescriptor.REPORT_ID_KEYBOARD) {
                hidDevice.replyReport(device, type, id, reportProvider.keyboardReport());
            } else if (id == HidDescriptor.REPORT_ID_MOUSE) {
                hidDevice.replyReport(device, type, id, reportProvider.mouseReport());
            } else if (id == 0 && type == BluetoothHidDevice.REPORT_TYPE_INPUT) {
                hidDevice.replyReport(device, type, id, reportProvider.keyboardReport());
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
            log("Virtual cable unplugged.");
            if (sameDevice(device, hostDevice)) {
                hostDevice = null;
            }
            if (sameDevice(device, connectingHostDevice)) {
                connectingHostDevice = null;
                clearConnectTimeout();
            }
            updateConnectionState(ConnectionState.disconnected(
                    "Virtual cable unplugged by " + stateDeviceLabel(device) + "."));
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
    }

    public void requestProfileProxy() {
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
        lastHostDevice = device;
        if (hidDevice == null) {
            log("Cannot connect: register HID first.");
            updateFailureState("Register HID before connecting a host.");
            return;
        }
        if (!appRegistered) {
            log("Cannot connect: HID app is not registered yet.");
            updateFailureState("HID app is not registered yet.");
            return;
        }
        if (connectionState.kind() == ConnectionState.Kind.CONNECTING) {
            if (sameDevice(device, connectingHostDevice)) {
                log("Already connecting this host.");
            } else {
                log("Already connecting another host.");
            }
            return;
        }
        if (sameDevice(device, hostDevice)) {
            log("Host already connected.");
            clearFailure();
            updateConnectionState(ConnectionState.connected(stateDeviceLabel(hostDevice)));
            return;
        }
        clearFailure();
        lockTargetHost(device);
        connectingHostDevice = device;
        updateConnectionState(ConnectionState.connecting(stateDeviceLabel(device)));
        boolean ok = hidDevice.connect(device);
        log("Connect request accepted = " + ok);
        if (!ok) {
            connectingHostDevice = null;
            clearConnectTimeout();
            updateFailureState("Connect request was rejected for " + deviceLabel(device) + ".");
        } else {
            scheduleConnectTimeout(device);
        }
    }

    public void disconnectHost() {
        if (hidDevice == null || hostDevice == null) {
            log("Cannot disconnect: no connected HID host.");
            updateFailureState("No connected HID host to disconnect.");
            return;
        }
        BluetoothDevice device = hostDevice;
        lastHostDevice = device;
        disconnectingHostDevice = device;
        clearTargetHostLock();
        updateConnectionState(ConnectionState.disconnected("Disconnecting " + deviceLabel(device) + "."));
        boolean ok = hidDevice.disconnect(device);
        log("Disconnect request accepted = " + ok);
        if (!ok) {
            disconnectingHostDevice = null;
            clearDisconnectTimeout();
            updateFailureState("Disconnect request was rejected for " + deviceLabel(device) + ".");
        } else {
            scheduleDisconnectTimeout(device);
        }
    }

    public void reconnectLastHost() {
        if (lastHostDevice == null) {
            log("Cannot reconnect: no previous host.");
            updateFailureState("No previous HID host to reconnect.");
            return;
        }
        connectHost(lastHostDevice);
    }

    public boolean canSend(boolean logFailure) {
        if (!connectionState.canSendReports() || hidDevice == null || hostDevice == null) {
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
                stateDeviceLabel(hostDevice),
                stateDeviceLabel(lastHostDevice),
                lastFailure);
    }

    public BluetoothHidDevice hidDevice() {
        return hidDevice;
    }

    public BluetoothDevice hostDevice() {
        return hostDevice;
    }

    public BluetoothDevice lastHostDevice() {
        return lastHostDevice;
    }

    public void close() {
        mainHandler.removeCallbacks(profileTimeout);
        if (bluetoothAdapter == null || hidDevice == null) {
            return;
        }
        try {
            hidDevice.unregisterApp();
            bluetoothAdapter.closeProfileProxy(BluetoothProfile.HID_DEVICE, hidDevice);
        } catch (Throwable ignored) {
            // Best effort cleanup for a spike app.
        }
        clearConnectTimeout();
        clearDisconnectTimeout();
        clearTargetHostLock();
    }

    private void scheduleConnectTimeout(BluetoothDevice device) {
        clearConnectTimeout();
        connectTimeoutRunnable = () -> {
            if (!sameDevice(device, connectingHostDevice)
                    || connectionState.kind() != ConnectionState.Kind.CONNECTING) {
                return;
            }
            String label = deviceLabel(device);
            log("Connect timed out.");
            if (hidDevice != null) {
                hidDevice.disconnect(device);
            }
            connectingHostDevice = null;
            lastFailure = "Connect timed out for " + label + ".";
            updateConnectionState(ConnectionState.disconnected(label));
        };
        mainHandler.postDelayed(connectTimeoutRunnable, CONNECT_TIMEOUT_MS);
    }

    private void clearConnectTimeout() {
        if (connectTimeoutRunnable != null) {
            mainHandler.removeCallbacks(connectTimeoutRunnable);
            connectTimeoutRunnable = null;
        }
    }

    private void scheduleDisconnectTimeout(BluetoothDevice device) {
        clearDisconnectTimeout();
        disconnectTimeoutRunnable = () -> {
            if (!sameDevice(device, disconnectingHostDevice)) {
                return;
            }
            String label = deviceLabel(device);
            log("Disconnect callback timed out.");
            if (sameDevice(device, hostDevice)) {
                hostDevice = null;
            }
            disconnectingHostDevice = null;
            updateConnectionState(ConnectionState.disconnected(label));
        };
        mainHandler.postDelayed(disconnectTimeoutRunnable, DISCONNECT_TIMEOUT_MS);
    }

    private void clearDisconnectTimeout() {
        if (disconnectTimeoutRunnable != null) {
            mainHandler.removeCallbacks(disconnectTimeoutRunnable);
            disconnectTimeoutRunnable = null;
        }
    }

    private void lockTargetHost(BluetoothDevice device) {
        targetHostDevice = device;
        targetHostLockUntilMs = System.currentTimeMillis() + TARGET_HOST_LOCK_MS;
    }

    private void clearTargetHostLock() {
        targetHostDevice = null;
        targetHostLockUntilMs = 0L;
    }

    private boolean shouldRejectConnectedHost(BluetoothDevice device) {
        return targetHostDevice != null
                && targetHostLockUntilMs > System.currentTimeMillis()
                && !sameDevice(device, targetHostDevice);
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
        hostDevice = null;
        connectingHostDevice = null;
        disconnectingHostDevice = null;
        clearConnectTimeout();
        clearDisconnectTimeout();
        updateConnectionState(state);
    }

    private void clearFailure() {
        lastFailure = "None";
    }

    private ConnectionState currentOperationalState() {
        if (hostDevice != null) {
            return ConnectionState.connected(stateDeviceLabel(hostDevice));
        }
        if (appRegistered) {
            return ConnectionState.registered(null);
        }
        if (hidDevice != null) {
            return ConnectionState.profileReady();
        }
        return ConnectionState.idle();
    }

    private ConnectionState stateFromProfileEvent(BluetoothDevice device, int state) {
        String label = stateDeviceLabel(device);
        switch (state) {
            case BluetoothProfile.STATE_CONNECTED:
                return ConnectionState.connected(label);
            case BluetoothProfile.STATE_CONNECTING:
                return ConnectionState.connecting(label);
            case BluetoothProfile.STATE_DISCONNECTED:
                return ConnectionState.disconnected(label);
            case BluetoothProfile.STATE_DISCONNECTING:
                return ConnectionState.disconnected("Disconnecting " + deviceLabel(device) + ".");
            default:
                return ConnectionState.error("Unknown HID host state: " + state + ".");
        }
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

    private boolean sameDevice(BluetoothDevice a, BluetoothDevice b) {
        return a != null && b != null && a.getAddress().equals(b.getAddress());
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
