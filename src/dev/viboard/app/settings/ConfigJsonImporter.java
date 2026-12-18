package dev.viboard.app.settings;

import dev.viboard.app.profile.CommandPadAction;
import dev.viboard.app.profile.CommandPadCommand;
import dev.viboard.app.profile.CommandPadLayer;
import dev.viboard.app.profile.CommandPadProfileSet;
import dev.viboard.app.profile.HostProfileDefaults;
import dev.viboard.app.hid.HidReports;
import dev.viboard.app.profile.KeyboardDeckAction;
import dev.viboard.app.profile.KeyboardDeckActionKind;
import dev.viboard.app.profile.KeyboardDeckDefaults;
import dev.viboard.app.profile.KeyboardDeckProfile;
import dev.viboard.app.profile.KeyboardDeckSlot;
import dev.viboard.app.profile.ToolProfile;
import dev.viboard.app.profile.ToolProfileDefaults;
import dev.viboard.app.profile.ToolProfileSet;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ConfigJsonImporter {
    private static final int MAX_LABEL_LENGTH = 48;
    private static final int MAX_TEXT_LENGTH = 512;
    private static final String[] MOUSE_ACTION_IDS = {
            "left_click",
            "right_click",
            "drag_lock",
            "scroll_mode"
    };
    private static final String[] SYSTEM_ACTION_IDS = {
            "fn_layer",
            "switch_ime",
            "toggle_fn_lock",
            "send_draft",
            "clear_draft"
    };

    public enum Status {
        IMPORTED,
        RESET_TO_DEFAULTS
    }

    public static Result importJson(String json) {
        try {
            if (json == null || json.trim().length() == 0) {
                throw new IllegalArgumentException("empty config json");
            }
            Map<String, Object> root = requireObject(ConfigJsonParser.parse(json), "root");
            requireFormat(root);
            int version = intField(root, "version", -1);
            if (!ConfigSchema.isSupportedVersion(version)) {
                throw new IllegalArgumentException("unsupported version " + version);
            }
            String hostProfileId = readHostProfileId(root.get(ConfigSchema.SECTION_HOST_PROFILE));
            ConfigSchema schema = ConfigSchema.of(
                    version,
                    readAppSettings(root.get(ConfigSchema.SECTION_APP)),
                    readToolProfiles(root.get(ConfigSchema.SECTION_TOOL_PROFILES)),
                    readCommandPads(root.get(ConfigSchema.SECTION_COMMAND_PADS)),
                    readKeyboardDeck(root.get(ConfigSchema.SECTION_KEYBOARD_DECK), hostProfileId),
                    hostProfileId);
            return Result.imported(schema);
        } catch (RuntimeException e) {
            return Result.reset(e.getMessage());
        }
    }

    private static void requireFormat(Map<String, Object> root) {
        String format = stringField(root, "format", "");
        if (!ConfigSchema.FORMAT_ID.equals(format)) {
            throw new IllegalArgumentException("unsupported format " + format);
        }
    }

    private static AppSettings readAppSettings(Object value) {
        Map<String, Object> object = requireObject(value, ConfigSchema.SECTION_APP);
        AppSettings defaults = AppSettings.defaults();
        return AppSettings.of(
                stringField(object, "language_id", defaults.languageId()),
                stringField(object, "theme_id", defaults.themeId()));
    }

    private static ToolProfileSet readToolProfiles(Object value) {
        List<Object> array = requireArray(value, ConfigSchema.SECTION_TOOL_PROFILES);
        ArrayList<ToolProfile> profiles = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (Object item : array) {
            if (!(item instanceof Map<?, ?>)) {
                continue;
            }
            Map<String, Object> object = objectMap(item);
            String id = stringField(object, "id", "");
            if (!isKnownToolId(id) || seen.contains(id)) {
                continue;
            }
            ToolProfile base = ToolProfileDefaults.forId(id);
            profiles.add(base
                    .withEnabled(booleanField(object, "enabled", base.enabled()))
                    .withDefaultOnLaunch(booleanField(
                            object,
                            "default_on_launch",
                            base.defaultOnLaunch())));
            seen.add(id);
        }
        for (ToolProfile base : ToolProfileDefaults.profiles()) {
            if (!seen.contains(base.id())) {
                profiles.add(base);
            }
        }
        return ToolProfileSet.of(profiles.toArray(new ToolProfile[0]));
    }

    private static CommandPadProfileSet readCommandPads(Object value) {
        List<Object> array = requireArray(value, ConfigSchema.SECTION_COMMAND_PADS);
        CommandPadProfileSet profileSet = CommandPadProfileSet.defaults();
        for (Object item : array) {
            try {
                if (!(item instanceof Map<?, ?>)) {
                    continue;
                }
                Map<String, Object> object = objectMap(item);
                String toolId = stringField(object, "tool_id", "");
                CommandPadLayer layer = readCommandPadLayer(stringField(object, "layer", ""));
                int index = intField(object, "index", -1);
                String label = boundedString(object, "label", MAX_LABEL_LENGTH);
                CommandPadAction action = readCommandPadAction(object.get("action"));
                if (!isKnownToolId(toolId) || layer == null || index < 0
                        || index >= 4 || label == null || action == null) {
                    continue;
                }
                profileSet = profileSet.withCommand(
                        toolId,
                        layer,
                        index,
                        CommandPadCommand.of(label, action));
            } catch (RuntimeException ignored) {
                // Bad individual command entries fall back to the local default command.
            }
        }
        return profileSet;
    }

    private static KeyboardDeckProfile readKeyboardDeck(Object value, String hostProfileId) {
        List<Object> array = requireArray(value, ConfigSchema.SECTION_KEYBOARD_DECK);
        KeyboardDeckProfile profile = HostProfileDefaults.keyboardDeckPresetFor(hostProfileId);
        for (Object item : array) {
            try {
                if (!(item instanceof Map<?, ?>)) {
                    continue;
                }
                Map<String, Object> object = objectMap(item);
                String keyId = stringField(object, "key_id", "");
                KeyboardDeckSlot slot = readKeyboardDeckSlot(stringField(object, "slot", ""));
                KeyboardDeckAction action = readKeyboardDeckAction(object.get("action"));
                if (!isKnownKeyId(keyId) || slot == null || action == null) {
                    continue;
                }
                profile = profile.withAction(keyId, slot, action);
            } catch (RuntimeException ignored) {
                // Bad individual deck entries fall back to the host preset action.
            }
        }
        return profile;
    }

    private static String readHostProfileId(Object value) {
        Map<String, Object> object = requireObject(value, ConfigSchema.SECTION_HOST_PROFILE);
        String id = stringField(object, "id", HostProfileDefaults.MACOS_ID);
        return HostProfileDefaults.forId(id).id();
    }

    private static CommandPadAction readCommandPadAction(Object value) {
        Map<String, Object> object = requireObject(value, "command pad action");
        String kindName = stringField(object, "kind", CommandPadAction.Kind.DISABLED.name());
        CommandPadAction.Kind kind = CommandPadAction.Kind.valueOf(kindName);
        if (kind == CommandPadAction.Kind.DISABLED) {
            return CommandPadAction.disabled();
        }
        String text = boundedString(object, "text", MAX_TEXT_LENGTH);
        if (kind == CommandPadAction.Kind.TEXT_COMMAND && printableAscii(text)) {
            return CommandPadAction.textCommand(
                    text,
                    booleanField(object, "send_enter_after", true),
                    booleanField(object, "clear_draft_before", false));
        }
        return null;
    }

    private static KeyboardDeckAction readKeyboardDeckAction(Object value) {
        Map<String, Object> object = requireObject(value, "keyboard deck action");
        String kindName = stringField(object, "kind", KeyboardDeckActionKind.DISABLED.name());
        KeyboardDeckActionKind kind = KeyboardDeckActionKind.valueOf(kindName);
        if (kind == KeyboardDeckActionKind.DISABLED) {
            return KeyboardDeckAction.disabled();
        }
        String label = boundedString(object, "label", MAX_LABEL_LENGTH);
        if (label == null) {
            return null;
        }
        if (kind == KeyboardDeckActionKind.KEYBOARD_SHORTCUT) {
            int modifier = Math.max(0, intField(object, "modifier", 0));
            int usage = intField(object, "usage", -1);
            return HidReports.validShortcut(modifier, usage)
                    ? KeyboardDeckAction.keyboardShortcut(label, modifier, usage) : null;
        }
        if (kind == KeyboardDeckActionKind.TEXT_COMMAND) {
            String text = boundedString(object, "text", MAX_TEXT_LENGTH);
            return printableAscii(text)
                    ? KeyboardDeckAction.textCommand(
                            label,
                            text,
                            booleanField(object, "send_enter_after", false))
                    : null;
        }
        String actionId = boundedString(object, "action_id", MAX_LABEL_LENGTH);
        if (kind == KeyboardDeckActionKind.MOUSE_ACTION && knownId(actionId, MOUSE_ACTION_IDS)) {
            return KeyboardDeckAction.mouseAction(label, actionId);
        }
        if (kind == KeyboardDeckActionKind.SYSTEM_ACTION && knownId(actionId, SYSTEM_ACTION_IDS)) {
            return KeyboardDeckAction.systemAction(label, actionId);
        }
        return null;
    }

    private static CommandPadLayer readCommandPadLayer(String value) {
        if ("fn".equals(value)) {
            return CommandPadLayer.FN;
        }
        if ("normal".equals(value)) {
            return CommandPadLayer.NORMAL;
        }
        return null;
    }

    private static KeyboardDeckSlot readKeyboardDeckSlot(String value) {
        if ("normal".equals(value)) {
            return KeyboardDeckSlot.NORMAL;
        }
        if ("fn".equals(value)) {
            return KeyboardDeckSlot.FN;
        }
        if ("hold".equals(value)) return KeyboardDeckSlot.HOLD;
        if ("long_press".equals(value)) {
            return KeyboardDeckSlot.LONG_PRESS;
        }
        return null;
    }

    private static boolean isKnownToolId(String id) {
        return id != null && ToolProfileDefaults.forId(id).id().equals(id);
    }

    private static boolean isKnownKeyId(String keyId) {
        if (keyId == null) {
            return false;
        }
        for (String knownId : KeyboardDeckDefaults.keyIds()) {
            if (knownId.equals(keyId)) {
                return true;
            }
        }
        return false;
    }

    private static boolean knownId(String value, String[] knownValues) {
        if (value == null) {
            return false;
        }
        for (String knownValue : knownValues) {
            if (knownValue.equals(value)) {
                return true;
            }
        }
        return false;
    }

    private static boolean printableAscii(String value) {
        if (value == null || value.trim().length() == 0) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch < 0x20 || ch > 0x7E) {
                return false;
            }
        }
        return true;
    }

    private static String boundedString(Map<String, Object> object, String key, int maxLength) {
        String value = stringField(object, key, null);
        if (value == null || value.trim().length() == 0 || value.length() > maxLength) {
            return null;
        }
        return value.trim();
    }

    private static String stringField(Map<String, Object> object, String key, String fallback) {
        Object value = object.get(key);
        return value instanceof String ? (String) value : fallback;
    }

    private static boolean booleanField(Map<String, Object> object, String key, boolean fallback) {
        Object value = object.get(key);
        return value instanceof Boolean ? (Boolean) value : fallback;
    }

    private static int intField(Map<String, Object> object, String key, int fallback) {
        Object value = object.get(key);
        return value instanceof Integer ? (Integer) value : fallback;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> objectMap(Object value) {
        return (Map<String, Object>) value;
    }

    private static Map<String, Object> requireObject(Object value, String label) {
        if (!(value instanceof Map<?, ?>)) {
            throw new IllegalArgumentException(label + " must be an object");
        }
        return objectMap(value);
    }

    @SuppressWarnings("unchecked")
    private static List<Object> requireArray(Object value, String label) {
        if (!(value instanceof List<?>)) {
            throw new IllegalArgumentException(label + " must be an array");
        }
        return (List<Object>) value;
    }

    public static final class Result {
        private final Status status;
        private final ConfigSchema schema;
        private final String message;

        private Result(Status status, ConfigSchema schema, String message) {
            this.status = status;
            this.schema = schema;
            this.message = message == null ? "" : message;
        }

        static Result imported(ConfigSchema schema) {
            return new Result(Status.IMPORTED, schema, "imported");
        }

        static Result reset(String reason) {
            String safeReason = reason == null || reason.trim().length() == 0
                    ? "invalid config json"
                    : reason;
            return new Result(Status.RESET_TO_DEFAULTS, ConfigSchema.defaults(), safeReason);
        }

        public Status status() {
            return status;
        }

        public ConfigSchema schema() {
            return schema;
        }

        public String message() {
            return message;
        }

        public boolean resetToDefaults() {
            return status == Status.RESET_TO_DEFAULTS;
        }
    }

    private ConfigJsonImporter() {
    }
}
