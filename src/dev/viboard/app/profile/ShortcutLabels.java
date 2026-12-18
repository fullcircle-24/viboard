package dev.viboard.app.profile;

import dev.viboard.app.hid.HidReports;

/** Host vocabulary is presentation only. Left and right keep distinct HID modifier bits. */
public final class ShortcutLabels {
    private ShortcutLabels() {}

    public static String alt(boolean windows, boolean right) {
        return (right ? "Right " : "Left ") + (windows ? "Alt" : "Option");
    }

    public static String forHost(KeyboardDeckAction action, boolean windows) {
        if (action.kind() != KeyboardDeckActionKind.KEYBOARD_SHORTCUT) return action.label();
        int mask = action.modifier();
        if (action.usage() == 0) {
            if (mask == HidReports.MOD_LEFT_ALT) return alt(windows, false);
            if (mask == HidReports.MOD_RIGHT_ALT) return alt(windows, true);
        }
        // Old profiles stored the literal caption, sometimes from a different host preset.
        String label = action.label();
        if ((mask & (HidReports.MOD_LEFT_ALT | HidReports.MOD_RIGHT_ALT)) != 0) {
            label = windows ? label.replace("Option", "Alt") : label.replace("Alt", "Option");
        }
        return label;
    }
}
