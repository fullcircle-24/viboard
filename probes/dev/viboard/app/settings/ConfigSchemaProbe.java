package dev.viboard.app.settings;

import dev.viboard.app.profile.CommandPadAction;
import dev.viboard.app.profile.CommandPadCommand;
import dev.viboard.app.profile.CommandPadLayer;
import dev.viboard.app.profile.CommandPadProfileSet;
import dev.viboard.app.profile.HostProfileDefaults;
import dev.viboard.app.profile.KeyboardDeckAction;
import dev.viboard.app.profile.KeyboardDeckDefaults;
import dev.viboard.app.profile.KeyboardDeckProfile;
import dev.viboard.app.profile.KeyboardDeckSlot;
import dev.viboard.app.profile.ToolProfileDefaults;
import dev.viboard.app.profile.ToolProfileSet;

public final class ConfigSchemaProbe {
    public static void main(String[] args) {
        assertDefaults();
        assertEditedSnapshot();
        assertVersionAndFallbacks();
        System.out.println("ConfigSchemaProbe passed");
    }

    private static void assertDefaults() {
        ConfigSchema schema = ConfigSchema.defaults();
        assertEquals(1, schema.version(), "version");
        assertEquals("viboard.config", schema.formatId(), "format id");
        assertEquals("viboard.config/v1", schema.formatVersionLabel(), "format label");
        assertEquals("zh", schema.appSettings().languageId(), "default language");
        assertEquals("hardware_dark", schema.appSettings().themeId(), "default theme");
        assertEquals("codex", schema.toolProfiles().launchProfile().id(), "launch tool");
        assertEquals("/plan", schema.commandPadProfiles()
                .matrixForTool(ToolProfileDefaults.CODEX_ID)
                .commandAt(CommandPadLayer.NORMAL, 0)
                .actionText(), "default command");
        assertEquals("Left Alt", schema.keyboardDeckProfile()
                .actionFor(KeyboardDeckDefaults.KEY_MIC, KeyboardDeckSlot.NORMAL)
                .label(), "default mic");
        assertEquals(5, schema.sectionIds().length, "section count");
        assertTrue(schema.includesSection(ConfigSchema.SECTION_HOST_PROFILE), "host section");
        assertTrue(schema.hostProfile().proven(), "macos proven");
        assertTrue(schema.hostDefaultMappingsAvailable(), "macos defaults available");
        assertTrue(schema.hostPresetMappingsAvailable(), "macos preset available");
    }

    private static void assertEditedSnapshot() {
        ToolProfileSet toolProfiles = ToolProfileDefaults.profileSet()
                .withDefaultProfile(ToolProfileDefaults.CURSOR_ID)
                .moveProfile(ToolProfileDefaults.ANTIGRAVITY_ID, -3);
        CommandPadProfileSet commandPads = CommandPadProfileSet.defaults()
                .withCommand(ToolProfileDefaults.CODEX_ID, CommandPadLayer.FN, 3,
                        CommandPadCommand.of("Config",
                                CommandPadAction.textCommand("/config edited", true, false)));
        KeyboardDeckProfile keyboardDeck = KeyboardDeckProfile.defaults()
                .withAction(KeyboardDeckDefaults.KEY_SPACE, KeyboardDeckSlot.LONG_PRESS,
                        KeyboardDeckAction.textCommand("Autocomplete prompt", "/autocomplete", true));
        ConfigSchema schema = ConfigSchema.snapshot(
                AppSettings.of("ja", "warm_code"),
                toolProfiles,
                commandPads,
                keyboardDeck,
                HostProfileDefaults.WINDOWS_ID);

        assertEquals("ja", schema.appSettings().languageId(), "edited language");
        assertEquals("warm_code", schema.appSettings().themeId(), "edited theme");
        assertEquals(ToolProfileDefaults.CURSOR_ID,
                schema.toolProfiles().launchProfile().id(), "edited launch tool");
        assertEquals(ToolProfileDefaults.ANTIGRAVITY_ID,
                schema.toolProfiles().profiles()[0].id(), "edited order");
        assertEquals("/config edited", schema.commandPadProfiles()
                .matrixForTool(ToolProfileDefaults.CODEX_ID)
                .commandAt(CommandPadLayer.FN, 3)
                .actionText(), "edited command");
        assertEquals("/autocomplete", schema.keyboardDeckProfile()
                .actionFor(KeyboardDeckDefaults.KEY_SPACE, KeyboardDeckSlot.LONG_PRESS)
                .text(), "edited deck");
        assertEquals(HostProfileDefaults.WINDOWS_ID, schema.hostProfileId(), "windows host");
        assertFalse(schema.hostDefaultMappingsAvailable(), "windows defaults unproven");
        assertTrue(schema.hostPresetMappingsAvailable(), "windows preset available");
        assertContains(schema.hostCaveat(), "editable", "windows caveat");
    }

    private static void assertVersionAndFallbacks() {
        assertTrue(ConfigSchema.isSupportedVersion(1), "version 1 supported");
        assertFalse(ConfigSchema.isSupportedVersion(0), "version 0 unsupported");
        assertFalse(ConfigSchema.isSupportedVersion(2), "version 2 unsupported");
        expectFailure(() -> ConfigSchema.of(2, null, null, null, null, null), "future version");
        ConfigSchema fallback = ConfigSchema.snapshot(null, null, null, null, "missing");
        assertEquals(HostProfileDefaults.MACOS_ID, fallback.hostProfileId(), "host fallback");
        assertEquals("codex", fallback.toolProfiles().launchProfile().id(), "tool fallback");
        assertEquals("zh", fallback.appSettings().languageId(), "app fallback");
    }

    private static void expectFailure(Runnable runnable, String label) {
        try {
            runnable.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError(label + " expected failure");
    }

    private static void assertContains(String value, String expected, String label) {
        if (value == null || !value.contains(expected)) {
            throw new AssertionError(label + " missing " + expected + " in " + value);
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

    private ConfigSchemaProbe() {
    }
}
