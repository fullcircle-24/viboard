package dev.viboard.app.profile;

public final class KeyboardDeckProfile {
    private final KeyboardDeckBinding[] bindings;

    private KeyboardDeckProfile(KeyboardDeckBinding[] bindings) {
        this.bindings = normalize(bindings);
    }

    public static KeyboardDeckProfile defaults() {
        return new KeyboardDeckProfile(KeyboardDeckDefaults.bindings());
    }

    public static KeyboardDeckProfile defaultsForHost(String hostProfileId) {
        return HostProfileDefaults.keyboardDeckProfileFor(hostProfileId);
    }

    public static KeyboardDeckProfile of(KeyboardDeckBinding[] bindings) {
        return new KeyboardDeckProfile(bindings);
    }

    public KeyboardDeckBinding[] bindings() {
        return bindings.clone();
    }

    public KeyboardDeckBinding bindingFor(String keyId) {
        for (KeyboardDeckBinding binding : bindings) {
            if (binding.keyId().equals(keyId)) {
                return binding;
            }
        }
        return bindings[0];
    }

    public KeyboardDeckAction actionFor(String keyId, KeyboardDeckSlot slot) {
        return bindingFor(keyId).actionFor(slot);
    }

    public boolean hasHold(String keyId) {
        return actionFor(keyId, KeyboardDeckSlot.HOLD).kind() == KeyboardDeckActionKind.KEYBOARD_SHORTCUT;
    }

    public KeyboardDeckProfile withAction(
            String keyId,
            KeyboardDeckSlot slot,
            KeyboardDeckAction action) {
        KeyboardDeckBinding[] next = bindings();
        for (int i = 0; i < next.length; i++) {
            if (next[i].keyId().equals(keyId)) {
                next[i] = next[i].withAction(slot, action);
                return new KeyboardDeckProfile(next);
            }
        }
        throw new IllegalArgumentException("unknown keyboard deck key " + keyId);
    }

    private static KeyboardDeckBinding[] normalize(KeyboardDeckBinding[] source) {
        if (source == null || source.length != KeyboardDeckDefaults.keyIds().length) {
            throw new IllegalArgumentException("keyboard deck profile has wrong key count");
        }
        KeyboardDeckBinding[] copy = source.clone();
        for (String keyId : KeyboardDeckDefaults.keyIds()) {
            if (!containsKey(copy, keyId)) {
                throw new IllegalArgumentException("keyboard deck profile missing " + keyId);
            }
        }
        for (int i = 0; i < copy.length; i++) {
            if (copy[i] == null) {
                throw new IllegalArgumentException("keyboard deck binding must not be null");
            }
            for (int j = i + 1; j < copy.length; j++) {
                if (copy[j] != null && copy[i].keyId().equals(copy[j].keyId())) {
                    throw new IllegalArgumentException("duplicate keyboard deck key " + copy[i].keyId());
                }
            }
        }
        return copy;
    }

    private static boolean containsKey(KeyboardDeckBinding[] bindings, String keyId) {
        for (KeyboardDeckBinding binding : bindings) {
            if (binding != null && binding.keyId().equals(keyId)) {
                return true;
            }
        }
        return false;
    }
}
