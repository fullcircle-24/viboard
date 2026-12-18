package dev.viboard.app.i18n;

public final class AppLanguageProbe {
    public static void main(String[] args) {
        AppLanguage[] options = AppLanguage.options();
        if (options.length != 3) {
            throw new AssertionError("expected 3 languages but was " + options.length);
        }
        assertLanguage(options[0], "system", "System");
        assertLanguage(options[1], "zh", "中文");
        assertLanguage(options[2], "en", "English");
        assertUniqueIds(options);
        assertSame(AppLanguage.JAPANESE, AppLanguage.forId("ja"), "ja lookup");
        assertSame(AppLanguage.CHINESE, AppLanguage.forId("missing"), "fallback lookup");
        System.out.println("AppLanguageProbe passed");
    }

    private static void assertLanguage(AppLanguage language, String id, String displayName) {
        if (!id.equals(language.id())) {
            throw new AssertionError("id expected " + id + " but was " + language.id());
        }
        if (!displayName.equals(language.displayName())) {
            throw new AssertionError("displayName expected " + displayName
                    + " but was " + language.displayName());
        }
    }

    private static void assertUniqueIds(AppLanguage[] options) {
        for (int i = 0; i < options.length; i++) {
            for (int j = i + 1; j < options.length; j++) {
                if (options[i].id().equals(options[j].id())) {
                    throw new AssertionError("duplicate language id " + options[i].id());
                }
            }
        }
    }

    private static void assertSame(AppLanguage expected, AppLanguage actual, String label) {
        if (expected != actual) {
            throw new AssertionError(label + " expected " + expected + " but was " + actual);
        }
    }

    private AppLanguageProbe() {
    }
}
