package dev.viboard.app.ui.settings;

import dev.viboard.app.profile.KeyboardDeckActionKind;

enum ActionPickerCategory {
    SHORTCUT("Keyboard shortcut", KeyboardDeckActionKind.KEYBOARD_SHORTCUT),
    TEXT("Text command", KeyboardDeckActionKind.TEXT_COMMAND),
    DISABLED("Disabled", KeyboardDeckActionKind.DISABLED);

    private final String label;
    private final KeyboardDeckActionKind actionKind;

    ActionPickerCategory(String label, KeyboardDeckActionKind actionKind) {
        this.label = label;
        this.actionKind = actionKind;
    }

    String label() {
        return label;
    }

    KeyboardDeckActionKind actionKind() {
        return actionKind;
    }

    static ActionPickerCategory forKind(KeyboardDeckActionKind kind) {
        for (ActionPickerCategory category : values()) {
            if (category.actionKind == kind) {
                return category;
            }
        }
        // Old profiles may contain actions that this release cannot execute.
        return DISABLED;
    }
}
