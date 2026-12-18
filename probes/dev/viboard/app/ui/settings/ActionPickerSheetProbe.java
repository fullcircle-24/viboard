package dev.viboard.app.ui.settings;

import dev.viboard.app.profile.KeyboardDeckAction;
import dev.viboard.app.profile.KeyboardDeckActionKind;
import dev.viboard.app.profile.KeyboardDeckDefaults;
import dev.viboard.app.profile.KeyboardDeckProfile;
import dev.viboard.app.profile.KeyboardDeckSlot;

public final class ActionPickerSheetProbe {
    public static void main(String[] args) {
        ActionPickerOption[] shortcuts = ActionPickerSheetOptions.optionsFor(ActionPickerCategory.SHORTCUT);
        assertEquals(20, shortcuts.length, "shortcuts");
        assertEquals("Left Option", shortcuts[2].label(), "mic shortcut");
        assertEquals("Right Option", shortcuts[3].label(), "mic alternative");
        assertEquals("Ctrl+C", shortcuts[8].label(), "copy");
        assertEquals("Ctrl+Space", shortcuts[17].label(), "space");
        ActionPickerOption[] win = ActionPickerSheetOptions.optionsFor(ActionPickerCategory.SHORTCUT, true);
        assertEquals("Left Alt", win[2].label(), "Windows left Alt");
        assertEquals("Right Alt", win[3].label(), "Windows right Alt");
        assertEquals("Option+Tab", shortcuts[19].label(), "Mac Option chord");
        for (ActionPickerOption[] options : new ActionPickerOption[][]{shortcuts, win}) {
            assertEquals(4, options[2].action().modifier(), "left side");
            assertEquals(64, options[3].action().modifier(), "right side");
        }
        assertEquals("Win+Tab", win[16].label(), "Windows Task View");
        assertEquals("Cmd+Tab", shortcuts[16].label(), "Mac app switcher");
        assertEquals("Alt+Tab", win[19].label(), "Windows app switcher");
        assertEquals(3, ActionPickerCategory.values().length, "supported categories");
        for (ActionPickerCategory category : ActionPickerCategory.values()) {
            for (ActionPickerOption option : ActionPickerSheetOptions.optionsFor(category)) {
                assertEquals(category, ActionPickerCategory.forKind(option.action().kind()), "category");
            }
        }
        assertEquals(ActionPickerCategory.DISABLED,
                ActionPickerCategory.forKind(KeyboardDeckActionKind.SYSTEM_ACTION), "old system action");
        assertEquals(ActionPickerCategory.DISABLED,
                ActionPickerCategory.forKind(KeyboardDeckActionKind.MOUSE_ACTION), "old mouse action");
        assertOptionSerialization();
        System.out.println("ActionPickerSheetProbe passed");
    }

    private static void assertOptionSerialization() {
        ActionPickerOption textOption =
                ActionPickerSheetOptions.optionsFor(ActionPickerCategory.TEXT)[1];
        KeyboardDeckProfile edited = KeyboardDeckProfile.defaults().withAction(
                KeyboardDeckDefaults.KEY_SPACE,
                KeyboardDeckSlot.LONG_PRESS,
                textOption.action());
        KeyboardDeckAction loaded = edited.actionFor(KeyboardDeckDefaults.KEY_SPACE,
                KeyboardDeckSlot.LONG_PRESS);
        assertEquals(KeyboardDeckActionKind.TEXT_COMMAND, loaded.kind(), "serialized kind");
        assertEquals("/review", loaded.text(), "serialized text");
        assertEquals(true, loaded.sendEnterAfter(), "serialized enter");
    }

    private static void assertEquals(Object expected, Object actual, String label) {
        if (!expected.equals(actual)) throw new AssertionError(label + ": " + actual);
    }
}
