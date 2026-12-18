package dev.viboard.app.input;

import dev.viboard.app.profile.SendSettings;

public final class DraftSendStateProbe {
    public static void main(String[] args) {
        assertState(
                DraftSendState.from("hello Codex", SendSettings.defaults()),
                TextSendMethod.TYPE,
                TextSendDiagnostic.Severity.READY,
                false,
                true,
                true,
                true);
        assertState(
                DraftSendState.from("中文 prompt", SendSettings.defaults()),
                TextSendMethod.PASTE_SHORTCUT_ONLY,
                TextSendDiagnostic.Severity.BLOCKED,
                true,
                false,
                false,
                false);
        assertState(
                DraftSendState.from(
                        "中文 prompt",
                        new SendSettings(TextSendMethod.PASTE_SHORTCUT_ONLY, false, true)),
                TextSendMethod.PASTE_SHORTCUT_ONLY,
                TextSendDiagnostic.Severity.WARNING,
                true,
                true,
                false,
                false);
        assertState(
                DraftSendState.from("日本語 prompt", new SendSettings(TextSendMethod.TYPE, false, true)),
                TextSendMethod.UNSUPPORTED,
                TextSendDiagnostic.Severity.BLOCKED,
                true,
                false,
                false,
                false);
        assertState(
                DraftSendState.from("한국어 prompt", SendSettings.defaults()),
                TextSendMethod.PASTE_SHORTCUT_ONLY,
                TextSendDiagnostic.Severity.BLOCKED,
                true,
                false,
                false,
                false);
        assertState(
                DraftSendState.from("", SendSettings.defaults()),
                TextSendMethod.UNSUPPORTED,
                TextSendDiagnostic.Severity.BLOCKED,
                false,
                false,
                true,
                true);

        for (String sample : new String[] {"hello Codex", "中文 prompt", "日本語 prompt", ""}) {
            DraftSendState state = DraftSendState.from(sample, SendSettings.defaults());
            System.out.println(display(sample) + " -> " + state.plan().method()
                    + " / " + state.diagnostic().severity()
                    + " / " + state.diagnosticMessage());
        }
    }

    private static void assertState(
            DraftSendState state,
            TextSendMethod expectedMethod,
            TextSendDiagnostic.Severity expectedSeverity,
            boolean expectedNonAscii,
            boolean expectedCanAttempt,
            boolean expectedShowInput,
            boolean expectedShowSend) {
        if (state.plan().method() != expectedMethod
                || state.diagnostic().severity() != expectedSeverity
                || state.nonAsciiDetected() != expectedNonAscii
                || state.canAttemptSend() != expectedCanAttempt
                || state.showDraftInput() != expectedShowInput
                || state.showSendButton() != expectedShowSend) {
            throw new AssertionError("Unexpected draft state: " + state.diagnosticMessage());
        }
    }

    private static String display(String value) {
        if (value == null || value.isEmpty()) {
            return "(empty)";
        }
        return value;
    }

    private DraftSendStateProbe() {
    }
}
