package dev.viboard.app.settings;

import android.content.Context;
import android.content.SharedPreferences;

public final class AppSettingsStore {
    private static final String PREFS_NAME = "viboard_app_settings";

    private final AppSettingsPersistence.Preferences preferences;

    public AppSettingsStore(Context context) {
        this(new AndroidPreferences(context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)));
    }

    AppSettingsStore(AppSettingsPersistence.Preferences preferences) {
        this.preferences = preferences;
    }

    public AppSettings load() {
        return AppSettingsPersistence.load(preferences);
    }

    public boolean save(AppSettings settings) {
        return AppSettingsPersistence.save(preferences, settings);
    }

    private static final class AndroidPreferences implements AppSettingsPersistence.Preferences {
        private final SharedPreferences preferences;

        AndroidPreferences(SharedPreferences preferences) {
            this.preferences = preferences;
        }

        @Override
        public String getString(String key, String defaultValue) {
            return preferences.getString(key, defaultValue);
        }

        @Override
        public AppSettingsPersistence.Editor edit() {
            return new AndroidEditor(preferences.edit());
        }
    }

    private static final class AndroidEditor implements AppSettingsPersistence.Editor {
        private final SharedPreferences.Editor editor;

        AndroidEditor(SharedPreferences.Editor editor) {
            this.editor = editor;
        }

        @Override
        public AppSettingsPersistence.Editor putString(String key, String value) {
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
