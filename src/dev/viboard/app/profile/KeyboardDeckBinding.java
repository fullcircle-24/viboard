package dev.viboard.app.profile;

public final class KeyboardDeckBinding {
    private final String keyId;
    private final KeyboardDeckAction normalAction;
    private final KeyboardDeckAction fnAction;
    private final KeyboardDeckAction longPressAction;

    private KeyboardDeckBinding(
            String keyId,
            KeyboardDeckAction normalAction,
            KeyboardDeckAction fnAction,
            KeyboardDeckAction longPressAction) {
        this.keyId = requireKeyId(keyId);
        this.normalAction = safeAction(normalAction);
        this.fnAction = safeAction(fnAction);
        this.longPressAction = safeAction(longPressAction);
    }

    public static KeyboardDeckBinding of(
            String keyId,
            KeyboardDeckAction normalAction,
            KeyboardDeckAction fnAction,
            KeyboardDeckAction longPressAction) {
        return new KeyboardDeckBinding(keyId, normalAction, fnAction, longPressAction);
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
        return normalAction;
    }

    public KeyboardDeckBinding withAction(KeyboardDeckSlot slot, KeyboardDeckAction action) {
        KeyboardDeckSlot safeSlot = slot == null ? KeyboardDeckSlot.NORMAL : slot;
        if (safeSlot == KeyboardDeckSlot.FN) {
            return new KeyboardDeckBinding(keyId, normalAction, safeAction(action), longPressAction);
        }
        if (safeSlot == KeyboardDeckSlot.LONG_PRESS) {
            return new KeyboardDeckBinding(keyId, normalAction, fnAction, safeAction(action));
        }
        return new KeyboardDeckBinding(keyId, safeAction(action), fnAction, longPressAction);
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
