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

public final class ConfigJsonExporterProbe {
    public static void main(String[] args) {
        ConfigSchema schema = sampleSchema();
        String json = ConfigJsonExporter.toJson(schema);
        if (args.length > 0 && "--print-sample".equals(args[0])) {
            System.out.println(json);
            return;
        }
        assertContains(json, "\"format\":\"viboard.config\"", "format");
        assertContains(json, "\"version\":1", "version");
        assertContains(json, "\"app\":{\"language_id\":\"pt\",\"theme_id\":\"fresh_light\"}", "app");
        assertContains(json, "\"tool_profiles\":[", "tool profiles");
        assertContains(json, "\"command_pads\":[", "command pads");
        assertContains(json, "\\\"hi\\\"", "escaped quote");
        assertContains(json, "\"keyboard_deck\":[", "keyboard deck");
        assertContains(json, "\"slot\":\"long_press\"", "long press slot");
        assertContains(json, "\"host_profile\":{", "host profile");
        assertContains(json, "\"id\":\"linux\"", "linux host");
        assertContains(json, "\"default_mappings_available\":false", "linux defaults");
        assertContains(json, "\"preset_mappings_available\":true", "linux preset");
        assertContains(json, "not be promoted as proven", "caveat");
        assertTrue(json.startsWith("{") && json.endsWith("}"), "object boundaries");
        assertTrue(!json.startsWith("{,"), "no leading comma");
        System.out.println("ConfigJsonExporterProbe passed");
    }

    private static ConfigSchema sampleSchema() {
        CommandPadProfileSet commandPads = CommandPadProfileSet.defaults()
                .withCommand(ToolProfileDefaults.CURSOR_ID, CommandPadLayer.NORMAL, 0,
                        CommandPadCommand.of("Quote",
                                CommandPadAction.textCommand("/say \"hi\"", true, false)));
        KeyboardDeckProfile keyboardDeck = KeyboardDeckProfile.defaults()
                .withAction(KeyboardDeckDefaults.KEY_SPACE, KeyboardDeckSlot.LONG_PRESS,
                        KeyboardDeckAction.textCommand("Autocomplete prompt", "/autocomplete", true));
        return ConfigSchema.snapshot(
                AppSettings.of("pt", "fresh_light"),
                ToolProfileDefaults.profileSet().withDefaultProfile(ToolProfileDefaults.CURSOR_ID),
                commandPads,
                keyboardDeck,
                HostProfileDefaults.LINUX_ID);
    }

    private static void assertContains(String value, String expected, String label) {
        if (value == null || !value.contains(expected)) {
            throw new AssertionError(label + " missing " + expected);
        }
    }

    private static void assertTrue(boolean value, String label) {
        if (!value) {
            throw new AssertionError(label + " expected true");
        }
    }

    private ConfigJsonExporterProbe() {
    }
}
