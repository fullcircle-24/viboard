package dev.viboard.app.profile;

public final class CommandPadAction {
    public enum Kind {
        TEXT_COMMAND,
        DISABLED
    }

    private static final CommandPadAction DISABLED_ACTION =
            new CommandPadAction(Kind.DISABLED, "", false, false);

    private final Kind kind;
    private final String text;
    private final boolean sendEnterAfter;
    private final boolean clearDraftBefore;

    private CommandPadAction(
            Kind kind,
            String text,
            boolean sendEnterAfter,
            boolean clearDraftBefore) {
        if (kind == null) {
            throw new IllegalArgumentException("kind must not be null");
        }
        this.kind = kind;
        this.text = text == null ? "" : text;
        this.sendEnterAfter = sendEnterAfter;
        this.clearDraftBefore = clearDraftBefore;
        if (kind == Kind.TEXT_COMMAND) {
            requireTextCommand(this.text);
        }
    }

    public static CommandPadAction textCommand(String text) {
        return textCommand(text, true, false);
    }

    public static CommandPadAction textCommand(
            String text,
            boolean sendEnterAfter,
            boolean clearDraftBefore) {
        return new CommandPadAction(Kind.TEXT_COMMAND, text, sendEnterAfter, clearDraftBefore);
    }

    public static CommandPadAction disabled() {
        return DISABLED_ACTION;
    }

    public Kind kind() {
        return kind;
    }

    public String text() {
        return text;
    }

    public boolean sendEnterAfter() {
        return sendEnterAfter;
    }

    public boolean clearDraftBefore() {
        return clearDraftBefore;
    }

    public boolean sendsText() {
        return kind == Kind.TEXT_COMMAND;
    }

    private static void requireTextCommand(String value) {
        if (value == null || value.trim().length() == 0) {
            throw new IllegalArgumentException("text command must not be empty");
        }
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch < 0x20 || ch > 0x7E) {
                throw new IllegalArgumentException("text command must be printable ASCII");
            }
        }
    }
}
