package dev.viboard.app.ui.main;

import dev.viboard.app.profile.CommandPadAction;
import dev.viboard.app.profile.CommandPadCommand;
import dev.viboard.app.profile.CommandPadLayer;
import dev.viboard.app.profile.CommandPadProfileSet;
import dev.viboard.app.profile.ToolProfileDefaults;

public final class CommandPadMainBindingProbe {
    public static void main(String[] args) {
        assertDefaultCodexBinding();
        assertFnBinding();
        assertEditedBinding();
        assertIconMapping();
        System.out.println("CommandPadMainBindingProbe passed");
    }

    private static void assertDefaultCodexBinding() {
        CommandPadProfileSet set = CommandPadProfileSet.defaults();
        assertEquals("Plan", CommandPadMainBinding.titleFor(set, "codex", false, 0), "codex title");
        assertEquals("FN: Model", CommandPadMainBinding.subtitleFor(set, "codex", false, 0), "codex subtitle");
        assertEquals("/plan\n",
                CommandPadMainBinding.sendTextFor(CommandPadMainBinding.commandFor(set, "codex", false, 0)),
                "codex send text");
    }

    private static void assertFnBinding() {
        CommandPadProfileSet set = CommandPadProfileSet.defaults();
        assertEquals("Model", CommandPadMainBinding.titleFor(set, "codex", true, 0), "fn title");
        assertEquals("N: Plan", CommandPadMainBinding.subtitleFor(set, "codex", true, 0), "fn subtitle");
        assertEquals("/model\n",
                CommandPadMainBinding.sendTextFor(CommandPadMainBinding.commandFor(set, "codex", true, 0)),
                "fn send text");
        assertEquals("Review the current diff.\n",
                CommandPadMainBinding.sendTextFor(
                        CommandPadMainBinding.commandFor(set, ToolProfileDefaults.CURSOR_ID, true, 2)),
                "cursor fn send text");
    }

    private static void assertEditedBinding() {
        CommandPadProfileSet set = CommandPadProfileSet.defaults().withCommand(
                ToolProfileDefaults.CODEX_ID,
                CommandPadLayer.NORMAL,
                0,
                CommandPadCommand.of("Plan", CommandPadAction.textCommand("/plan changed", true, false)));
        assertEquals("/plan changed\n",
                CommandPadMainBinding.sendTextFor(CommandPadMainBinding.commandFor(set, "codex", false, 0)),
                "edited command text");
        assertEquals("Plan", CommandPadMainBinding.titleFor(set, "codex", false, 0), "edited title");
    }

    private static void assertIconMapping() {
        assertEquals(ControlButtonView.ICON_PLAN, CommandPadMainBinding.iconForIndex(0), "icon 0");
        assertEquals(ControlButtonView.ICON_REVIEW, CommandPadMainBinding.iconForIndex(1), "icon 1");
        assertEquals(ControlButtonView.ICON_COMPACT, CommandPadMainBinding.iconForIndex(2), "icon 2");
        assertEquals(ControlButtonView.ICON_STATUS, CommandPadMainBinding.iconForIndex(3), "icon 3");
        try {
            CommandPadMainBinding.iconForIndex(4);
            throw new AssertionError("bad icon index should fail");
        } catch (IllegalArgumentException expected) {
            // Expected.
        }
    }

    private static void assertEquals(String expected, String actual, String label) {
        if (!expected.equals(actual)) {
            throw new AssertionError(label + " expected " + expected + " but was " + actual);
        }
    }

    private static void assertEquals(int expected, int actual, String label) {
        if (expected != actual) {
            throw new AssertionError(label + " expected " + expected + " but was " + actual);
        }
    }

    private CommandPadMainBindingProbe() {
    }
}
