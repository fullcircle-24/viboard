package dev.viboard.app.profile;

import dev.viboard.app.hid.HidReports;

public final class KeyboardDeckBinding {
    private final String keyId;
    private final KeyboardDeckAction normalAction;
    private final KeyboardDeckAction fnAction;
    private final KeyboardDeckAction longPressAction;
    private final KeyboardDeckAction holdAction;

    private KeyboardDeckBinding(
            String keyId,
            KeyboardDeckAction normalAction,
            KeyboardDeckAction fnAction,
            KeyboardDeckAction longPressAction,
            KeyboardDeckAction holdAction) {
        this.keyId = requireKeyId(keyId);
        this.normalAction = safeAction(normalAction);
        this.fnAction = safeAction(fnAction);
        this.longPressAction = safeAction(longPressAction);
        this.holdAction = !KeyboardDeckDefaults.KEY_FN.equals(keyId) && holdAction != null
                && holdAction.kind() == KeyboardDeckActionKind.KEYBOARD_SHORTCUT
                && HidReports.validShortcut(holdAction.modifier(), holdAction.usage())
                ? holdAction : KeyboardDeckAction.disabled();
    }

    public static KeyboardDeckBinding of(
            String keyId,
            KeyboardDeckAction normalAction,
            KeyboardDeckAction fnAction,
            KeyboardDeckAction longPressAction) {
        return new KeyboardDeckBinding(keyId, normalAction, fnAction, longPressAction, null);
    }

    public String keyId() {
        return keyId;
    }

    public KeyboardDeckAction normalAction() {
        return normalAction;
    }

    public KeyboardDeckAction fnAction() {
        return fnAction;
    }

    public KeyboardDeckAction longPressAction() {
        return longPressAction;
    }

    public KeyboardDeckAction actionFor(KeyboardDeckSlot slot) {
        KeyboardDeckSlot safeSlot = slot == null ? KeyboardDeckSlot.NORMAL : slot;
        if (safeSlot == KeyboardDeckSlot.FN) {
            return fnAction;
        }
        if (safeSlot == KeyboardDeckSlot.LONG_PRESS) {
            return longPressAction;
        }
        if (safeSlot == KeyboardDeckSlot.HOLD) return holdAction;
        return normalAction;
    }

    public KeyboardDeckBinding withAction(KeyboardDeckSlot slot, KeyboardDeckAction action) {
        KeyboardDeckSlot safeSlot = slot == null ? KeyboardDeckSlot.NORMAL : slot;
        return new KeyboardDeckBinding(keyId,
                safeSlot == KeyboardDeckSlot.NORMAL ? action : normalAction,
                safeSlot == KeyboardDeckSlot.FN ? action : fnAction,
                safeSlot == KeyboardDeckSlot.LONG_PRESS ? action : longPressAction,
                safeSlot == KeyboardDeckSlot.HOLD ? action : holdAction);
    }

    private static KeyboardDeckAction safeAction(KeyboardDeckAction action) {
        return action == null ? KeyboardDeckAction.disabled() : action;
    }

    private static String requireKeyId(String value) {
        if (value == null || value.trim().length() == 0) {
            throw new IllegalArgumentException("keyId must not be empty");
        }
        return value.trim();
    }
}
