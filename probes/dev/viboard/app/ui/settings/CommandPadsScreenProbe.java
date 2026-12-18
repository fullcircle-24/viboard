package dev.viboard.app.ui.settings;

import dev.viboard.app.profile.CommandPadCommand;
import dev.viboard.app.profile.CommandPadLayer;
import dev.viboard.app.profile.CommandPadProfileSet;
import dev.viboard.app.profile.DefaultCommandProfiles;
import dev.viboard.app.profile.ToolProfileDefaults;

public final class CommandPadsScreenProbe {
    public static void main(String[] args) {
        assertEditAndRestoreFlow();
        System.out.println("CommandPadsScreenProbe passed");
    }

    private static void assertEditAndRestoreFlow() {
        CommandPadProfileSet set = CommandPadProfileSet.defaults();
        CommandPadsScreenState state = CommandPadsScreenState.initial();
        CommandPadCommand changed = state.editedCommand(set, "/goal");
        set = set.withCommand(state.toolProfileId(), state.layer(), state.selectedIndex(), changed);
        assertEquals("/goal",
                set.matrixForTool(ToolProfileDefaults.CODEX_ID)
                        .commandAt(CommandPadLayer.NORMAL, 0).actionText(),
                "changed codex plan");

        CommandPadsScreenState cursorFn = state.withTool(ToolProfileDefaults.CURSOR_ID)
                .withLayer(CommandPadLayer.FN)
                .withSelectedIndex(2);
        CommandPadCommand cursorChanged = cursorFn.editedCommand(set, "/diff --summary");
        set = set.withCommand(cursorFn.toolProfileId(), cursorFn.layer(),
                cursorFn.selectedIndex(), cursorChanged);
        assertEquals("/diff --summary",
                set.matrixForTool(ToolProfileDefaults.CURSOR_ID)
                        .commandAt(CommandPadLayer.FN, 2).actionText(),
                "changed cursor diff");

        set = set.restoreDefaults(ToolProfileDefaults.CODEX_ID);
        assertEquals("/plan",
                set.matrixForTool(ToolProfileDefaults.CODEX_ID)
                        .commandAt(CommandPadLayer.NORMAL, 0).actionText(),
                "restore codex");
        assertEquals(DefaultCommandProfiles.forTool(ToolProfileDefaults.CURSOR_ID)
                        .commandAt(CommandPadLayer.NORMAL, 0).actionText(),
                set.matrixForTool(ToolProfileDefaults.CURSOR_ID)
                        .commandAt(CommandPadLayer.NORMAL, 0).actionText(),
                "cursor default retained");
    }

    private static void assertEquals(Object expected, Object actual, String label) {
        if (!expected.equals(actual)) throw new AssertionError(label + ": " + actual);
    }
}
