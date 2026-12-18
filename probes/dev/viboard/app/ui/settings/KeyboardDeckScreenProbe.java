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
