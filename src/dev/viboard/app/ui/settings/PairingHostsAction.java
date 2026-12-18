package dev.viboard.app.ui.settings;

public final class PairingHostsAction {
    public enum Kind {
        CONNECT_HOST,
        DISCONNECT_HOST,
        MAKE_DISCOVERABLE,
        OPEN_BLUETOOTH_SETTINGS
    }

    private final Kind kind;
    private final String address;

    private PairingHostsAction(Kind kind, String address) {
        this.kind = kind;
        this.address = address == null ? "" : address;
    }

    static PairingHostsAction connectHost(String address) {
        return new PairingHostsAction(Kind.CONNECT_HOST, address);
    }

    static PairingHostsAction disconnectHost(String address) {
        return new PairingHostsAction(Kind.DISCONNECT_HOST, address);
    }

    static PairingHostsAction makeDiscoverable() {
        return new PairingHostsAction(Kind.MAKE_DISCOVERABLE, "");
    }

    static PairingHostsAction openBluetoothSettings() {
        return new PairingHostsAction(Kind.OPEN_BLUETOOTH_SETTINGS, "");
    }

    public Kind kind() {
        return kind;
    }

    public String address() {
        return address;
    }
}
