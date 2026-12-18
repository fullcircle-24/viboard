package dev.viboard.app.input;

import dev.viboard.app.profile.SendSettings;

public final class DraftSendState {
    private final String text;
    private final TextSendPlan plan;
    private final TextSendDiagnostic diagnostic;
    private final boolean nonAsciiDetected;

    private DraftSendState(
            String text,
            TextSendPlan plan,
            TextSendDiagnostic diagnostic,
            boolean nonAsciiDetected) {
        this.text = text;
        this.plan = plan;
        this.diagnostic = diagnostic;
        this.nonAsciiDetected = nonAsciiDetected;
    }

    public static DraftSendState from(String text, SendSettings settings) {
        TextSendStrategy strategy = TextSendStrategy.instance();
        String value = text == null ? "" : text.replace("\r\n", "\n").replace('\r', '\n');
        TextSendPlan plan = strategy.choose(value, settings);
        return new DraftSendState(
                value,
                plan,
                TextSendDiagnostic.fromPlan(plan),
                !value.isEmpty() && !strategy.isPrintableAscii(value));
    }

    public String text() {
        return text;
    }

    public TextSendPlan plan() {
        return plan;
    }

    public TextSendDiagnostic diagnostic() {
        return diagnostic;
    }

    public boolean nonAsciiDetected() {
        return nonAsciiDetected;
    }

    public boolean hasControlKeys() {
        return text.indexOf('\n') >= 0 || text.indexOf('\t') >= 0;
    }

    public boolean canAttemptSend() {
        return plan.supported();
    }

    public boolean showDraftInput() {
        return !nonAsciiDetected;
    }

    public boolean showSendButton() {
        return !nonAsciiDetected;
    }

    public String diagnosticMessage() {
        return diagnostic.message();
    }
}
