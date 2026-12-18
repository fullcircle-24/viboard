package dev.viboard.app.settings;

import dev.viboard.app.profile.CommandPadAction;
import dev.viboard.app.profile.CommandPadCommand;
import dev.viboard.app.profile.CommandPadLayer;
import dev.viboard.app.profile.CommandPadProfileSet;
import dev.viboard.app.profile.DefaultCommandProfiles;
import dev.viboard.app.profile.HostProfileDefaults;
import dev.viboard.app.profile.KeyboardDeckAction;
import dev.viboard.app.profile.KeyboardDeckActionKind;
import dev.viboard.app.profile.KeyboardDeckDefaults;
import dev.viboard.app.profile.KeyboardDeckProfile;
import dev.viboard.app.profile.KeyboardDeckSlot;
import dev.viboard.app.profile.ToolProfileDefaults;

public final class ConfigJsonImporterProbe {
    public static void main(String[] args) {
        assertRoundTripImport();
        assertWholeConfigResetFallback();
        assertBadCommandEntryFallback();
        assertBadDeckEntryFallback();
        System.out.println("ConfigJsonImporterProbe passed");
    }

    private static void assertRoundTripImport() {
        ConfigJsonImporter.Result result = ConfigJsonImporter.importJson(
                ConfigJsonExporter.toJson(sampleSchema()));
        assertStatus(ConfigJsonImporter.Status.IMPORTED, result, "round trip");
        ConfigSchema schema = result.schema();
        assertEquals("pt", schema.appSettings().languageId(), "language");
        assertEquals("fresh_light", schema.appSettings().themeId(), "theme");
        assertEquals(ToolProfileDefaults.CURSOR_ID,
                schema.toolProfiles().launchProfile().id(), "launch tool");
        assertEquals("/say \"hi\"", schema.commandPadProfiles()
                .matrixForTool(ToolProfileDefaults.CURSOR_ID)
                .commandAt(CommandPadLayer.NORMAL, 0)
                .actionText(), "quoted command");
        assertEquals("/autocomplete", schema.keyboardDeckProfile()
                .actionFor(KeyboardDeckDefaults.KEY_SPACE, KeyboardDeckSlot.LONG_PRESS)
                .text(), "long press text");
        KeyboardDeckAction hold = schema.keyboardDeckProfile()
                .actionFor(KeyboardDeckDefaults.KEY_MIC, KeyboardDeckSlot.HOLD);
        if (hold.modifier() != 192 || hold.usage() != 0) throw new AssertionError("held modifier chord");
        assertEquals(HostProfileDefaults.LINUX_ID, schema.hostProfileId(), "host");
    }

    private static void assertWholeConfigResetFallback() {
        String json = ConfigJsonExporter.toJson(sampleSchema());
        ConfigJsonImporter.Result badFormat = ConfigJsonImporter.importJson(
                json.replace("\"format\":\"viboard.config\"", "\"format\":\"other\""));
        assertStatus(ConfigJsonImporter.Status.RESET_TO_DEFAULTS, badFormat, "bad format");
        assertTrue(badFormat.resetToDefaults(), "bad format reset flag");
        assertEquals("zh", badFormat.schema().appSettings().languageId(), "reset language");
        assertEquals(HostProfileDefaults.MACOS_ID, badFormat.schema().hostProfileId(), "reset host");

        ConfigJsonImporter.Result futureVersion = ConfigJsonImporter.importJson(
                json.replace("\"version\":1", "\"version\":2"));
        assertStatus(ConfigJsonImporter.Status.RESET_TO_DEFAULTS, futureVersion, "future version");
        assertContains(futureVersion.message(), "unsupported version", "future version message");
    }

    private static void assertBadCommandEntryFallback() {
        String localizedCommand = ConfigJsonExporter.toJson(sampleSchema())
                .replace("/say \\\"hi\\\"", "你好");
        ConfigJsonImporter.Result result = ConfigJsonImporter.importJson(localizedCommand);
        assertStatus(ConfigJsonImporter.Status.IMPORTED, result, "localized command import");
        assertEquals("pt", result.schema().appSettings().languageId(), "partial import keeps app");
        assertEquals(DefaultCommandProfiles.forTool(ToolProfileDefaults.CURSOR_ID)
                .commandAt(CommandPadLayer.NORMAL, 0)
                .actionText(), result.schema().commandPadProfiles()
                .matrixForTool(ToolProfileDefaults.CURSOR_ID)
                .commandAt(CommandPadLayer.NORMAL, 0)
                .actionText(), "localized command falls back");
    }

    private static void assertBadDeckEntryFallback() {
        String localizedDeck = ConfigJsonExporter.toJson(sampleSchema())
                .replace("/autocomplete", "こんにちは");
        ConfigJsonImporter.Result result = ConfigJsonImporter.importJson(localizedDeck);
        assertStatus(ConfigJsonImporter.Status.IMPORTED, result, "localized deck import");
        assertEquals(KeyboardDeckActionKind.DISABLED, result.schema().keyboardDeckProfile()
                .actionFor(KeyboardDeckDefaults.KEY_SPACE, KeyboardDeckSlot.LONG_PRESS)
                .kind(), "localized long press fallback");
    }

    private static ConfigSchema sampleSchema() {
        CommandPadProfileSet commandPads = CommandPadProfileSet.defaults()
                .withCommand(ToolProfileDefaults.CURSOR_ID, CommandPadLayer.NORMAL, 0,
                        CommandPadCommand.of("Quote",
                                CommandPadAction.textCommand("/say \"hi\"", true, false)));
        KeyboardDeckProfile keyboardDeck = KeyboardDeckProfile.defaults()
                .withAction(KeyboardDeckDefaults.KEY_MIC, KeyboardDeckSlot.HOLD,
                        KeyboardDeckAction.keyboardShortcut("Right Command+Right Option", 192, 0))
                .withAction(KeyboardDeckDefaults.KEY_SPACE, KeyboardDeckSlot.LONG_PRESS,
                        KeyboardDeckAction.textCommand("Autocomplete prompt", "/autocomplete", true));
        return ConfigSchema.snapshot(
                AppSettings.of("pt", "fresh_light"),
                ToolProfileDefaults.profileSet().withDefaultProfile(ToolProfileDefaults.CURSOR_ID),
                commandPads,
                keyboardDeck,
                HostProfileDefaults.LINUX_ID);
    }

    private static void assertStatus(
            ConfigJsonImporter.Status expected,
            ConfigJsonImporter.Result result,
            String label) {
        if (result.status() != expected) {
            throw new AssertionError(label + " expected " + expected + " but was "
                    + result.status() + ": " + result.message());
        }
    }

    private static void assertEquals(String expected, String actual, String label) {
        if (!expected.equals(actual)) {
            throw new AssertionError(label + " expected " + expected + " but was " + actual);
        }
    }

    private static void assertEquals(
            KeyboardDeckActionKind expected,
            KeyboardDeckActionKind actual,
            String label) {
        if (expected != actual) {
            throw new AssertionError(label + " expected " + expected + " but was " + actual);
        }
    }

    private static void assertTrue(boolean value, String label) {
        if (!value) {
            throw new AssertionError(label + " expected true");
        }
    }

    private static void assertContains(String value, String expected, String label) {
        if (value == null || !value.contains(expected)) {
            throw new AssertionError(label + " missing " + expected + " in " + value);
        }
    }

    private ConfigJsonImporterProbe() {
    }
}
