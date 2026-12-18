package dev.viboard.app.profile;

public final class DefaultCommandProfiles {
    private static final CommandPadMatrix[] DEFAULT_MATRICES = {
            matrix(ToolProfileDefaults.CODEX_ID,
                    commands(
                            command("Plan", "/plan"),
                            command("Review", "/review"),
                            command("Compact", "/compact"),
                            command("Status", "/status")),
                    commands(
                            command("Model", "/model"),
                            command("Perms", "/permissions"),
                            command("Diff", "/diff"),
                            command("Config", "/config"))),
            matrix(ToolProfileDefaults.CLAUDE_ID,
                    commands(
                            command("Plan", "/plan"),
                            command("Review", "/review"),
                            command("Compact", "/compact"),
                            command("Status", "/status")),
                    commands(
                            command("Model", "/model"),
                            command("Perms", "/permissions"),
                            command("Diff", "/diff"),
                            command("Config", "/config"))),
            matrix(ToolProfileDefaults.CURSOR_ID,
                    commands(
                            command("Plan", "Plan the next code change."),
                            command("Review", "Review the current diff for bugs."),
                            command("Compact", "Summarize this context compactly."),
                            command("Status", "Summarize current task status.")),
                    commands(
                            command("Model", "Open model selection."),
                            command("Perms", "Check permissions and pending approvals."),
                            command("Diff", "Review the current diff."),
                            command("Config", "Open relevant agent settings."))),
            matrix(ToolProfileDefaults.ANTIGRAVITY_ID,
                    commands(
                            command("Plan", "Create an implementation plan for this task."),
                            command("Review", "Review the current changes and risks."),
                            command("Compact", "Summarize context for handoff."),
                            command("Status", "Report task status and blockers.")),
                    commands(
                            command("Model", "Open model selection."),
                            command("Perms", "Review permissions and tool approvals."),
                            command("Diff", "Summarize the current diff."),
                            command("Config", "Open agent configuration.")))
    };

    public static CommandPadMatrix[] matrices() {
        return DEFAULT_MATRICES.clone();
    }

    public static CommandPadMatrix forTool(String toolProfileId) {
        for (CommandPadMatrix matrix : DEFAULT_MATRICES) {
            if (matrix.toolProfileId().equals(toolProfileId)) {
                return matrix;
            }
        }
        return DEFAULT_MATRICES[0];
    }

    public static String[] toolIds() {
        String[] ids = new String[DEFAULT_MATRICES.length];
        for (int i = 0; i < DEFAULT_MATRICES.length; i++) {
            ids[i] = DEFAULT_MATRICES[i].toolProfileId();
        }
        return ids;
    }

    private static CommandPadMatrix matrix(
            String toolProfileId,
            CommandPadCommand[] normalCommands,
            CommandPadCommand[] fnCommands) {
        return CommandPadMatrix.of(toolProfileId, normalCommands, fnCommands);
    }

    private static CommandPadCommand[] commands(CommandPadCommand one, CommandPadCommand two,
            CommandPadCommand three, CommandPadCommand four) {
        return new CommandPadCommand[] {one, two, three, four};
    }

    private static CommandPadCommand command(String label, String text) {
        return CommandPadCommand.of(label, CommandPadAction.textCommand(text, true, false));
    }

    private DefaultCommandProfiles() {
    }
}
