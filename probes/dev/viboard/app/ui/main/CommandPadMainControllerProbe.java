package dev.viboard.app.ui.main;

import dev.viboard.app.profile.CommandPadAction;
import dev.viboard.app.profile.CommandPadCommand;
import dev.viboard.app.profile.CommandPadLayer;
import dev.viboard.app.profile.CommandPadProfileSet;
import dev.viboard.app.profile.ToolProfileDefaults;

public final class CommandPadMainControllerProbe {
    public static void main(String[] args) {
        assertUnavailableAction();
        assertDefaultNormalAction();
        assertDefaultFnAction();
        assertEditedAction();
        System.out.println("CommandPadMainControllerProbe passed");
    }

    private static void assertUnavailableAction() {
        CommandPadMainController controller = new CommandPadMainController();
        CommandPadMainController.Action action = controller.actionFor(
                0, ToolProfileDefaults.CODEX_ID, "Codex", false, false);
        assertFalse(action.shouldSend(), "unavailable should not send");
        assertEquals("Command pad cannot send until HID is connected.",
                action.message(false, 0), "unavailable message");
    }

    private static void assertDefaultNormalAction() {
        CommandPadMainController controller = new CommandPadMainController();
        CommandPadMainController.Action action = controller.actionFor(
                0, ToolProfileDefaults.CODEX_ID, "Codex", false, true);
        assertTrue(action.shouldSend(), "normal should send");
        assertEquals("/plan\n", action.text(), "normal text");
        assertEquals("command pad Codex Normal Plan type returned true with 12 keyboard reports.",
                action.message(true, 12), "normal message");
    }

    private static void assertDefaultFnAction() {
        CommandPadMainController controller = new CommandPadMainController();
        CommandPadMainController.Action action = controller.actionFor(
                0, ToolProfileDefaults.CODEX_ID, "Codex", true, true);
        assertTrue(action.shouldSend(), "fn should send");
        assertEquals("/model\n", action.text(), "fn text");
    }

    private static void assertEditedAction() {
        CommandPadMainController controller = new CommandPadMainController();
        controller.setProfiles(CommandPadProfileSet.defaults().withCommand(
                ToolProfileDefaults.CURSOR_ID,
                CommandPadLayer.FN,
                2,
                CommandPadCommand.of("Diff", CommandPadAction.textCommand("Review diff deeply.", true, true))));
        CommandPadMainController.Action action = controller.actionFor(
                2, ToolProfileDefaults.CURSOR_ID, "Cursor", true, true);
        assertEquals("Review diff deeply.\n", action.text(), "edited text");
        assertTrue(action.clearDraftBefore(), "edited clear draft");
    }

    private static void assertEquals(String expected, String actual, String label) {
        if (!expected.equals(actual)) {
            throw new AssertionError(label + " expected " + expected + " but was " + actual);
        }
    }

    private static void assertTrue(boolean value, String label) {
        if (!value) {
            throw new AssertionError(label);
        }
    }

    private static void assertFalse(boolean value, String label) {
        if (value) {
            throw new AssertionError(label);
        }
    }

    private CommandPadMainControllerProbe() {
    }
}
