package dev.viboard.app.profile;

import android.content.Context;
import android.content.SharedPreferences;

public final class ToolProfileStore {
    private static final String PREFS_NAME = "viboard_tool_profiles";

    private final ToolProfilePersistence.Preferences preferences;

    public ToolProfileStore(Context context) {
        this(new AndroidPreferences(context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)));
    }

    ToolProfileStore(ToolProfilePersistence.Preferences preferences) {
        this.preferences = preferences;
    }

    public ToolProfileSet load() {
        return ToolProfilePersistence.load(preferences);
    }

    public boolean save(ToolProfileSet profileSet) {
        return ToolProfilePersistence.save(preferences, profileSet);
    }

    private static final class AndroidPreferences implements ToolProfilePersistence.Preferences {
        private final SharedPreferences preferences;

        AndroidPreferences(SharedPreferences preferences) {
            this.preferences = preferences;
        }

        @Override
        public String getString(String key, String defaultValue) {
            return preferences.getString(key, defaultValue);
        }

        @Override
        public ToolProfilePersistence.Editor edit() {
            return new AndroidEditor(preferences.edit());
        }
    }

    private static final class AndroidEditor implements ToolProfilePersistence.Editor {
        private final SharedPreferences.Editor editor;

        AndroidEditor(SharedPreferences.Editor editor) {
            this.editor = editor;
        }

        @Override
        public ToolProfilePersistence.Editor putString(String key, String value) {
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
