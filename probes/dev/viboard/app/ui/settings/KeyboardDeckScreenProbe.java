package dev.viboard.app.ui.settings;

import dev.viboard.app.profile.HostProfileDefaults;
import dev.viboard.app.profile.KeyboardDeckAction;
import dev.viboard.app.profile.KeyboardDeckProfile;
import dev.viboard.app.profile.KeyboardDeckSlot;
import dev.viboard.app.ui.main.KeyboardDeckLayout;

public final class KeyboardDeckScreenProbe {
    public static void main(String[] args) {
        for (String host : new String[]{HostProfileDefaults.MACOS_ID, HostProfileDefaults.WINDOWS_ID}) {
            KeyboardDeckProfile deck = HostProfileDefaults.keyboardDeckPresetFor(host);
            for (KeyboardDeckLayout.Entry entry : KeyboardDeckLayout.entries()) {
                if (entry.key() == KeyboardDeckLayout.Key.FN) continue;
                String id = entry.key().name();
                for (KeyboardDeckSlot slot : KeyboardDeckSlot.values()) {
                    if (slot == KeyboardDeckSlot.HOLD) {
                        KeyboardDeckAction press = KeyboardDeckAction.keyboardShortcut("Right Ctrl", 16, 0);
                        KeyboardDeckProfile held = deck.withAction(id, slot, press);
                        if (deck.hasHold(id) || !held.hasHold(id) || held.actionFor(id, slot) != press
                                || held.withAction(id, slot, KeyboardDeckAction.textCommand("A", "a", true)).hasHold(id)
                                || held.withAction(id, slot, KeyboardDeckAction.disabled()).hasHold(id)) {
                            throw new AssertionError(host + " " + id + " hold");
                        }
                        continue;
                    }
                    KeyboardDeckAction chosen = KeyboardDeckAction.textCommand("Check", "/check", true);
                    KeyboardDeckProfile edited = deck.withAction(id, slot, chosen);
                    if (!"/check".equals(edited.actionFor(id, slot).text())) {
                        throw new AssertionError(host + " " + id + " " + slot);
                    }
                }
            }
        }
        System.out.println("KeyboardDeckScreenProbe passed");
    }
}
