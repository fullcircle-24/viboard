package dev.viboard.app.profile;

public final class KeyboardDeckAction {
    private final KeyboardDeckActionKind kind;
    private final String label;
    private final int modifier;
    private final int usage;
    private final String text;
    private final boolean sendEnterAfter;
    private final String actionId;

    private KeyboardDeckAction(
            KeyboardDeckActionKind kind,
            String label,
            int modifier,
            int usage,
            String text,
            boolean sendEnterAfter,
            String actionId) {
        this.kind = kind == null ? KeyboardDeckActionKind.DISABLED : kind;
        this.label = safeLabel(label, this.kind);
        this.modifier = Math.max(0, modifier);
        this.usage = Math.max(0, usage);
        this.text = text == null ? "" : text;
        this.sendEnterAfter = sendEnterAfter;
        this.actionId = actionId == null ? "" : actionId;
    }

    public static KeyboardDeckAction keyboardShortcut(String label, int modifier, int usage) {
        if (usage <= 0 && modifier <= 0) {
            throw new IllegalArgumentException("keyboard shortcut must include a usage or modifier");
        }
        return new KeyboardDeckAction(
                KeyboardDeckActionKind.KEYBOARD_SHORTCUT,
                label,
                modifier,
                usage,
                "",
                false,
                "");
    }

    public static KeyboardDeckAction textCommand(String label, String text, boolean sendEnterAfter) {
        if (text == null || text.length() == 0) {
            throw new IllegalArgumentException("text command must not be empty");
        }
        return new KeyboardDeckAction(
                KeyboardDeckActionKind.TEXT_COMMAND,
                label,
                0,
                0,
                text,
                sendEnterAfter,
                "");
    }

    public static KeyboardDeckAction mouseAction(String label, String actionId) {
        return idAction(KeyboardDeckActionKind.MOUSE_ACTION, label, actionId);
    }

    public static KeyboardDeckAction systemAction(String label, String actionId) {
        return idAction(KeyboardDeckActionKind.SYSTEM_ACTION, label, actionId);
    }

    public static KeyboardDeckAction disabled() {
        return new KeyboardDeckAction(
                KeyboardDeckActionKind.DISABLED,
                "Disabled",
                0,
                0,
                "",
                false,
                "");
    }

    static KeyboardDeckAction raw(
            KeyboardDeckActionKind kind,
            String label,
            int modifier,
            int usage,
            String text,
            boolean sendEnterAfter,
            String actionId) {
        return new KeyboardDeckAction(kind, label, modifier, usage, text, sendEnterAfter, actionId);
    }

    public KeyboardDeckActionKind kind() {
        return kind;
    }

    public String label() {
        return label;
    }

    public int modifier() {
        return modifier;
    }

    public int usage() {
        return usage;
    }

    public String text() {
        return text;
    }

    public boolean sendEnterAfter() {
        return sendEnterAfter;
    }

    public String actionId() {
        return actionId;
    }

    public boolean sendsKeyboardShortcut() {
        return kind == KeyboardDeckActionKind.KEYBOARD_SHORTCUT && usage > 0;
    }

    private static KeyboardDeckAction idAction(
            KeyboardDeckActionKind kind,
            String label,
            String actionId) {
        if (actionId == null || actionId.trim().length() == 0) {
            throw new IllegalArgumentException("actionId must not be empty");
        }
        return new KeyboardDeckAction(kind, label, 0, 0, "", false, actionId.trim());
    }

    private static String safeLabel(String label, KeyboardDeckActionKind kind) {
        if (kind == KeyboardDeckActionKind.DISABLED) {
            return "Disabled";
        }
        if (label == null || label.trim().length() == 0) {
            throw new IllegalArgumentException("action label must not be empty");
        }
        return label.trim();
    }
}
