package dev.viboard.app.profile;

public final class CommandPadCommand {
    private final String label;
    private final CommandPadAction action;

    private CommandPadCommand(String label, CommandPadAction action) {
        this.label = requireLabel(label);
        this.action = action == null ? CommandPadAction.disabled() : action;
    }

    public static CommandPadCommand of(String label, CommandPadAction action) {
        return new CommandPadCommand(label, action);
    }

    public String label() {
        return label;
    }

    public CommandPadAction action() {
        return action;
    }

    public String actionText() {
        return action.text();
    }

    public boolean sendEnterAfter() {
        return action.sendEnterAfter();
    }

    private static String requireLabel(String value) {
        if (value == null || value.trim().length() == 0) {
            throw new IllegalArgumentException("label must not be empty");
        }
        return value;
    }
}
