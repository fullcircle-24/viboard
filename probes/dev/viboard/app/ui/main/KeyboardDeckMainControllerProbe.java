package dev.viboard.app.ui.main;

import dev.viboard.app.hid.HidReports;
import dev.viboard.app.hid.HidUsage;
import dev.viboard.app.input.TextTyper;
import dev.viboard.app.profile.HostProfileDefaults;
import dev.viboard.app.profile.KeyboardDeckAction;
import dev.viboard.app.profile.KeyboardDeckDefaults;
import dev.viboard.app.profile.KeyboardDeckProfile;
import dev.viboard.app.profile.KeyboardDeckSlot;

public final class KeyboardDeckMainControllerProbe {
    public static void main(String[] args) {
        assertMicBindings();
        assertWindowSwitch(HostProfileDefaults.MACOS_ID, "Cmd+Tab", HidReports.MOD_LEFT_GUI);
        assertWindowSwitch(HostProfileDefaults.WINDOWS_ID, "Alt+Tab", HidReports.MOD_LEFT_ALT);
        assertEditedNormalTextCommandSendsEnter();
        assertEditedFnShortcutIsSelected();
        assertEditedLongPressTextCommandIsSelected();
        assertDisconnectedAndDisabledActionsDoNotSend();
        System.out.println("KeyboardDeckMainControllerProbe passed");
    }

    private static void assertWindowSwitch(String host, String caption, int modifier) {
        KeyboardDeckMainController controller = new KeyboardDeckMainController();
        controller.setProfile(HostProfileDefaults.keyboardDeckPresetFor(host));
        KeyboardDeckLayout.Entry key = KeyboardDeckLayout.entryFor(KeyboardDeckLayout.Key.SPACE);
        boolean windows = HostProfileDefaults.WINDOWS_ID.equals(host);
        assertTrue(caption.equals(KeyboardDeckMainControls.displayFnLabel(key, windows, controller.profile())),
                "keycap follows host binding");
        FakeShortcutSender sender = new FakeShortcutSender();
        controller.send(key, KeyboardDeckSlot.NORMAL, true, true, new TextTyper(), new FakeEmitter(), sender);
        assertEquals(modifier, sender.lastModifier, "app switch modifier");
        assertEquals(HidUsage.KEY_TAB, sender.lastUsage, "app switch usage");
        controller.send(key, KeyboardDeckSlot.NORMAL, false, true, new TextTyper(), new FakeEmitter(), sender);
        assertEquals(0, sender.lastModifier, "plain space modifier");
        assertEquals(HidUsage.KEY_SPACE, sender.lastUsage, "plain space usage");
        controller.setProfile(controller.profile().withAction("SPACE", KeyboardDeckSlot.FN,
                KeyboardDeckAction.keyboardShortcut("Win+Tab", HidReports.MOD_LEFT_GUI, HidUsage.KEY_TAB)));
        assertTrue("Win+Tab".equals(KeyboardDeckMainControls.displayFnLabel(key, windows, controller.profile())),
                "keycap follows custom assignment");
    }

    private static void assertMicBindings() {
        KeyboardDeckMainController c = new KeyboardDeckMainController();
        c.setProfile(KeyboardDeckProfile.defaults()
                .withAction("MIC", KeyboardDeckSlot.FN, KeyboardDeckAction.keyboardShortcut(
                        "Ctrl+Space", HidReports.MOD_LEFT_CTRL, HidUsage.KEY_SPACE))
                .withAction("MIC", KeyboardDeckSlot.LONG_PRESS, KeyboardDeckAction.keyboardShortcut(
                        "Right Alt", HidReports.MOD_RIGHT_ALT, 0)));
        KeyboardDeckLayout.Entry mic = KeyboardDeckLayout.entryFor(KeyboardDeckLayout.Key.MIC);
        FakeShortcutSender out = new FakeShortcutSender();
        FakeEmitter emitter = new FakeEmitter();
        c.send(mic, KeyboardDeckSlot.NORMAL, false, true, new TextTyper(), emitter, out);
        assertEquals(HidReports.MOD_LEFT_ALT, out.lastModifier, "tap");
        assertEquals(0, out.lastUsage, "modifier-only");
        c.send(mic, KeyboardDeckSlot.NORMAL, true, true, new TextTyper(), emitter, out);
        assertEquals(HidReports.MOD_LEFT_CTRL, out.lastModifier, "FN");
        assertEquals(HidUsage.KEY_SPACE, out.lastUsage, "FN key");
        c.send(mic, KeyboardDeckSlot.LONG_PRESS, true, true, new TextTyper(), emitter, out);
        assertEquals(HidReports.MOD_RIGHT_ALT, out.lastModifier, "long press overrides FN");
        c.send(mic, KeyboardDeckSlot.NORMAL, false, false, new TextTyper(), emitter, out);
        assertEquals(3, out.count, "no shortcut while disconnected");
        assertEquals(0, emitter.reportCount, "no typed text");
    }

    private static void assertEditedNormalTextCommandSendsEnter() {
        KeyboardDeckMainController controller = controllerWith(
                KeyboardDeckDefaults.KEY_SPACE,
                KeyboardDeckSlot.NORMAL,
                KeyboardDeckAction.textCommand("/review", "/review", true));
        FakeEmitter emitter = new FakeEmitter();
        FakeShortcutSender shortcuts = new FakeShortcutSender();
        KeyboardDeckMainController.Action action = controller.actionFor(
                KeyboardDeckLayout.entryFor(KeyboardDeckLayout.Key.SPACE),
                KeyboardDeckSlot.NORMAL,
                true);

        KeyboardDeckMainController.SendResult result =
                action.send(new TextTyper(), emitter, shortcuts);

        assertTrue(action.shouldSend(), "normal edited text should send");
        assertTrue(result.ok(), "normal edited text result");
        assertEquals(14, emitter.reportCount, "typed /review report count");
        assertEquals(1, shortcuts.count, "send Enter shortcut count");
        assertEquals(HidUsage.KEY_ENTER, shortcuts.lastUsage, "send Enter usage");
        assertEquals(16, result.reportCount(), "normal text plus enter report count");
    }

    private static void assertEditedFnShortcutIsSelected() {
        KeyboardDeckMainController controller = controllerWith(
                KeyboardDeckDefaults.KEY_ENTER,
                KeyboardDeckSlot.FN,
                KeyboardDeckAction.keyboardShortcut("Ctrl+Space", HidReports.MOD_LEFT_CTRL, HidUsage.KEY_SPACE));
        FakeShortcutSender shortcuts = new FakeShortcutSender();

        KeyboardDeckMainController.SendResult result = controller.actionFor(
                KeyboardDeckLayout.entryFor(KeyboardDeckLayout.Key.ENTER),
                KeyboardDeckSlot.FN,
                true).send(new TextTyper(), new FakeEmitter(), shortcuts);

        assertTrue(result.ok(), "fn shortcut result");
        assertEquals(1, shortcuts.count, "fn shortcut count");
        assertEquals(HidReports.MOD_LEFT_CTRL, shortcuts.lastModifier, "fn shortcut modifier");
        assertEquals(HidUsage.KEY_SPACE, shortcuts.lastUsage, "fn shortcut usage");
    }

    private static void assertEditedLongPressTextCommandIsSelected() {
        KeyboardDeckMainController controller = controllerWith(
                KeyboardDeckDefaults.KEY_TAB,
                KeyboardDeckSlot.LONG_PRESS,
                KeyboardDeckAction.textCommand("/status", "/status", false));
        FakeEmitter emitter = new FakeEmitter();

        KeyboardDeckMainController.SendResult result = controller.actionFor(
                KeyboardDeckLayout.entryFor(KeyboardDeckLayout.Key.TAB),
                KeyboardDeckSlot.LONG_PRESS,
                true).send(new TextTyper(), emitter, new FakeShortcutSender());

        assertTrue(result.ok(), "long press text result");
        assertEquals(14, emitter.reportCount, "typed /status report count");
        assertEquals(14, result.reportCount(), "long press text report count");
    }

    private static void assertDisconnectedAndDisabledActionsDoNotSend() {
        KeyboardDeckMainController controller = controllerWith(
                KeyboardDeckDefaults.KEY_SPACE,
                KeyboardDeckSlot.LONG_PRESS,
                KeyboardDeckAction.disabled());
        KeyboardDeckMainController.Action disconnected = controller.actionFor(
                KeyboardDeckLayout.entryFor(KeyboardDeckLayout.Key.SPACE),
                KeyboardDeckSlot.NORMAL,
                false);
        KeyboardDeckMainController.Action disabled = controller.actionFor(
                KeyboardDeckLayout.entryFor(KeyboardDeckLayout.Key.SPACE),
                KeyboardDeckSlot.LONG_PRESS,
                true);

        assertFalse(disconnected.shouldSend(), "disconnected action should not send");
        assertFalse(disabled.shouldSend(), "disabled long press action should not send");
    }

    private static KeyboardDeckMainController controllerWith(
            String keyId,
            KeyboardDeckSlot slot,
            KeyboardDeckAction action) {
        KeyboardDeckMainController controller = new KeyboardDeckMainController();
        KeyboardDeckProfile profile = KeyboardDeckProfile.defaults().withAction(keyId, slot, action);
        controller.setProfile(profile);
        return controller;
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

    private static void assertEquals(int expected, int actual, String label) {
        if (expected != actual) {
            throw new AssertionError(label + " expected " + expected + " but was " + actual);
        }
    }

    private static final class FakeEmitter implements TextTyper.KeyEmitter {
        private int reportCount;

        @Override
        public boolean send(int modifier, int usage) {
            reportCount++;
            return true;
        }
    }

    private static final class FakeShortcutSender implements KeyboardDeckMainController.ShortcutSender {
        private int count;
        private int lastModifier;
        private int lastUsage;

        @Override
        public boolean send(String label, int modifier, int usage) {
            count++;
            lastModifier = modifier;
            lastUsage = usage;
            return true;
        }
    }

    private KeyboardDeckMainControllerProbe() {
    }
}
