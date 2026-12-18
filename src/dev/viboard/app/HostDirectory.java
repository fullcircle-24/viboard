package dev.viboard.app;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothClass;
import android.bluetooth.BluetoothDevice;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

import dev.viboard.app.bluetooth.ConnectionDiagnostics;
import dev.viboard.app.bluetooth.ConnectionState;
import dev.viboard.app.profile.HostProfileDefaults;
import dev.viboard.app.ui.settings.PairingHostItem;

/** Host selection and pairing presentation. Does not initiate Bluetooth operations. */
final class HostDirectory {
    private static final String[] DESKTOP_HOST_NAME_TOKENS = {
            "desktop",
            "laptop",
            "windows",
            "linux",
            "pc"
    };
    private static final String[] MAC_HOST_NAME_TOKENS = {
            "mac mini",
            "macbook",
            "mac studio",
            "imac",
            "mac"
    };

    private final BluetoothAdapter bluetoothAdapter;
    private final BooleanSupplier permission;

    HostDirectory(BluetoothAdapter bluetoothAdapter, BooleanSupplier permission) {
        this.bluetoothAdapter = bluetoothAdapter;
        this.permission = permission;
    }

    // Null means normal startup. An empty snapshot means there were no previous bonds.
    private Set<BluetoothDevice> beforePairing;
    private boolean snapshotFailed;

    void beginPairing() {
        beforePairing = new HashSet<>();
        snapshotFailed = true;
        if (bluetoothAdapter == null || !permission.getAsBoolean()) return;
        try {
            if (!bluetoothAdapter.isEnabled()) return;
            Set<BluetoothDevice> devices = bluetoothAdapter.getBondedDevices();
            if (devices == null) return;
            beforePairing.addAll(devices);
            snapshotFailed = false;
        } catch (SecurityException denied) {
            // Without a baseline only an explicit selection may connect.
            beforePairing.clear();
        }
    }

    void endPairing() {
        beforePairing = null;
    }

    static <T> T newHost(Set<T> before, List<T> after, Predicate<T> eligible) {
        T candidate = null;
        for (T host : after) {
            if (before.contains(host) || !eligible.test(host)) continue;
            if (candidate != null) return null;
            candidate = host;
        }
        return candidate;
    }

    BluetoothDevice preferredHost(List<BluetoothDevice> devices, String activeHostProfileId) {
        if (beforePairing != null) {
            if (snapshotFailed) return null;
            return newHost(beforePairing, devices,
                    device -> isBondedHost(device) && isPairingHostCandidate(device, null));
        }
        if (HostProfileDefaults.WINDOWS_ID.equals(activeHostProfileId)) {
            BluetoothDevice desktopHost = firstMatchingHost(devices, DESKTOP_HOST_NAME_TOKENS);
            if (desktopHost != null) {
                return desktopHost;
            }
            BluetoothDevice computerHost = firstComputerHost(devices);
            if (computerHost != null) {
                return computerHost;
            }
        }
        BluetoothDevice mac = firstMatchingHost(devices, MAC_HOST_NAME_TOKENS);
        return mac != null ? mac : firstComputerHost(devices);
    }

    private BluetoothDevice firstMatchingHost(List<BluetoothDevice> devices, String... tokens) {
        if (devices == null || tokens == null) {
            return null;
        }
        for (BluetoothDevice device : devices) {
            String name = safeDeviceName(device).toLowerCase(Locale.US);
            for (String token : tokens) {
                if (token != null && name.contains(token.toLowerCase(Locale.US))) {
                    return device;
                }
            }
        }
        return null;
    }

    private BluetoothDevice firstComputerHost(List<BluetoothDevice> devices) {
        if (devices == null) {
            return null;
        }
        for (BluetoothDevice device : devices) {
            if (isComputerHost(device)) {
                return device;
            }
        }
        return null;
    }

    private boolean isComputerHost(BluetoothDevice device) {
        if (device == null || !permission.getAsBoolean()) {
            return false;
        }
        try {
            BluetoothClass bluetoothClass = device.getBluetoothClass();
            return bluetoothClass != null
                    && bluetoothClass.getMajorDeviceClass() == BluetoothClass.Device.Major.COMPUTER;
        } catch (SecurityException ignored) {
            return false;
        }
    }

    private boolean isBondedHost(BluetoothDevice device) {
        if (device == null || !permission.getAsBoolean()) {
            return false;
        }
        try {
            return device.getBondState() == BluetoothDevice.BOND_BONDED;
        } catch (SecurityException ignored) {
            return false;
        }
    }

    BluetoothDevice bondedHostWithAddress(String address) {
        if (bluetoothAdapter == null || address == null || !permission.getAsBoolean()) {
            return null;
        }
        Set<BluetoothDevice> bondedDevices = bluetoothAdapter.getBondedDevices();
        if (bondedDevices == null || bondedDevices.isEmpty()) {
            return null;
        }
        for (BluetoothDevice device : bondedDevices) {
            if (sameAddress(device, address)) {
                return device;
            }
        }
        return null;
    }

    boolean sameAddress(BluetoothDevice device, String address) {
        return device != null && address != null && address.equalsIgnoreCase(device.getAddress());
    }

    PairingHostItem[] pairingHostItems(ConnectionDiagnostics connection, ConnectionState state,
            BluetoothDevice activeHost) {
        if (bluetoothAdapter == null || !permission.getAsBoolean()) {
            return new PairingHostItem[0];
        }
        Set<BluetoothDevice> bondedDevices = bluetoothAdapter.getBondedDevices();
        if (bondedDevices == null || bondedDevices.isEmpty()) {
            return new PairingHostItem[0];
        }
        boolean connectionInProgress = state != null
                && state.kind() == ConnectionState.Kind.CONNECTING;
        boolean canStartConnection = connection != null
                && connection.profileReady()
                && connection.appRegistered()
                && !connectionInProgress;
        List<PairingHostItem> items = new ArrayList<>();
        for (BluetoothDevice device : bondedDevices) {
            if (!isPairingHostCandidate(device, activeHost)) {
                continue;
            }
            boolean connected = sameAddress(device, activeHost == null ? null : activeHost.getAddress());
            String typeLabel = hostTypeLabel(device);
            boolean hostInitiated = requiresHostInitiatedHid(device);
            items.add(PairingHostItem.of(
                    device.getAddress(),
                    safeDeviceName(device),
                    typeLabel,
                    presetLabelForHostType(typeLabel),
                    connected,
                    !connected && canStartConnection,
                    connected,
                    hostInitiated ? "Pair on host" : "Connect HID"));
        }
        items.sort((left, right) -> pairingHostSortKey(left).compareTo(pairingHostSortKey(right)));
        return items.toArray(new PairingHostItem[0]);
    }

    private String pairingHostSortKey(PairingHostItem item) {
        if (item == null) {
            return "9";
        }
        String type = item.typeLabel();
        int priority;
        if (item.hidConnected()) {
            priority = 0;
        } else if ("Mac".equals(type) || "PC".equals(type) || "Computer".equals(type)) {
            priority = 1;
        } else if ("Tablet".equals(type)) {
            priority = 2;
        } else {
            priority = 5;
        }
        return priority + ":" + item.name().toLowerCase(Locale.US);
    }

    private boolean isPairingHostCandidate(BluetoothDevice device, BluetoothDevice activeHost) {
        if (device == null) {
            return false;
        }
        if (activeHost != null && sameAddress(device, activeHost.getAddress())) {
            return true;
        }
        String typeLabel = hostTypeLabel(device);
        if ("Mac".equals(typeLabel) || "PC".equals(typeLabel)
                || "Computer".equals(typeLabel) || "Tablet".equals(typeLabel)) {
            return true;
        }
        String name = safeDeviceName(device).toLowerCase(Locale.US);
        if (name.contains("keyboard") || name.contains("mouse") || name.contains("airpods")
                || name.contains("headset") || name.contains("headphone") || name.contains("speaker")
                || name.contains("watch")) {
            return false;
        }
        BluetoothClass bluetoothClass = null;
        try {
            bluetoothClass = permission.getAsBoolean() ? device.getBluetoothClass() : null;
        } catch (SecurityException ignored) {
            bluetoothClass = null;
        }
        if (bluetoothClass == null) {
            return true;
        }
        int major = bluetoothClass.getMajorDeviceClass();
        return major != BluetoothClass.Device.Major.AUDIO_VIDEO
                && major != BluetoothClass.Device.Major.PERIPHERAL
                && major != BluetoothClass.Device.Major.WEARABLE;
    }

    private String hostTypeLabel(BluetoothDevice device) {
        String name = safeDeviceName(device).toLowerCase(Locale.US);
        if (name.contains("ipad") || name.contains("tablet") || name.contains("tab")
                || name.contains("pad") || name.contains("xiaoxin") || name.contains("小新")) {
            return "Tablet";
        }
        if (name.contains("mac")) {
            return "Mac";
        }
        if (name.contains("windows") || name.contains("linux") || name.contains("desktop")
                || name.contains("laptop") || name.contains("pc")) {
            return "PC";
        }
        if (isComputerHost(device)) {
            return "Computer";
        }
        return "Unknown";
    }

    private String presetLabelForHostType(String typeLabel) {
        if ("Mac".equals(typeLabel)) {
            return "Preset: Mac";
        }
        if ("PC".equals(typeLabel) || "Computer".equals(typeLabel)) {
            return "Preset: Win/Linux";
        }
        if ("Tablet".equals(typeLabel)) {
            return "Preset: Tablet";
        }
        return "Preset: Auto";
    }

    boolean requiresHostInitiatedHid(BluetoothDevice device) {
        String name = safeDeviceName(device).toLowerCase(Locale.US);
        String typeLabel = hostTypeLabel(device);
        if (name.contains("linux") || name.contains("kylin")) {
            return false;
        }
        if (isBondedHost(device)) {
            return false;
        }
        if (isWindowsHostName(name) || "Tablet".equals(typeLabel)) {
            return true;
        }
        return false;
    }

    private boolean isWindowsHostName(String lowerName) {
        if (lowerName == null) {
            return false;
        }
        return lowerName.contains("mypc")
                || lowerName.contains("windows")
                || lowerName.contains("win-")
                || lowerName.contains("win11")
                || lowerName.contains("win10");
    }

    String safeDeviceName(BluetoothDevice device) {
        String name = null;
        if (device != null && permission.getAsBoolean()) {
            try {
                name = device.getName();
            } catch (SecurityException ignored) {
                name = null;
            }
        }
        if (name == null || name.trim().isEmpty()) {
            name = "(unknown)";
        }
        return name;
    }
}
