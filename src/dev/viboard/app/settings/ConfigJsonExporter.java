package dev.viboard.app.settings;

import dev.viboard.app.profile.CommandPadAction;
import dev.viboard.app.profile.CommandPadCommand;
import dev.viboard.app.profile.CommandPadLayer;
import dev.viboard.app.profile.CommandPadMatrix;
import dev.viboard.app.profile.HostProfile;
import dev.viboard.app.profile.KeyboardDeckAction;
import dev.viboard.app.profile.KeyboardDeckActionKind;
import dev.viboard.app.profile.KeyboardDeckBinding;
import dev.viboard.app.profile.KeyboardDeckSlot;
import dev.viboard.app.profile.ToolProfile;

import java.util.Locale;

public final class ConfigJsonExporter {
    public static String toJson(ConfigSchema schema) {
        ConfigSchema safeSchema = schema == null ? ConfigSchema.defaults() : schema;
        StringBuilder out = new StringBuilder(8192);
        out.append('{');
        stringField(out, "format", safeSchema.formatId(), false);
        numberField(out, "version", safeSchema.version(), true);
        objectFieldStart(out, ConfigSchema.SECTION_APP, true);
        writeApp(out, safeSchema.appSettings());
        out.append('}');
        arrayFieldStart(out, ConfigSchema.SECTION_TOOL_PROFILES, true);
        writeToolProfiles(out, safeSchema.toolProfiles().profiles());
        out.append(']');
        arrayFieldStart(out, ConfigSchema.SECTION_COMMAND_PADS, true);
        writeCommandPads(out, safeSchema.commandPadProfiles().matrices());
        out.append(']');
        arrayFieldStart(out, ConfigSchema.SECTION_KEYBOARD_DECK, true);
        writeKeyboardDeck(out, safeSchema.keyboardDeckProfile().bindings());
        out.append(']');
        objectFieldStart(out, ConfigSchema.SECTION_HOST_PROFILE, true);
        writeHostProfile(out, safeSchema);
        out.append('}');
        out.append('}');
        return out.toString();
    }

    private static void writeApp(StringBuilder out, AppSettings settings) {
        stringField(out, "language_id", settings.languageId(), false);
        stringField(out, "theme_id", settings.themeId(), true);
    }

    private static void writeToolProfiles(StringBuilder out, ToolProfile[] profiles) {
        for (int i = 0; i < profiles.length; i++) {
            if (i > 0) {
                out.append(',');
            }
            ToolProfile profile = profiles[i];
            out.append('{');
            stringField(out, "id", profile.id(), false);
            stringField(out, "display_name", profile.displayName(), true);
            stringField(out, "short_name", profile.shortName(), true);
            booleanField(out, "enabled", profile.enabled(), true);
            booleanField(out, "default_on_launch", profile.defaultOnLaunch(), true);
            out.append('}');
        }
    }

    private static void writeCommandPads(StringBuilder out, CommandPadMatrix[] matrices) {
        boolean first = true;
        for (CommandPadMatrix matrix : matrices) {
            for (CommandPadLayer layer : CommandPadLayer.values()) {
                CommandPadCommand[] commands = matrix.commandsFor(layer);
                for (int i = 0; i < commands.length; i++) {
                    if (!first) {
                        out.append(',');
                    }
                    first = false;
                    out.append('{');
                    stringField(out, "tool_id", matrix.toolProfileId(), false);
                    stringField(out, "layer", layerName(layer), true);
                    numberField(out, "index", i, true);
                    stringField(out, "label", commands[i].label(), true);
                    objectFieldStart(out, "action", true);
                    writeCommandPadAction(out, commands[i].action());
                    out.append('}');
                    out.append('}');
                }
            }
        }
    }

    private static void writeCommandPadAction(StringBuilder out, CommandPadAction action) {
        stringField(out, "kind", action.kind().name(), false);
        stringField(out, "text", action.text(), true);
        booleanField(out, "send_enter_after", action.sendEnterAfter(), true);
        booleanField(out, "clear_draft_before", action.clearDraftBefore(), true);
    }

    private static void writeKeyboardDeck(StringBuilder out, KeyboardDeckBinding[] bindings) {
        boolean first = true;
        for (KeyboardDeckBinding binding : bindings) {
            for (KeyboardDeckSlot slot : KeyboardDeckSlot.values()) {
                if (slot == KeyboardDeckSlot.HOLD
                        && binding.actionFor(slot).kind() == KeyboardDeckActionKind.DISABLED) continue;
                if (!first) {
                    out.append(',');
                }
                first = false;
                out.append('{');
                stringField(out, "key_id", binding.keyId(), false);
                stringField(out, "slot", slotName(slot), true);
                objectFieldStart(out, "action", true);
                writeKeyboardDeckAction(out, binding.actionFor(slot));
                out.append('}');
                out.append('}');
            }
        }
    }

    private static void writeKeyboardDeckAction(StringBuilder out, KeyboardDeckAction action) {
        stringField(out, "kind", action.kind().name(), false);
        stringField(out, "label", action.label(), true);
        numberField(out, "modifier", action.modifier(), true);
        numberField(out, "usage", action.usage(), true);
        stringField(out, "text", action.text(), true);
        booleanField(out, "send_enter_after", action.sendEnterAfter(), true);
        stringField(out, "action_id", action.actionId(), true);
    }

    private static void writeHostProfile(StringBuilder out, ConfigSchema schema) {
        HostProfile profile = schema.hostProfile();
        stringField(out, "id", profile.id(), false);
        stringField(out, "display_name", profile.displayName(), true);
        stringField(out, "status", profile.supportStatus().name(), true);
        booleanField(out, "default_mappings_available", schema.hostDefaultMappingsAvailable(), true);
        booleanField(out, "preset_mappings_available", schema.hostPresetMappingsAvailable(), true);
        stringField(out, "caveat", schema.hostCaveat(), true);
    }

    private static void objectFieldStart(StringBuilder out, String name, boolean comma) {
        if (comma) {
            out.append(',');
        }
        quote(out, name);
        out.append(":{");
    }

    private static void arrayFieldStart(StringBuilder out, String name, boolean comma) {
        if (comma) {
            out.append(',');
        }
        quote(out, name);
        out.append(":[");
    }

    private static void stringField(StringBuilder out, String name, String value, boolean comma) {
        if (comma) {
            out.append(',');
        }
        quote(out, name);
        out.append(':');
        quote(out, value == null ? "" : value);
    }

    private static void numberField(StringBuilder out, String name, int value, boolean comma) {
        if (comma) {
            out.append(',');
        }
        quote(out, name);
        out.append(':').append(value);
    }

    private static void booleanField(StringBuilder out, String name, boolean value, boolean comma) {
        if (comma) {
            out.append(',');
        }
        quote(out, name);
        out.append(':').append(value ? "true" : "false");
    }

    private static String layerName(CommandPadLayer layer) {
        return layer.name().toLowerCase(Locale.US);
    }

    private static String slotName(KeyboardDeckSlot slot) {
        return slot.name().toLowerCase(Locale.US);
    }

    private static void quote(StringBuilder out, String value) {
        out.append('"');
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            switch (ch) {
                case '"':
                    out.append("\\\"");
                    break;
                case '\\':
                    out.append("\\\\");
                    break;
                case '\b':
                    out.append("\\b");
                    break;
                case '\f':
                    out.append("\\f");
                    break;
                case '\n':
                    out.append("\\n");
                    break;
                case '\r':
                    out.append("\\r");
                    break;
                case '\t':
                    out.append("\\t");
                    break;
                default:
                    if (ch < 0x20) {
                        out.append(String.format(Locale.US, "\\u%04x", (int) ch));
                    } else {
                        out.append(ch);
                    }
                    break;
            }
        }
        out.append('"');
    }

    private ConfigJsonExporter() {
    }
}
