package dev.viboard.app.ui.settings;

public final class PairingHostItem {
    private final String address;
    private final String name;
    private final String addressTail;
    private final String typeLabel;
    private final String presetLabel;
    private final String statusLabel;
    private final String detailText;
    private final String connectLabel;
    private final boolean hidConnected;
    private final boolean connectEnabled;
    private final boolean disconnectEnabled;

    private PairingHostItem(
            String address,
            String name,
            String addressTail,
            String typeLabel,
            String presetLabel,
            String statusLabel,
            String detailText,
            String connectLabel,
            boolean hidConnected,
            boolean connectEnabled,
            boolean disconnectEnabled) {
        this.address = safe(address, "");
        this.name = safe(name, "Unknown host");
        this.addressTail = safe(addressTail, "--");
        this.typeLabel = safe(typeLabel, "Unknown");
        this.presetLabel = safe(presetLabel, "Preset: Auto");
        this.statusLabel = safe(statusLabel, "Paired");
        this.detailText = safe(detailText, "HID not connected");
        this.connectLabel = safe(connectLabel, "Connect HID");
        this.hidConnected = hidConnected;
        this.connectEnabled = connectEnabled;
        this.disconnectEnabled = disconnectEnabled;
    }

    public static PairingHostItem of(
            String address,
            String name,
            String typeLabel,
            String presetLabel,
            boolean hidConnected,
            boolean connectEnabled,
            boolean disconnectEnabled) {
        return of(address, name, typeLabel, presetLabel, hidConnected,
                connectEnabled, disconnectEnabled, "Connect HID");
    }

    public static PairingHostItem of(
            String address,
            String name,
            String typeLabel,
            String presetLabel,
            boolean hidConnected,
            boolean connectEnabled,
            boolean disconnectEnabled,
            String connectLabel) {
        return new PairingHostItem(
                address,
                name,
                addressTail(address),
                typeLabel,
                presetLabel,
                hidConnected ? "HID connected" : "Paired",
                hidConnected ? "Keyboard + mouse online" : "HID not connected",
                connectLabel,
                hidConnected,
                connectEnabled,
                disconnectEnabled);
    }

    public String address() {
        return address;
    }

    public String name() {
        return name;
    }

    public String addressTail() {
        return addressTail;
    }

    public String typeLabel() {
        return typeLabel;
    }

    public String presetLabel() {
        return presetLabel;
    }

    public String statusLabel() {
        return statusLabel;
    }

    public String detailText() {
        return detailText;
    }

    public String connectLabel() {
        return connectLabel;
    }

    public boolean hidConnected() {
        return hidConnected;
    }

    public boolean connectEnabled() {
        return connectEnabled;
    }

    public boolean disconnectEnabled() {
        return disconnectEnabled;
    }

    private static String addressTail(String address) {
        String value = safe(address, "");
        if (value.length() <= 5) {
            return value;
        }
        return "..." + value.substring(Math.max(0, value.length() - 5));
    }

    private static String safe(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }
}
