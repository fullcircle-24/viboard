package dev.viboard.app.profile;

public final class DefaultCommandProfilesProbe {
    public static void main(String[] args) {
        assertToolCoverage();
        assertCodexAndClaudeSlashCommands();
        assertCursorAndAntigravityPromptCommands();
        assertMatrixDefensiveness();
        assertValidation();
        System.out.println("DefaultCommandProfilesProbe OK");
    }

    private static void assertToolCoverage() {
        CommandPadMatrix[] matrices = DefaultCommandProfiles.matrices();
        assertEquals(4, matrices.length, "matrix count");
        assertEquals(ToolProfileDefaults.CODEX_ID, matrices[0].toolProfileId(), "matrix 0 id");
        assertEquals(ToolProfileDefaults.CLAUDE_ID, matrices[1].toolProfileId(), "matrix 1 id");
        assertEquals(ToolProfileDefaults.CURSOR_ID, matrices[2].toolProfileId(), "matrix 2 id");
        assertEquals(ToolProfileDefaults.ANTIGRAVITY_ID, matrices[3].toolProfileId(), "matrix 3 id");
        for (CommandPadMatrix matrix : matrices) {
            assertEquals(CommandPadMatrix.PAD_COUNT, matrix.normalCommands().length, "normal count");
            assertEquals(CommandPadMatrix.PAD_COUNT, matrix.fnCommands().length, "fn count");
            for (int i = 0; i < CommandPadMatrix.PAD_COUNT; i++) {
                assertTextCommand(matrix.commandAt(CommandPadLayer.NORMAL, i), "normal " + i);
                assertTextCommand(matrix.commandAt(CommandPadLayer.FN, i), "fn " + i);
            }
        }
    }

    private static void assertCodexAndClaudeSlashCommands() {
        CommandPadMatrix codex = DefaultCommandProfiles.forTool(ToolProfileDefaults.CODEX_ID);
        assertCommand(codex.commandAt(CommandPadLayer.NORMAL, 0), "Plan", "/plan", "codex plan");
        assertCommand(codex.commandAt(CommandPadLayer.NORMAL, 1), "Review", "/review", "codex review");
        assertCommand(codex.commandAt(CommandPadLayer.NORMAL, 2), "Compact", "/compact", "codex compact");
        assertCommand(codex.commandAt(CommandPadLayer.NORMAL, 3), "Status", "/status", "codex status");
        assertCommand(codex.commandAt(CommandPadLayer.FN, 1), "Perms", "/permissions", "codex perms");

        CommandPadMatrix claude = DefaultCommandProfiles.forTool(ToolProfileDefaults.CLAUDE_ID);
        assertCommand(claude.commandAt(CommandPadLayer.NORMAL, 0), "Plan", "/plan", "claude plan");
        assertCommand(claude.commandAt(CommandPadLayer.FN, 0), "Model", "/model", "claude model");
        assertCommand(claude.commandAt(CommandPadLayer.FN, 3), "Config", "/config", "claude config");
    }

    private static void assertCursorAndAntigravityPromptCommands() {
        CommandPadMatrix cursor = DefaultCommandProfiles.forTool(ToolProfileDefaults.CURSOR_ID);
        assertCommand(cursor.commandAt(CommandPadLayer.NORMAL, 0),
                "Plan", "Plan the next code change.", "cursor plan");
        assertCommand(cursor.commandAt(CommandPadLayer.FN, 2),
                "Diff", "Review the current diff.", "cursor diff");

        CommandPadMatrix antigravity = DefaultCommandProfiles.forTool(ToolProfileDefaults.ANTIGRAVITY_ID);
        assertCommand(antigravity.commandAt(CommandPadLayer.NORMAL, 3),
                "Status", "Report task status and blockers.", "antigravity status");
        assertCommand(antigravity.commandAt(CommandPadLayer.FN, 3),
                "Config", "Open agent configuration.", "antigravity config");
    }

    private static void assertMatrixDefensiveness() {
        CommandPadMatrix[] copy = DefaultCommandProfiles.matrices();
        copy[0] = DefaultCommandProfiles.forTool(ToolProfileDefaults.CURSOR_ID);
        assertEquals(ToolProfileDefaults.CODEX_ID,
                DefaultCommandProfiles.matrices()[0].toolProfileId(),
                "default matrices clone");

        CommandPadMatrix codex = DefaultCommandProfiles.forTool(ToolProfileDefaults.CODEX_ID);
        CommandPadCommand[] normal = codex.normalCommands();
        normal[0] = CommandPadCommand.of("Bad", CommandPadAction.disabled());
        assertCommand(codex.commandAt(CommandPadLayer.NORMAL, 0), "Plan", "/plan", "normal clone");
        assertEquals(ToolProfileDefaults.CODEX_ID,
                DefaultCommandProfiles.forTool("missing").toolProfileId(),
                "unknown fallback");
    }

    private static void assertValidation() {
        expectFailure(() -> CommandPadAction.textCommand(""), "empty command");
        expectFailure(() -> CommandPadAction.textCommand("你好"), "non-ascii command");
        expectFailure(() -> CommandPadMatrix.of("codex",
                new CommandPadCommand[] {command("A"), command("B")},
                DefaultCommandProfiles.forTool(ToolProfileDefaults.CODEX_ID).fnCommands()),
                "short matrix");
        expectFailure(() -> DefaultCommandProfiles.forTool(ToolProfileDefaults.CODEX_ID)
                .commandAt(CommandPadLayer.NORMAL, 4),
                "bad index");
    }

    private static CommandPadCommand command(String label) {
        return CommandPadCommand.of(label, CommandPadAction.textCommand("/" + label));
    }

    private static void assertTextCommand(CommandPadCommand command, String label) {
        if (!command.action().sendsText()) {
            throw new AssertionError(label + " should send text");
        }
        if (!command.sendEnterAfter()) {
            throw new AssertionError(label + " should send enter");
        }
        if (command.action().clearDraftBefore()) {
            throw new AssertionError(label + " should not clear draft");
        }
        assertPrintableAscii(command.actionText(), label + " ascii");
    }

    private static void assertCommand(
            CommandPadCommand command,
            String expectedLabel,
            String expectedText,
            String label) {
        assertEquals(expectedLabel, command.label(), label + " label");
        assertEquals(expectedText, command.actionText(), label + " action");
        assertTextCommand(command, label);
    }

    private static void assertPrintableAscii(String value, String label) {
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch < 0x20 || ch > 0x7E) {
                throw new AssertionError(label + " contains non-ascii character");
            }
        }
    }

    private static void expectFailure(Runnable runnable, String label) {
        try {
            runnable.run();
            throw new AssertionError(label + " should fail");
        } catch (IllegalArgumentException expected) {
            // Expected.
        }
    }

    private static void assertEquals(Object expected, Object actual, String label) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(label + " expected " + expected + " got " + actual);
        }
    }
}
