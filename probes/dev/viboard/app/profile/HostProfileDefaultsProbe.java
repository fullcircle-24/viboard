package dev.viboard.app.profile;

import dev.viboard.app.hid.HidReports;
import dev.viboard.app.hid.HidUsage;

public final class HostProfileDefaultsProbe {
    public static void main(String[] args) {
        assertHostRoster();
        assertMacosCommandPadDefaults();
        assertMacosKeyboardDeckDefaults();
        assertConditionalHostPresetMappings();
        assertProvenDefaultBoundaries();
        assertValidation();
        System.out.println("HostProfileDefaultsProbe passed");
    }

    private static void assertHostRoster() {
        HostProfile[] profiles = HostProfileDefaults.profiles();
        assertEquals(3, profiles.length, "profile count");
        assertEquals(HostProfileDefaults.MACOS_ID, profiles[0].id(), "default profile id");
        assertTrue(HostProfileDefaults.defaultProfile().proven(), "macOS proven");
        assertTrue(HostProfileDefaults.defaultProfile().defaultMappingsAvailable(),
                "macOS mappings available");
        assertTrue(HostProfileDefaults.forId(HostProfileDefaults.WINDOWS_ID).presetMappingsAvailable(),
                "Windows preset mappings available");
        assertTrue(HostProfileDefaults.forId(HostProfileDefaults.LINUX_ID).presetMappingsAvailable(),
                "Linux preset mappings available");
        assertFalse(HostProfileDefaults.forId(HostProfileDefaults.WINDOWS_ID).defaultMappingsAvailable(),
                "Windows default mappings not proven");
        assertFalse(HostProfileDefaults.forId(HostProfileDefaults.LINUX_ID).defaultMappingsAvailable(),
                "Linux default mappings not proven");
        assertEquals(1, HostProfileDefaults.provenProfiles().length, "proven count");
        assertEquals(2, HostProfileDefaults.conditionalProfiles().length, "conditional count");
        assertEquals(3, HostProfileDefaults.presets().length, "preset count");
        assertEquals(HostProfileDefaults.MACOS_ID,
                HostProfileDefaults.forId("missing").id(),
                "unknown host fallback");
    }

    private static void assertMacosCommandPadDefaults() {
        CommandPadProfileSet set =
                CommandPadProfileSet.defaultsForHost(HostProfileDefaults.MACOS_ID);
        CommandPadMatrix codex = set.matrixForTool(ToolProfileDefaults.CODEX_ID);
        assertCommand(codex.commandAt(CommandPadLayer.NORMAL, 0), "Plan", "/plan", "codex plan");
        assertCommand(codex.commandAt(CommandPadLayer.FN, 1), "Perms", "/permissions", "codex perms");

        CommandPadMatrix cursor = set.matrixForTool(ToolProfileDefaults.CURSOR_ID);
        assertCommand(cursor.commandAt(CommandPadLayer.FN, 2),
                "Diff", "Review the current diff.", "cursor diff");
    }

    private static void assertMacosKeyboardDeckDefaults() {
        KeyboardDeckProfile profile =
                KeyboardDeckProfile.defaultsForHost(HostProfileDefaults.MACOS_ID);
        KeyboardDeckAction copy = profile.actionFor(KeyboardDeckDefaults.KEY_COPY, KeyboardDeckSlot.NORMAL);
        assertEquals("Cmd+C", copy.label(), "copy normal label");
        assertEquals(HidReports.MOD_LEFT_GUI, copy.modifier(), "copy normal modifier");
        assertEquals(HidReports.KEY_C, copy.usage(), "copy normal usage");
        KeyboardDeckAction paste = profile.actionFor(KeyboardDeckDefaults.KEY_PASTE, KeyboardDeckSlot.NORMAL);
        assertEquals("Cmd+V", paste.label(), "paste normal label");
        assertEquals(HidReports.MOD_LEFT_GUI, paste.modifier(), "paste normal modifier");
        assertEquals(HidReports.KEY_V, paste.usage(), "paste normal usage");

        KeyboardDeckAction enterFn = profile.actionFor(KeyboardDeckDefaults.KEY_ENTER, KeyboardDeckSlot.FN);
        assertEquals("Cmd+Enter", enterFn.label(), "enter fn label");
        assertEquals(HidReports.MOD_LEFT_GUI, enterFn.modifier(), "enter fn modifier");
        assertEquals(HidUsage.KEY_ENTER, enterFn.usage(), "enter fn usage");

        KeyboardDeckAction mic = profile.actionFor(KeyboardDeckDefaults.KEY_MIC, KeyboardDeckSlot.NORMAL);
        assertEquals("Left Alt", mic.label(), "mic normal label");
        assertEquals(HidReports.MOD_LEFT_ALT, mic.modifier(), "mic normal modifier");
        assertEquals(0, mic.usage(), "mic normal usage");
        KeyboardDeckAction micFn = profile.actionFor(KeyboardDeckDefaults.KEY_MIC, KeyboardDeckSlot.FN);
        assertEquals("Left Alt", micFn.label(), "mic fn label");
        assertEquals(HidReports.MOD_LEFT_ALT, micFn.modifier(), "mic fn modifier");
        assertEquals(0, micFn.usage(), "mic fn usage");
    }

    private static void assertConditionalHostPresetMappings() {
        HostDefaultPreset windows = HostProfileDefaults.presetFor(HostProfileDefaults.WINDOWS_ID);
        assertTrue(windows.conditional(), "Windows preset conditional");
        assertCommand(windows.commandPadProfileSet()
                        .matrixForTool(ToolProfileDefaults.CODEX_ID)
                        .commandAt(CommandPadLayer.NORMAL, 0),
                "Plan", "/plan", "windows codex plan");
        KeyboardDeckAction windowsEnter = windows.keyboardDeckProfile()
                .actionFor(KeyboardDeckDefaults.KEY_ENTER, KeyboardDeckSlot.FN);
        assertEquals("Ctrl+Enter", windowsEnter.label(), "windows enter fn");
        assertEquals(HidReports.MOD_LEFT_CTRL, windowsEnter.modifier(), "windows enter modifier");
        KeyboardDeckAction windowsCopy = windows.keyboardDeckProfile()
                .actionFor(KeyboardDeckDefaults.KEY_COPY, KeyboardDeckSlot.NORMAL);
        assertEquals("Ctrl+C", windowsCopy.label(), "windows copy normal");
        assertEquals(HidReports.MOD_LEFT_CTRL, windowsCopy.modifier(), "windows copy modifier");
        KeyboardDeckAction windowsMeta = windows.keyboardDeckProfile()
                .actionFor(KeyboardDeckDefaults.KEY_CMD, KeyboardDeckSlot.NORMAL);
        assertEquals("Win", windowsMeta.label(), "windows gui key label");
        assertEquals(HidReports.MOD_LEFT_GUI, windowsMeta.modifier(), "windows gui modifier");
        KeyboardDeckAction windowsIme = windows.keyboardDeckProfile()
                .actionFor(KeyboardDeckDefaults.KEY_MIC, KeyboardDeckSlot.FN);
        assertEquals("Win+Space", windowsIme.label(), "windows ime fn");
        assertEquals(HidReports.MOD_LEFT_GUI, windowsIme.modifier(), "windows ime modifier");

        HostDefaultPreset linux = HostProfileDefaults.presetFor(HostProfileDefaults.LINUX_ID);
        assertTrue(linux.conditional(), "Linux preset conditional");
        KeyboardDeckAction linuxEnter = linux.keyboardDeckProfile()
                .actionFor(KeyboardDeckDefaults.KEY_ENTER, KeyboardDeckSlot.FN);
        assertEquals("Ctrl+Enter", linuxEnter.label(), "linux enter fn");
        assertEquals(HidReports.MOD_LEFT_CTRL, linuxEnter.modifier(), "linux enter modifier");
        KeyboardDeckAction linuxPaste = linux.keyboardDeckProfile()
                .actionFor(KeyboardDeckDefaults.KEY_PASTE, KeyboardDeckSlot.NORMAL);
        assertEquals("Ctrl+V", linuxPaste.label(), "linux paste normal");
        assertEquals(HidReports.MOD_LEFT_CTRL, linuxPaste.modifier(), "linux paste modifier");
        KeyboardDeckAction linuxIme = linux.keyboardDeckProfile()
                .actionFor(KeyboardDeckDefaults.KEY_MIC, KeyboardDeckSlot.FN);
        assertEquals("Ctrl+Space", linuxIme.label(), "linux ime fn");
        assertEquals(HidReports.MOD_LEFT_CTRL, linuxIme.modifier(), "linux ime modifier");
    }

    private static void assertProvenDefaultBoundaries() {
        expectFailure(() -> CommandPadProfileSet.defaultsForHost(HostProfileDefaults.WINDOWS_ID),
                "windows command pad defaults");
        expectFailure(() -> KeyboardDeckProfile.defaultsForHost(HostProfileDefaults.LINUX_ID),
                "linux keyboard deck defaults");
    }

    private static void assertValidation() {
        expectFailure(() -> HostProfile.of(
                "",
                "Bad",
                "Bad",
                HostProfile.SupportStatus.PROVEN,
                true,
                true,
                "note"),
                "empty id");
        expectFailure(() -> HostProfile.of(
                "bad",
                "Bad",
                "Bad",
                HostProfile.SupportStatus.CONDITIONAL,
                true,
                true,
                "note"),
                "conditional mappings");
        expectFailure(() -> HostProfile.of(
                "bad",
                "Bad",
                "Bad",
                HostProfile.SupportStatus.PROVEN,
                true,
                false,
                "note"),
                "default without preset mappings");
    }

    private static void assertCommand(
            CommandPadCommand command,
            String expectedLabel,
            String expectedText,
            String label) {
        assertEquals(expectedLabel, command.label(), label + " label");
        assertEquals(expectedText, command.actionText(), label + " text");
        assertTrue(command.sendEnterAfter(), label + " sends enter");
    }

    private static void expectFailure(Runnable runnable, String label) {
        try {
            runnable.run();
            throw new AssertionError(label + " should fail");
        } catch (IllegalArgumentException expected) {
            // Expected.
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

    private static void assertEquals(Object expected, Object actual, String label) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(label + " expected " + expected + " got " + actual);
        }
    }

    private HostProfileDefaultsProbe() {
    }
}
