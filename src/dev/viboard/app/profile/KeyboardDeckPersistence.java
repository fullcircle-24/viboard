package dev.viboard.app.profile;

import dev.viboard.app.hid.HidReports;
import dev.viboard.app.hid.HidUsage;

final class KeyboardDeckPersistence {
    private static final String PREFIX = "deck.";
    private static final String VERSION = PREFIX + "schema";
    private static final String CURRENT = "2";

    interface Preferences {
        String getString(String key, String defaultValue);

        Editor edit();
    }

    interface Editor {
        Editor putString(String key, String value);

        boolean commit();

        void apply();
    }

    static KeyboardDeckProfile load(Preferences preferences) {
        return load(preferences, KeyboardDeckProfile.defaults(), false);
    }

    static KeyboardDeckProfile load(Preferences preferences, KeyboardDeckProfile defaults, boolean windows) {
        String version = preferences.getString(VERSION, null);
        boolean legacy = version == null;
        boolean updateWindowSwitch = windows && (legacy || "1".equals(version));
        boolean stored = false;
        KeyboardDeckBinding[] bindings = defaults.bindings();
        for (int i = 0; i < bindings.length; i++) {
            KeyboardDeckBinding binding = bindings[i];
            if (legacy && !stored) {
                for (KeyboardDeckSlot slot : KeyboardDeckSlot.values()) {
                    if (preferences.getString(field(binding.keyId(), slot, "kind"), null) != null) {
                        stored = true;
                        break;
                    }
                }
            }
            KeyboardDeckAction normal = loadAction(
                    preferences,
                    binding.keyId(),
                    KeyboardDeckSlot.NORMAL,
                    binding.normalAction(), legacy);
            KeyboardDeckAction fn = loadAction(
                    preferences,
                    binding.keyId(),
                    KeyboardDeckSlot.FN,
                    binding.fnAction(), legacy);
            // The previous Windows preset inherited the Mac label and GUI modifier.
            // Keep explicit Win+Tab and other custom bindings intact.
            if (updateWindowSwitch && KeyboardDeckDefaults.KEY_SPACE.equals(binding.keyId())
                    && fn.kind() == KeyboardDeckActionKind.KEYBOARD_SHORTCUT
                    && "Cmd+Tab".equals(fn.label()) && fn.modifier() == HidReports.MOD_LEFT_GUI
                    && fn.usage() == HidUsage.KEY_TAB) {
                fn = binding.fnAction();
                stored = true;
            }
            KeyboardDeckAction longPress = loadAction(
                    preferences,
                    binding.keyId(),
                    KeyboardDeckSlot.LONG_PRESS,
                    binding.longPressAction(), legacy);
            KeyboardDeckAction hold = loadAction(preferences, binding.keyId(), KeyboardDeckSlot.HOLD,
                    binding.actionFor(KeyboardDeckSlot.HOLD), legacy);
            bindings[i] = KeyboardDeckBinding.of(binding.keyId(), normal, fn, longPress)
                    .withAction(KeyboardDeckSlot.HOLD, hold);
        }
        KeyboardDeckProfile result = KeyboardDeckProfile.of(bindings);
        if (stored) {
            // One atomic edit for both the migrated actions and the version marker.
            write(preferences, result).apply();
        }
        return result;
    }

    static boolean save(Preferences preferences, KeyboardDeckProfile profile) {
        return write(preferences, profile).commit();
    }

    private static Editor write(Preferences preferences, KeyboardDeckProfile profile) {
        KeyboardDeckProfile safeProfile = profile == null ? KeyboardDeckProfile.defaults() : profile;
        Editor editor = preferences.edit();
        for (KeyboardDeckBinding binding : safeProfile.bindings()) {
            for (KeyboardDeckSlot slot : KeyboardDeckSlot.values()) {
                saveAction(editor, binding.keyId(), slot, binding.actionFor(slot));
            }
        }
        return editor.putString(VERSION, CURRENT);
    }

    private static KeyboardDeckAction loadAction(
            Preferences preferences,
            String keyId,
            KeyboardDeckSlot slot,
            KeyboardDeckAction fallback, boolean legacy) {
        try {
            KeyboardDeckActionKind kind = KeyboardDeckActionKind.valueOf(
                    preferences.getString(field(keyId, slot, "kind"), fallback.kind().name()));
            String label = preferences.getString(field(keyId, slot, "label"), fallback.label());
            int modifier = parseInt(preferences.getString(
                    field(keyId, slot, "modifier"),
                    String.valueOf(fallback.modifier())));
            int usage = parseInt(preferences.getString(
                    field(keyId, slot, "usage"),
                    String.valueOf(fallback.usage())));
            String text = preferences.getString(field(keyId, slot, "text"), fallback.text());
            boolean sendEnter = Boolean.parseBoolean(preferences.getString(
                    field(keyId, slot, "send_enter"),
                    String.valueOf(fallback.sendEnterAfter())));
            String actionId = preferences.getString(field(keyId, slot, "action_id"), fallback.actionId());
            if (slot == KeyboardDeckSlot.HOLD && !HidReports.validShortcut(modifier, usage)) {
                return fallback;
            }
            KeyboardDeckAction candidate = sanitize(
                    KeyboardDeckAction.raw(kind, label, modifier, usage, text, sendEnter, actionId),
                    fallback);
            return legacy ? migrate(candidate, fallback, keyId, slot) : candidate;
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }

    private static void saveAction(
            Editor editor,
            String keyId,
            KeyboardDeckSlot slot,
            KeyboardDeckAction action) {
        KeyboardDeckAction safeAction = action == null ? KeyboardDeckAction.disabled() : action;
        editor.putString(field(keyId, slot, "kind"), safeAction.kind().name())
                .putString(field(keyId, slot, "label"), safeAction.label())
                .putString(field(keyId, slot, "modifier"), String.valueOf(safeAction.modifier()))
                .putString(field(keyId, slot, "usage"), String.valueOf(safeAction.usage()))
                .putString(field(keyId, slot, "text"), safeAction.text())
                .putString(field(keyId, slot, "send_enter"), String.valueOf(safeAction.sendEnterAfter()))
                .putString(field(keyId, slot, "action_id"), safeAction.actionId());
    }

    private static KeyboardDeckAction migrate(
            KeyboardDeckAction candidate,
            KeyboardDeckAction fallback,
            String keyId,
            KeyboardDeckSlot slot) {
        if (KeyboardDeckDefaults.KEY_MIC.equals(keyId)
                && slot == KeyboardDeckSlot.NORMAL
                && candidate.kind() == KeyboardDeckActionKind.SYSTEM_ACTION
                && "focus_draft".equals(candidate.actionId())) {
            return fallback;
        }
        if (KeyboardDeckDefaults.KEY_SPACE.equals(keyId)
                && slot == KeyboardDeckSlot.NORMAL
                && candidate.kind() == KeyboardDeckActionKind.TEXT_COMMAND
                && "/plan".equals(candidate.text())) {
            return fallback;
        }
        if (KeyboardDeckDefaults.KEY_SPACE.equals(keyId)
                && slot == KeyboardDeckSlot.FN
                && candidate.kind() == KeyboardDeckActionKind.KEYBOARD_SHORTCUT
                && candidate.modifier() == HidReports.MOD_LEFT_CTRL
                && candidate.usage() == HidUsage.KEY_SPACE) {
            return fallback;
        }
        return isOldMacCopyPasteDefault(candidate, keyId, slot) ? fallback : candidate;
    }

    private static KeyboardDeckAction sanitize(KeyboardDeckAction candidate, KeyboardDeckAction fallback) {
        if (candidate.kind() == KeyboardDeckActionKind.KEYBOARD_SHORTCUT
                && candidate.usage() <= 0
                && candidate.modifier() <= 0) {
            return fallback;
        }
        if (candidate.kind() == KeyboardDeckActionKind.TEXT_COMMAND && candidate.text().length() == 0) {
            return fallback;
        }
        if ((candidate.kind() == KeyboardDeckActionKind.MOUSE_ACTION
                || candidate.kind() == KeyboardDeckActionKind.SYSTEM_ACTION)
                && candidate.actionId().length() == 0) {
            return fallback;
        }
        return candidate;
    }

    private static boolean isOldMacCopyPasteDefault(
            KeyboardDeckAction candidate,
            String keyId,
            KeyboardDeckSlot slot) {
        if (candidate.kind() != KeyboardDeckActionKind.KEYBOARD_SHORTCUT) {
            return false;
        }
        if (KeyboardDeckDefaults.KEY_COPY.equals(keyId)
                && slot == KeyboardDeckSlot.NORMAL
                && candidate.modifier() == HidReports.MOD_LEFT_CTRL
                && candidate.usage() == HidReports.KEY_C) {
            return true;
        }
        if (KeyboardDeckDefaults.KEY_PASTE.equals(keyId)
                && slot == KeyboardDeckSlot.NORMAL
                && candidate.modifier() == HidReports.MOD_LEFT_CTRL
                && candidate.usage() == HidReports.KEY_V) {
            return true;
        }
        if (KeyboardDeckDefaults.KEY_COPY.equals(keyId)
                && slot == KeyboardDeckSlot.FN
                && candidate.modifier() == HidReports.MOD_LEFT_CTRL
                && candidate.usage() == HidUsage.KEY_X) {
            return true;
        }
        return KeyboardDeckDefaults.KEY_PASTE.equals(keyId)
                && slot == KeyboardDeckSlot.FN
                && candidate.modifier() == (HidReports.MOD_LEFT_CTRL | HidReports.MOD_LEFT_SHIFT)
                && candidate.usage() == HidReports.KEY_V;
    }

    private static int parseInt(String value) {
        return Integer.parseInt(value == null ? "0" : value);
    }

    private static String field(String keyId, KeyboardDeckSlot slot, String fieldName) {
        return PREFIX + keyId + "." + slot.name().toLowerCase() + "." + fieldName;
    }

    private KeyboardDeckPersistence() {
    }
}
