package dev.viboard.app.ui.settings;

import dev.viboard.app.hid.HidReports;
import dev.viboard.app.hid.HidUsage;
import dev.viboard.app.profile.ShortcutLabels;
import dev.viboard.app.profile.KeyboardDeckAction;

final class ActionPickerSheetOptions {
    static ActionPickerOption[] optionsFor(ActionPickerCategory category) {
        return optionsFor(category, false);
    }

    static ActionPickerOption[] optionsFor(ActionPickerCategory category, boolean windows) {
        if (category == ActionPickerCategory.TEXT) {
            return textOptions();
        }
        if (category == ActionPickerCategory.DISABLED) {
            return disabledOptions();
        }
        return shortcutOptions(windows);
    }

    private static ActionPickerOption[] shortcutOptions(boolean windows) {
        String gui = windows ? "Win" : "Cmd";
        return new ActionPickerOption[] {
                shortcut("Shift", HidReports.MOD_LEFT_SHIFT, 0),
                shortcut("Ctrl", HidReports.MOD_LEFT_CTRL, 0),
                shortcut(ShortcutLabels.alt(windows, false), HidReports.MOD_LEFT_ALT, 0),
                shortcut(ShortcutLabels.alt(windows, true), HidReports.MOD_RIGHT_ALT, 0),
                shortcut(gui, HidReports.MOD_LEFT_GUI, 0),
                shortcut("Backslash", 0, HidUsage.KEY_BACKSLASH),
                shortcut(gui + "+C", HidReports.MOD_LEFT_GUI, HidReports.KEY_C),
                shortcut(gui + "+V", HidReports.MOD_LEFT_GUI, HidReports.KEY_V),
                shortcut("Ctrl+C", HidReports.MOD_LEFT_CTRL, HidReports.KEY_C),
                shortcut("Ctrl+V", HidReports.MOD_LEFT_CTRL, HidReports.KEY_V),
                shortcut("Enter", 0, HidUsage.KEY_ENTER),
                shortcut("Esc", 0, HidUsage.KEY_ESCAPE),
                shortcut("Tab", 0, HidUsage.KEY_TAB),
                shortcut("Shift+Tab", HidReports.MOD_LEFT_SHIFT, HidUsage.KEY_TAB),
                shortcut("Slash", 0, HidUsage.KEY_SLASH),
                shortcut("Caps Lock", 0, HidUsage.KEY_CAPS_LOCK),
                shortcut(gui + "+Tab", HidReports.MOD_LEFT_GUI, HidUsage.KEY_TAB),
                shortcut("Ctrl+Space", HidReports.MOD_LEFT_CTRL, HidUsage.KEY_SPACE),
                shortcut(gui + "+Enter", HidReports.MOD_LEFT_GUI, HidUsage.KEY_ENTER),
                shortcut(windows ? "Alt+Tab" : "Option+Tab", HidReports.MOD_LEFT_ALT, HidUsage.KEY_TAB)
        };
    }

    private static ActionPickerOption[] textOptions() {
        return new ActionPickerOption[] {
                text("/plan"),
                text("/review"),
                text("/compact"),
                text("/status")
        };
    }

    private static ActionPickerOption[] disabledOptions() {
        return new ActionPickerOption[] {
                ActionPickerOption.of("Disabled", "No action",
                        KeyboardDeckAction.disabled())
        };
    }

    private static ActionPickerOption shortcut(String label, int modifier, int usage) {
        return ActionPickerOption.of(label, "mod " + modifier + " / usage " + usage,
                KeyboardDeckAction.keyboardShortcut(label, modifier, usage));
    }

    private static ActionPickerOption text(String value) {
        return ActionPickerOption.of(value, "send + Enter",
                KeyboardDeckAction.textCommand(value, value, true));
    }

    private ActionPickerSheetOptions() {
    }
}
