package dev.viboard.app.input;

import dev.viboard.app.profile.SendSettings;

public final class TextSendStrategy {
    private static final TextSendStrategy INSTANCE = new TextSendStrategy();

    public static TextSendStrategy instance() {
        return INSTANCE;
    }

    private TextSendStrategy() {
    }

    public TextSendPlan choose(String text, SendSettings settings) {
        SendSettings activeSettings = settings == null ? SendSettings.defaults() : settings;
        String value = text == null ? "" : text;
        if (value.isEmpty()) {
            return unsupported("Empty text cannot be sent.");
        }
        TextSendMethod method = activeSettings.method();
        switch (method) {
            case AUTO:
                return autoPlan(value);
            case TYPE:
                return typePlan(value);
            case PASTE_SHORTCUT_ONLY:
                return pasteShortcutPlan(value);
            case UNSUPPORTED:
            default:
                return unsupported("Send is disabled by settings.");
        }
    }

    public boolean isPrintableAscii(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            char value = text.charAt(i);
            boolean printable = value >= 0x20 && value <= 0x7E;
            boolean lineBreak = value == '\n' || value == '\r' || value == '\t';
            if (!printable && !lineBreak) {
                return false;
            }
        }
        return true;
    }

    private TextSendPlan autoPlan(String text) {
        if (isPrintableAscii(text)) {
            return new TextSendPlan(
                    TextSendMethod.TYPE,
                    true,
                    true,
                    false,
                    "Auto selected Type for printable ASCII text.");
        }
        return new TextSendPlan(
                TextSendMethod.PASTE_SHORTCUT_ONLY,
                false,
                false,
                true,
                "Auto will not paste the host clipboard for non-ASCII drafts. Use the host input method, copy text to the host clipboard, or choose explicit Paste shortcut only.");
    }

    private TextSendPlan typePlan(String text) {
        if (!isPrintableAscii(text)) {
            return unsupported("Type supports printable ASCII only in HID-only mode.");
        }
        return new TextSendPlan(
                TextSendMethod.TYPE,
                true,
                true,
                false,
                "Type can send this text as HID key usage reports.");
    }

    private TextSendPlan pasteShortcutPlan(String text) {
        return new TextSendPlan(
                TextSendMethod.PASTE_SHORTCUT_ONLY,
                true,
                false,
                true,
                "Paste shortcut only sends the host paste shortcut. It pastes whatever is already on the host clipboard.");
    }

    private TextSendPlan unsupported(String reason) {
        return new TextSendPlan(
                TextSendMethod.UNSUPPORTED,
                false,
                false,
                false,
                reason);
    }
}
