package dev.viboard.app.profile;

import dev.viboard.app.hid.HidReports;
import dev.viboard.app.hid.HidUsage;

/** Keycodes sent to a host. These say nothing about its active input source. */
public final class SideKey {
    public enum Input {
        LEFT_SHIFT(HidReports.MOD_LEFT_SHIFT, 0),
        RIGHT_SHIFT(HidReports.MOD_RIGHT_SHIFT, 0),
        CTRL_SPACE(HidReports.MOD_LEFT_CTRL, HidUsage.KEY_SPACE),
        WIN_SPACE(HidReports.MOD_LEFT_GUI, HidUsage.KEY_SPACE),
        CAPS(0, HidUsage.KEY_CAPS_LOCK);

        public final int modifier;
        public final int usage;

        Input(int modifier, int usage) {
            this.modifier = modifier;
            this.usage = usage;
        }

        public boolean matches(KeyboardDeckAction action) {
            return action.kind() == KeyboardDeckActionKind.KEYBOARD_SHORTCUT
                    && modifier == action.modifier() && usage == action.usage();
        }

        public boolean conflicts(KeyboardDeckProfile deck) {
            // FN + Mic can itself be a language switch (Win + Space).
            return matches(deck.actionFor(KeyboardDeckDefaults.KEY_MIC, KeyboardDeckSlot.NORMAL))
                    || matches(deck.actionFor(KeyboardDeckDefaults.KEY_MIC, KeyboardDeckSlot.HOLD));
        }

        public static Input forHost(boolean windows, String name) {
            for (Input input : values()) {
                if (input.name().equals(name) && input != (windows ? CAPS : WIN_SPACE)) return input;
            }
            return windows ? LEFT_SHIFT : CTRL_SPACE;
        }
    }

    public final boolean middle;
    public final Input input;

    public SideKey(boolean middle, Input input) {
        this.middle = middle;
        this.input = input;
    }
}
