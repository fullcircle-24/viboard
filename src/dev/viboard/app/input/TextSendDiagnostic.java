package dev.viboard.app.input;

public final class TextSendDiagnostic {
    public enum Severity {
        READY,
        WARNING,
        BLOCKED
    }

    private final Severity severity;
    private final String message;

    private TextSendDiagnostic(Severity severity, String message) {
        this.severity = severity;
        this.message = message;
    }

    public static TextSendDiagnostic fromPlan(TextSendPlan plan) {
        if (plan == null || !plan.supported()) {
            String reason = plan == null ? "No send plan is available." : plan.reason();
            return new TextSendDiagnostic(Severity.BLOCKED, reason);
        }
        if (plan.method() == TextSendMethod.PASTE_SHORTCUT_ONLY) {
            return new TextSendDiagnostic(
                    Severity.WARNING,
                    "Paste shortcut only uses the host clipboard; it does not send this phone draft text.");
        }
        if (plan.method() == TextSendMethod.TYPE) {
            return new TextSendDiagnostic(
                    Severity.READY,
                    "Ready to type printable ASCII over Bluetooth HID.");
        }
        return new TextSendDiagnostic(Severity.BLOCKED, plan.reason());
    }

    public Severity severity() {
        return severity;
    }

    public String message() {
        return message;
    }
}
