package dev.viboard.app.profile;

import dev.viboard.app.hid.HidReports;
import dev.viboard.app.hid.HidUsage;

import java.util.HashMap;
import java.util.Map;

public final class KeyboardDeckStoreProbe {
    public static void main(String[] args) {
        FakeSharedPreferences preferences = new FakeSharedPreferences(true);
        KeyboardDeckStore store = new KeyboardDeckStore(preferences);
        KeyboardDeckProfile defaults = store.load();
        String win = HostProfileDefaults.WINDOWS_ID;
        String mac = HostProfileDefaults.MACOS_ID;
        assertEquals("viboard_keyboard_deck", KeyboardDeckStore.preferencesName(mac), "existing storage");
        assertFalse(KeyboardDeckStore.preferencesName(mac).equals(KeyboardDeckStore.preferencesName(win)),
                "host-specific storage");
        FakeSharedPreferences winPrefs = new FakeSharedPreferences(true);
        verifyWindowsUpgrade();
        KeyboardDeckStore saved = new KeyboardDeckStore(new FakeSharedPreferences(true));
        assertFalse(saved.load().hasHold("MIC"), "hold is opt-in");
        assertTrue(saved.save(saved.load().withAction("MIC", KeyboardDeckSlot.HOLD,
                KeyboardDeckAction.keyboardShortcut("Right Command", 128, 0))
                .withAction("MIC", KeyboardDeckSlot.NORMAL,
                        KeyboardDeckAction.keyboardShortcut("Right Option", 64, 0))), "save hold and tap");
        assertShortcut(saved.load().actionFor("MIC", KeyboardDeckSlot.HOLD), 128, 0, "Right Command");
        assertTrue(saved.save(saved.load().withAction("MIC", KeyboardDeckSlot.HOLD,
                KeyboardDeckAction.disabled())), "turn off hold");
        assertFalse(saved.load().hasHold("MIC"), "hold stays off");
        assertShortcut(saved.load().actionFor("MIC", KeyboardDeckSlot.NORMAL), 64, 0, "Right Option");
        KeyboardDeckStore windows = new KeyboardDeckStore(winPrefs, win);
        assertShortcut(windows.load().actionFor("SPACE", KeyboardDeckSlot.FN),
                HidReports.MOD_LEFT_ALT, HidUsage.KEY_TAB, "Alt+Tab");
        assertShortcut(windows.load().actionFor("MIC", KeyboardDeckSlot.FN),
                HidReports.MOD_LEFT_GUI, HidUsage.KEY_SPACE, "Win+Space");
        assertTrue(windows.save(windows.load().withAction("MIC", KeyboardDeckSlot.NORMAL,
                KeyboardDeckAction.keyboardShortcut("Win+H", HidReports.MOD_LEFT_GUI, HidReports.KEY_H))),
                "save dictation");
        KeyboardDeckProfile reloaded = new KeyboardDeckStore(winPrefs, win).load();
        assertShortcut(reloaded.actionFor("MIC", KeyboardDeckSlot.NORMAL),
                HidReports.MOD_LEFT_GUI, HidReports.KEY_H, "Win+H");
        assertShortcut(reloaded.actionFor("COPY", KeyboardDeckSlot.NORMAL),
                HidReports.MOD_LEFT_CTRL, HidReports.KEY_C, "Ctrl+C");

        assertEquals(20, defaults.bindings().length, "default key count");
        assertShortcut(defaults.actionFor(KeyboardDeckDefaults.KEY_ALT_RIGHT, KeyboardDeckSlot.NORMAL),
                HidReports.MOD_RIGHT_ALT, 0, "Right Alt");
        assertShortcut(defaults.actionFor(KeyboardDeckDefaults.KEY_MIC, KeyboardDeckSlot.NORMAL),
                HidReports.MOD_LEFT_ALT, 0, "Left Alt");
        assertShortcut(defaults.actionFor(KeyboardDeckDefaults.KEY_CAPS, KeyboardDeckSlot.NORMAL),
                0, HidUsage.KEY_CAPS_LOCK, "Caps Lock");
        assertShortcut(defaults.actionFor(KeyboardDeckDefaults.KEY_COPY, KeyboardDeckSlot.NORMAL),
                HidReports.MOD_LEFT_GUI, HidReports.KEY_C, "Cmd+C");
        assertShortcut(defaults.actionFor(KeyboardDeckDefaults.KEY_SPACE, KeyboardDeckSlot.FN),
                HidReports.MOD_LEFT_GUI, HidUsage.KEY_TAB, "Cmd+Tab");
        assertKind(KeyboardDeckActionKind.DISABLED,
                defaults.actionFor(KeyboardDeckDefaults.KEY_ENTER, KeyboardDeckSlot.LONG_PRESS),
                "long press defaults disabled");

        KeyboardDeckProfile edited = defaults
                .withAction(KeyboardDeckDefaults.KEY_SPACE, KeyboardDeckSlot.LONG_PRESS,
                        KeyboardDeckAction.textCommand("Autocomplete prompt", "/autocomplete", true))
                .withAction(KeyboardDeckDefaults.KEY_MIC, KeyboardDeckSlot.NORMAL,
                        KeyboardDeckAction.systemAction("Screenshot", "screenshot"))
                .withAction(KeyboardDeckDefaults.KEY_DELETE, KeyboardDeckSlot.FN,
                        KeyboardDeckAction.disabled());
        assertTrue(store.save(edited), "save result");
        assertTrue(preferences.commitCalled(), "save uses commit");
        assertFalse(preferences.applyCalled(), "save avoids apply");

        KeyboardDeckProfile loaded = store.load();
        KeyboardDeckAction longPress = loaded.actionFor(KeyboardDeckDefaults.KEY_SPACE, KeyboardDeckSlot.LONG_PRESS);
        assertKind(KeyboardDeckActionKind.TEXT_COMMAND, longPress, "loaded long press kind");
        assertEquals("/autocomplete", longPress.text(), "loaded text command");
        assertTrue(longPress.sendEnterAfter(), "loaded send enter");
        assertEquals("screenshot",
                loaded.actionFor(KeyboardDeckDefaults.KEY_MIC, KeyboardDeckSlot.NORMAL).actionId(),
                "loaded system action id");
        assertKind(KeyboardDeckActionKind.DISABLED,
                loaded.actionFor(KeyboardDeckDefaults.KEY_DELETE, KeyboardDeckSlot.FN),
                "loaded disabled action");

        FakeSharedPreferences oldMicDefault = new FakeSharedPreferences(true);
        oldMicDefault.strings.put("deck.MIC.normal.kind", "SYSTEM_ACTION");
        oldMicDefault.strings.put("deck.MIC.normal.label", "Phone input");
        oldMicDefault.strings.put("deck.MIC.normal.action_id", "focus_draft");
        KeyboardDeckProfile migrated = new KeyboardDeckStore(oldMicDefault).load();
        assertShortcut(migrated.actionFor(KeyboardDeckDefaults.KEY_MIC, KeyboardDeckSlot.NORMAL),
                HidReports.MOD_LEFT_ALT, 0, "Left Alt");

        FakeSharedPreferences oldSpacePlan = new FakeSharedPreferences(true);
        oldSpacePlan.strings.put("deck.SPACE.normal.kind", "TEXT_COMMAND");
        oldSpacePlan.strings.put("deck.SPACE.normal.label", "Plan");
        oldSpacePlan.strings.put("deck.SPACE.normal.text", "/plan");
        KeyboardDeckProfile migratedSpace = new KeyboardDeckStore(oldSpacePlan).load();
        assertShortcut(migratedSpace.actionFor(KeyboardDeckDefaults.KEY_SPACE, KeyboardDeckSlot.NORMAL),
                0, HidUsage.KEY_SPACE, "Space");

        FakeSharedPreferences oldSpaceFn = new FakeSharedPreferences(true);
        oldSpaceFn.strings.put("deck.SPACE.fn.kind", "KEYBOARD_SHORTCUT");
        oldSpaceFn.strings.put("deck.SPACE.fn.label", "Ctrl+Space");
        oldSpaceFn.strings.put("deck.SPACE.fn.modifier", String.valueOf(HidReports.MOD_LEFT_CTRL));
        oldSpaceFn.strings.put("deck.SPACE.fn.usage", String.valueOf(HidUsage.KEY_SPACE));
        KeyboardDeckProfile migratedSpaceFn = new KeyboardDeckStore(oldSpaceFn).load();
        assertShortcut(migratedSpaceFn.actionFor(KeyboardDeckDefaults.KEY_SPACE, KeyboardDeckSlot.FN),
                HidReports.MOD_LEFT_GUI, HidUsage.KEY_TAB, "Cmd+Tab");

        FakeSharedPreferences oldMacCopyPaste = new FakeSharedPreferences(true);
        oldMacCopyPaste.strings.put("deck.COPY.normal.kind", "KEYBOARD_SHORTCUT");
        oldMacCopyPaste.strings.put("deck.COPY.normal.label", "Ctrl+C");
        oldMacCopyPaste.strings.put("deck.COPY.normal.modifier",
                String.valueOf(HidReports.MOD_LEFT_CTRL));
        oldMacCopyPaste.strings.put("deck.COPY.normal.usage",
                String.valueOf(HidReports.KEY_C));
        oldMacCopyPaste.strings.put("deck.PASTE.normal.kind", "KEYBOARD_SHORTCUT");
        oldMacCopyPaste.strings.put("deck.PASTE.normal.label", "Ctrl+V");
        oldMacCopyPaste.strings.put("deck.PASTE.normal.modifier",
                String.valueOf(HidReports.MOD_LEFT_CTRL));
        oldMacCopyPaste.strings.put("deck.PASTE.normal.usage",
                String.valueOf(HidReports.KEY_V));
        KeyboardDeckProfile migratedCopyPaste = new KeyboardDeckStore(oldMacCopyPaste).load();
        assertShortcut(migratedCopyPaste.actionFor(KeyboardDeckDefaults.KEY_COPY, KeyboardDeckSlot.NORMAL),
                HidReports.MOD_LEFT_GUI, HidReports.KEY_C, "Cmd+C");
        assertShortcut(migratedCopyPaste.actionFor(KeyboardDeckDefaults.KEY_PASTE, KeyboardDeckSlot.NORMAL),
                HidReports.MOD_LEFT_GUI, HidReports.KEY_V, "Cmd+V");

        assertTrue(oldMacCopyPaste.applyCalled(), "persist migration before next load");
        KeyboardDeckStore updated = new KeyboardDeckStore(oldMacCopyPaste);
        KeyboardDeckProfile chosen = migratedCopyPaste
                .withAction("COPY", KeyboardDeckSlot.NORMAL, KeyboardDeckAction.keyboardShortcut(
                        "Ctrl+C", HidReports.MOD_LEFT_CTRL, HidReports.KEY_C))
                .withAction("PASTE", KeyboardDeckSlot.NORMAL, KeyboardDeckAction.keyboardShortcut(
                        "Ctrl+V", HidReports.MOD_LEFT_CTRL, HidReports.KEY_V))
                .withAction("SPACE", KeyboardDeckSlot.FN, KeyboardDeckAction.keyboardShortcut(
                        "Ctrl+Space", HidReports.MOD_LEFT_CTRL, HidUsage.KEY_SPACE))
                .withAction("SPACE", KeyboardDeckSlot.NORMAL, KeyboardDeckAction.textCommand(
                        "/plan", "/plan", true));
        assertTrue(updated.save(chosen), "explicit shortcuts after upgrade");
        KeyboardDeckProfile again = new KeyboardDeckStore(oldMacCopyPaste).load();
        assertShortcut(again.actionFor("COPY", KeyboardDeckSlot.NORMAL),
                HidReports.MOD_LEFT_CTRL, HidReports.KEY_C, "Ctrl+C");
        assertShortcut(again.actionFor("PASTE", KeyboardDeckSlot.NORMAL),
                HidReports.MOD_LEFT_CTRL, HidReports.KEY_V, "Ctrl+V");
        assertShortcut(again.actionFor("SPACE", KeyboardDeckSlot.FN),
                HidReports.MOD_LEFT_CTRL, HidUsage.KEY_SPACE, "Ctrl+Space");
        assertEquals("/plan", again.actionFor("SPACE", KeyboardDeckSlot.NORMAL).text(), "explicit /plan");

        FakeSharedPreferences corrupted = new FakeSharedPreferences(true);
        corrupted.strings.put("deck.SPACE.long_press.kind", "KEYBOARD_SHORTCUT");
        corrupted.strings.put("deck.SPACE.long_press.label", "Bad shortcut");
        corrupted.strings.put("deck.SPACE.long_press.usage", "0");
        KeyboardDeckProfile recovered = new KeyboardDeckStore(corrupted).load();
        assertKind(KeyboardDeckActionKind.DISABLED,
                recovered.actionFor(KeyboardDeckDefaults.KEY_SPACE, KeyboardDeckSlot.LONG_PRESS),
                "corrupt shortcut falls back");

        FakeSharedPreferences failing = new FakeSharedPreferences(false);
        KeyboardDeckStore failingStore = new KeyboardDeckStore(failing);
        assertFalse(failingStore.save(edited), "failed save result");
        assertKind(KeyboardDeckActionKind.DISABLED,
                failingStore.load().actionFor(KeyboardDeckDefaults.KEY_SPACE, KeyboardDeckSlot.LONG_PRESS),
                "failed save keeps defaults");

        System.out.println("KeyboardDeckStoreProbe passed");
    }

    private static void verifyWindowsUpgrade() {
        String win = HostProfileDefaults.WINDOWS_ID;
        for (String version : new String[]{null, "1"}) {
            FakeSharedPreferences prefs = new FakeSharedPreferences(true);
            KeyboardDeckStore store = new KeyboardDeckStore(prefs, win);
            KeyboardDeckProfile previous = store.load()
                    .withAction("MIC", KeyboardDeckSlot.NORMAL,
                            KeyboardDeckAction.keyboardShortcut("Right Alt", HidReports.MOD_RIGHT_ALT, 0))
                    .withAction("SPACE", KeyboardDeckSlot.FN,
                            KeyboardDeckAction.keyboardShortcut("Cmd+Tab", HidReports.MOD_LEFT_GUI, HidUsage.KEY_TAB));
            assertTrue(store.save(previous), "previous Windows deck");
            if (version == null) prefs.strings.remove("deck.schema");
            else prefs.strings.put("deck.schema", version);
            KeyboardDeckProfile migrated = store.load();
            assertShortcut(migrated.actionFor("SPACE", KeyboardDeckSlot.FN),
                    HidReports.MOD_LEFT_ALT, HidUsage.KEY_TAB, "Alt+Tab");
            assertShortcut(migrated.actionFor("MIC", KeyboardDeckSlot.NORMAL),
                    HidReports.MOD_RIGHT_ALT, 0, "Right Alt");
            assertEquals("2", prefs.strings.get("deck.schema"), "updated Windows schema");
            assertTrue(store.save(migrated.withAction("SPACE", KeyboardDeckSlot.FN,
                    KeyboardDeckAction.keyboardShortcut("Win+Tab", HidReports.MOD_LEFT_GUI, HidUsage.KEY_TAB))),
                    "explicit task view");
            assertShortcut(store.load().actionFor("SPACE", KeyboardDeckSlot.FN),
                    HidReports.MOD_LEFT_GUI, HidUsage.KEY_TAB, "Win+Tab");
            assertTrue(store.save(previous.withAction("SPACE", KeyboardDeckSlot.FN,
                    KeyboardDeckAction.keyboardShortcut("Ctrl+Space", HidReports.MOD_LEFT_CTRL, HidUsage.KEY_SPACE))),
                    "custom V1 shortcut");
            prefs.strings.put("deck.schema", "1");
            assertShortcut(store.load().actionFor("SPACE", KeyboardDeckSlot.FN),
                    HidReports.MOD_LEFT_CTRL, HidUsage.KEY_SPACE, "Ctrl+Space");
        }
    }

    private static void assertShortcut(
            KeyboardDeckAction action,
            int modifier,
            int usage,
            String label) {
        assertKind(KeyboardDeckActionKind.KEYBOARD_SHORTCUT, action, label + " kind");
        assertEquals(modifier, action.modifier(), label + " modifier");
        assertEquals(usage, action.usage(), label + " usage");
        assertEquals(label, action.label(), label + " label");
    }

    private static void assertKind(KeyboardDeckActionKind expected, KeyboardDeckAction action, String label) {
        if (action.kind() != expected) {
            throw new AssertionError(label + " expected " + expected + " but was " + action.kind());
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

    private static void assertTrue(boolean value, String label) {
        if (!value) {
            throw new AssertionError(label + " expected true");
        }
    }

    private static void assertFalse(boolean value, String label) {
        if (value) {
            throw new AssertionError(label + " expected false");
        }
    }

    private static final class FakeSharedPreferences implements KeyboardDeckPersistence.Preferences {
        private final Map<String, String> strings = new HashMap<>();
        private final boolean commitResult;
        private boolean commitCalled;
        private boolean applyCalled;

        FakeSharedPreferences(boolean commitResult) {
            this.commitResult = commitResult;
        }

        boolean commitCalled() {
            return commitCalled;
        }

        boolean applyCalled() {
            return applyCalled;
        }

        @Override
        public String getString(String key, String defaultValue) {
            return strings.containsKey(key) ? strings.get(key) : defaultValue;
        }

        @Override
        public KeyboardDeckPersistence.Editor edit() {
            return new FakeEditor();
        }

        private final class FakeEditor implements KeyboardDeckPersistence.Editor {
            private final Map<String, String> pending = new HashMap<>();

            @Override
            public KeyboardDeckPersistence.Editor putString(String key, String value) {
                pending.put(key, value);
                return this;
            }

            @Override
            public boolean commit() {
                commitCalled = true;
                if (commitResult) {
                    strings.putAll(pending);
                }
                return commitResult;
            }

            @Override
            public void apply() {
                applyCalled = true;
                strings.putAll(pending);
            }
        }
    }

    private KeyboardDeckStoreProbe() {
    }
}
