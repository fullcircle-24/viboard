package dev.viboard.app.settings;

final class AppSettingsPersistence {
    private static final String KEY_LANGUAGE_ID = "language_id";
    private static final String KEY_THEME_ID = "theme_id";

    interface Preferences {
        String getString(String key, String defaultValue);

        Editor edit();
    }

    interface Editor {
        Editor putString(String key, String value);

        boolean commit();

        void apply();
    }

    static AppSettings load(Preferences preferences) {
        AppSettings defaults = AppSettings.defaults();
        return AppSettings.of(
                preferences.getString(KEY_LANGUAGE_ID, dev.viboard.app.i18n.AppLanguage.SYSTEM.id()),
                preferences.getString(KEY_THEME_ID, defaults.themeId()));
    }

    static boolean save(Preferences preferences, AppSettings settings) {
        AppSettings safeSettings = settings == null ? AppSettings.defaults() : settings;
        return preferences.edit()
                .putString(KEY_LANGUAGE_ID, safeSettings.languageId())
                .putString(KEY_THEME_ID, safeSettings.themeId())
                .commit();
    }

    private AppSettingsPersistence() {
    }
}
