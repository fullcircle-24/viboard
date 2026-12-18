package dev.viboard.app.profile;

import dev.viboard.app.hid.HidReports;
import dev.viboard.app.hid.HidUsage;

public final class KeyboardDeckDefaults {
    public static final String KEY_SHIFT = "SHIFT";
    public static final String KEY_CTRL = "CTRL";
    public static final String KEY_ALT_RIGHT = "ALT_RIGHT";
    public static final String KEY_CMD = "CMD";
    public static final String KEY_BACKSLASH = "BACKSLASH";
    public static final String KEY_ESC = "ESC";
    public static final String KEY_COPY = "COPY";
    public static final String KEY_PASTE = "PASTE";
    public static final String KEY_DELETE = "DELETE";
    public static final String KEY_TAB = "TAB";
    public static final String KEY_UP = "UP";
    public static final String KEY_SLASH = "SLASH";
    public static final String KEY_MIC = "MIC";
    public static final String KEY_CAPS = "CAPS";
    public static final String KEY_LEFT = "LEFT";
    public static final String KEY_DOWN = "DOWN";
    public static final String KEY_RIGHT = "RIGHT";
    public static final String KEY_FN = "FN";
    public static final String KEY_SPACE = "SPACE";
    public static final String KEY_ENTER = "ENTER";

    private static final String[] KEY_IDS = {
            KEY_SHIFT,
            KEY_CTRL,
            KEY_ALT_RIGHT,
            KEY_CMD,
            KEY_BACKSLASH,
            KEY_ESC,
            KEY_COPY,
            KEY_PASTE,
            KEY_DELETE,
            KEY_TAB,
            KEY_UP,
            KEY_SLASH,
            KEY_MIC,
            KEY_CAPS,
            KEY_LEFT,
            KEY_DOWN,
            KEY_RIGHT,
            KEY_FN,
            KEY_SPACE,
            KEY_ENTER
    };

    public static String[] keyIds() {
        return KEY_IDS.clone();
    }

    public static KeyboardDeckBinding[] bindings() {
        return new KeyboardDeckBinding[] {
                key(KEY_SHIFT,
                        shortcut("Shift", HidReports.MOD_LEFT_SHIFT, 0),
                        shortcut("@", HidReports.MOD_LEFT_SHIFT, HidUsage.KEY_1 + 1)),
                key(KEY_CTRL,
                        shortcut("Ctrl", HidReports.MOD_LEFT_CTRL, 0),
                        shortcut("#", HidReports.MOD_LEFT_SHIFT, HidUsage.KEY_1 + 2)),
                key(KEY_ALT_RIGHT,
                        shortcut("Right Alt", HidReports.MOD_RIGHT_ALT, 0),
                        shortcut("$", HidReports.MOD_LEFT_SHIFT, HidUsage.KEY_1 + 3)),
                key(KEY_CMD,
                        shortcut("Cmd", HidReports.MOD_LEFT_GUI, 0),
                        shortcut("Cmd", HidReports.MOD_LEFT_GUI, 0)),
                key(KEY_BACKSLASH,
                        shortcut("Backslash", 0, HidUsage.KEY_BACKSLASH),
                        shortcut("&", HidReports.MOD_LEFT_SHIFT, HidUsage.KEY_1 + 6)),
                key(KEY_ESC,
                        shortcut("Escape", 0, HidUsage.KEY_ESCAPE),
                        shortcut("Escape", 0, HidUsage.KEY_ESCAPE)),
                key(KEY_COPY,
                        shortcut("Cmd+C", HidReports.MOD_LEFT_GUI, HidReports.KEY_C),
                        shortcut("Cmd+X", HidReports.MOD_LEFT_GUI, HidUsage.KEY_X)),
                key(KEY_PASTE,
                        shortcut("Cmd+V", HidReports.MOD_LEFT_GUI, HidReports.KEY_V),
                        shortcut("Cmd+Shift+V",
                                HidReports.MOD_LEFT_GUI | HidReports.MOD_LEFT_SHIFT,
                                HidReports.KEY_V)),
                key(KEY_DELETE,
                        shortcut("Backspace", 0, HidUsage.KEY_BACKSPACE),
                        shortcut("Forward Delete", 0, HidUsage.KEY_DELETE_FORWARD)),
                key(KEY_TAB,
                        shortcut("Tab", 0, HidUsage.KEY_TAB),
                        shortcut("Shift+Tab", HidReports.MOD_LEFT_SHIFT, HidUsage.KEY_TAB)),
                key(KEY_UP,
                        shortcut("Arrow Up", 0, HidUsage.KEY_UP),
                        shortcut("Page Up", 0, HidUsage.KEY_PAGE_UP)),
                key(KEY_SLASH,
                        shortcut("Slash", 0, HidUsage.KEY_SLASH),
                        shortcut("Question", HidReports.MOD_LEFT_SHIFT, HidUsage.KEY_SLASH)),
                key(KEY_MIC,
                        shortcut("Left Alt", HidReports.MOD_LEFT_ALT, 0),
                        shortcut("Left Alt", HidReports.MOD_LEFT_ALT, 0)),
                key(KEY_CAPS,
                        shortcut("Caps Lock", 0, HidUsage.KEY_CAPS_LOCK),
                        shortcut("Caps Lock", 0, HidUsage.KEY_CAPS_LOCK)),
                key(KEY_LEFT,
                        shortcut("Arrow Left", 0, HidUsage.KEY_LEFT),
                        shortcut("Home", 0, HidUsage.KEY_HOME)),
                key(KEY_DOWN,
                        shortcut("Arrow Down", 0, HidUsage.KEY_DOWN),
                        shortcut("Page Down", 0, HidUsage.KEY_PAGE_DOWN)),
                key(KEY_RIGHT,
                        shortcut("Arrow Right", 0, HidUsage.KEY_RIGHT),
                        shortcut("End", 0, HidUsage.KEY_END)),
                key(KEY_FN,
                        KeyboardDeckAction.systemAction("FN layer", "fn_layer"),
                        KeyboardDeckAction.systemAction("FN layer", "fn_layer")),
                key(KEY_SPACE,
                        shortcut("Space", 0, HidUsage.KEY_SPACE),
                        shortcut("Cmd+Tab", HidReports.MOD_LEFT_GUI, HidUsage.KEY_TAB)),
                key(KEY_ENTER,
                        shortcut("Enter", 0, HidUsage.KEY_ENTER),
                        shortcut("Cmd+Enter", HidReports.MOD_LEFT_GUI, HidUsage.KEY_ENTER))
        };
    }

    public static KeyboardDeckBinding bindingFor(String keyId) {
        for (KeyboardDeckBinding binding : bindings()) {
            if (binding.keyId().equals(keyId)) {
                return binding;
            }
        }
        return bindings()[0];
    }

    private static KeyboardDeckBinding key(
            String keyId,
            KeyboardDeckAction normalAction,
            KeyboardDeckAction fnAction) {
        return KeyboardDeckBinding.of(keyId, normalAction, fnAction, KeyboardDeckAction.disabled());
    }

    private static KeyboardDeckAction shortcut(String label, int modifier, int usage) {
        return KeyboardDeckAction.keyboardShortcut(label, modifier, usage);
    }

    private KeyboardDeckDefaults() {
    }
}
