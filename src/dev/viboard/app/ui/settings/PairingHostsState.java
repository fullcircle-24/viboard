package dev.viboard.app.ui.settings;

public final class PairingHostsState {
    private final String serviceTitle;
    private final String serviceDetail;
    private final String registeredText;
    private final String keyboardText;
    private final String mouseText;
    private final String diagnosticText;
    private final boolean serviceReady;
    private final PairingHostItem[] hosts;

    private PairingHostsState(
            String serviceTitle,
            String serviceDetail,
            String registeredText,
            String keyboardText,
            String mouseText,
            String diagnosticText,
            boolean serviceReady,
            PairingHostItem[] hosts) {
        this.serviceTitle = safe(serviceTitle, "HID service idle");
        this.serviceDetail = safe(serviceDetail, "Bluetooth HID keyboard + mouse");
        this.registeredText = safe(registeredText, "Waiting");
        this.keyboardText = safe(keyboardText, "Waiting");
        this.mouseText = safe(mouseText, "Waiting");
        this.diagnosticText = safe(diagnosticText, "No connect attempt yet.");
        this.serviceReady = serviceReady;
        this.hosts = hosts == null ? new PairingHostItem[0] : hosts.clone();
    }

    public static PairingHostsState initial() {
        return new PairingHostsState(
                "HID service idle",
                "Bluetooth HID keyboard + mouse",
                "Waiting",
                "Waiting",
                "Waiting",
                "No paired host loaded yet.",
                false,
                new PairingHostItem[0]);
    }

    public static PairingHostsState of(
            String serviceTitle,
            String serviceDetail,
            String registeredText,
            String keyboardText,
            String mouseText,
            String diagnosticText,
            boolean serviceReady,
            PairingHostItem[] hosts) {
        return new PairingHostsState(serviceTitle, serviceDetail, registeredText,
                keyboardText, mouseText, diagnosticText, serviceReady, hosts);
    }

    public String serviceTitle() {
        return serviceTitle;
    }

    public String serviceDetail() {
        return serviceDetail;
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

    public String diagnosticText() {
        return diagnosticText;
    }

    public boolean serviceReady() {
        return serviceReady;
    }

    public PairingHostItem[] hosts() {
        return hosts.clone();
    }

    private static String safe(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }
}
