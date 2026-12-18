package dev.viboard.app.settings;

import java.util.HashMap;
import java.util.Map;

public final class AppSettingsProbe {
    public static void main(String[] args) {
        AppSettings defaults = AppSettings.defaults();
        assertEquals("zh", defaults.languageId(), "default language");
        assertEquals("hardware_dark", defaults.themeId(), "default theme");

        AppSettings selected = defaults.withLanguage("ja").withTheme("warm_code");
        assertEquals("ja", selected.languageId(), "selected language");
        assertEquals("日本語", selected.language().displayName(), "selected language name");
        assertEquals("warm_code", selected.themeId(), "selected theme");
        assertEquals("Warm Code", selected.theme().displayName(), "selected theme name");

        AppSettings fallback = AppSettings.of("missing", "missing");
        assertEquals("zh", fallback.languageId(), "fallback language");
        assertEquals("hardware_dark", fallback.themeId(), "fallback theme");

        FakeSharedPreferences preferences = new FakeSharedPreferences(true);
        AppSettingsStore store = new AppSettingsStore(preferences);
        assertTrue(store.save(defaults.withLanguage("pt").withTheme("fresh_light")), "settings save");
        assertTrue(preferences.commitCalled(), "settings save uses commit");
        assertFalse(preferences.applyCalled(), "settings save does not use apply");
        AppSettings loaded = store.load();
        assertEquals("pt", loaded.languageId(), "stored language");
        assertEquals("fresh_light", loaded.themeId(), "stored theme");

        FakeSharedPreferences failingPreferences = new FakeSharedPreferences(false);
        AppSettingsStore failingStore = new AppSettingsStore(failingPreferences);
        assertFalse(failingStore.save(defaults.withLanguage("ko")), "failed save returns false");
        assertEquals("system", failingStore.load().languageId(), "failed save keeps defaults");
        System.out.println("AppSettingsProbe passed");
    }

    private static void assertEquals(String expected, String actual, String label) {
        if (!expected.equals(actual)) {
            throw new AssertionError(label + " expected " + expected + " but was " + actual);
        }
    }

    private static void assertTrue(boolean value, String label) {
        if (!value) {
            throw new AssertionError(label + " expected true");
        }
    }

    private static void assertFalse(boolean value, String label) {
        if (value) {
            throw new AssertionError(label + " expected false");
        }
    }

    private static final class FakeSharedPreferences implements AppSettingsPersistence.Preferences {
        private final Map<String, String> strings = new HashMap<>();
        private final boolean commitResult;
        private boolean commitCalled;
        private boolean applyCalled;

        FakeSharedPreferences(boolean commitResult) {
            this.commitResult = commitResult;
        }

        boolean commitCalled() {
            return commitCalled;
        }

        boolean applyCalled() {
            return applyCalled;
        }

        @Override
        public String getString(String key, String defValue) {
            return strings.containsKey(key) ? strings.get(key) : defValue;
        }

        @Override
        public AppSettingsPersistence.Editor edit() {
            return new FakeEditor();
        }

        private final class FakeEditor implements AppSettingsPersistence.Editor {
            private final Map<String, String> pending = new HashMap<>();

            @Override
            public AppSettingsPersistence.Editor putString(String key, String value) {
                pending.put(key, value);
                return this;
            }

            @Override
            public boolean commit() {
                commitCalled = true;
                if (commitResult) {
                    applyPending();
                }
                return commitResult;
            }

            @Override
            public void apply() {
                applyCalled = true;
                applyPending();
            }

            private void applyPending() {
                for (Map.Entry<String, String> entry : pending.entrySet()) {
                    strings.put(entry.getKey(), entry.getValue());
                }
            }
        }
    }

    private AppSettingsProbe() {
    }
}
