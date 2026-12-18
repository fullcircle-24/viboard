package dev.viboard.app.profile;

import android.content.Context;
import android.content.SharedPreferences;

public final class KeyboardDeckStore {
    private static final String PREFS_NAME = "viboard_keyboard_deck";

    private final KeyboardDeckPersistence.Preferences preferences;

    private final KeyboardDeckProfile defaults;
    private final boolean windows;

    public KeyboardDeckStore(Context context) {
        this(context, HostProfileDefaults.MACOS_ID);
    }

    public KeyboardDeckStore(Context context, String hostProfile) {
        this(new AndroidPreferences(context.getSharedPreferences(
                preferencesName(hostProfile), Context.MODE_PRIVATE)), hostProfile);
    }

    // Keep the original name for existing installations and their custom bindings.
    static String preferencesName(String hostProfile) {
        return HostProfileDefaults.WINDOWS_ID.equals(hostProfile) ? PREFS_NAME + "_windows" : PREFS_NAME;
    }

    KeyboardDeckStore(KeyboardDeckPersistence.Preferences preferences) {
        this(preferences, HostProfileDefaults.MACOS_ID);
    }

    KeyboardDeckStore(KeyboardDeckPersistence.Preferences preferences, String hostProfile) {
        this.preferences = preferences;
        windows = HostProfileDefaults.WINDOWS_ID.equals(hostProfile);
        defaults = windows
                ? HostProfileDefaults.keyboardDeckPresetFor(HostProfileDefaults.WINDOWS_ID)
                : KeyboardDeckProfile.defaults();
    }

    public KeyboardDeckProfile load() {
        return KeyboardDeckPersistence.load(preferences, defaults, windows);
    }

    public boolean save(KeyboardDeckProfile profile) {
        return KeyboardDeckPersistence.save(preferences, profile);
    }

    private static final class AndroidPreferences implements KeyboardDeckPersistence.Preferences {
        private final SharedPreferences preferences;

        AndroidPreferences(SharedPreferences preferences) {
            this.preferences = preferences;
        }

        @Override
        public String getString(String key, String defaultValue) {
            return preferences.getString(key, defaultValue);
        }

        @Override
        public KeyboardDeckPersistence.Editor edit() {
            return new AndroidEditor(preferences.edit());
        }
    }

    private static final class AndroidEditor implements KeyboardDeckPersistence.Editor {
        private final SharedPreferences.Editor editor;

        AndroidEditor(SharedPreferences.Editor editor) {
            this.editor = editor;
        }

        @Override
        public KeyboardDeckPersistence.Editor putString(String key, String value) {
            editor.putString(key, value);
            return this;
        }

        @Override
        public boolean commit() {
            return editor.commit();
        }

        @Override
        public void apply() {
            editor.apply();
        }
    }
}
