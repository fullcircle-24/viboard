package dev.viboard.app.ui.settings;

import dev.viboard.app.profile.KeyboardDeckAction;

final class ActionPickerOption {
    private final String label;
    private final String detail;
    private final KeyboardDeckAction action;

    private ActionPickerOption(String label, String detail, KeyboardDeckAction action) {
        this.label = label;
        this.detail = detail == null ? "" : detail;
        this.action = action == null ? KeyboardDeckAction.disabled() : action;
    }

    static ActionPickerOption of(String label, String detail, KeyboardDeckAction action) {
        return new ActionPickerOption(label, detail, action);
    }

    String label() {
        return label;
    }

    String detail() {
        return detail;
    }

    KeyboardDeckAction action() {
        return action;
    }
}
