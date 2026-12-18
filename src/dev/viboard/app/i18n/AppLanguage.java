package dev.viboard.app.i18n;

public enum AppLanguage {
    SYSTEM("system", "System"),
    CHINESE("zh", "中文"),
    ENGLISH("en", "English"),
    JAPANESE("ja", "日本語"),
    SPANISH("es", "Español"),
    PORTUGUESE("pt", "Português"),
    KOREAN("ko", "한국어");

    private final String id;
    private final String displayName;

    AppLanguage(String id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public static AppLanguage[] options() {
        return new AppLanguage[]{SYSTEM, CHINESE, ENGLISH};
    }

    public static AppLanguage forId(String id) {
        if (id == null || id.length() == 0) {
            return CHINESE;
        }
        for (AppLanguage language : values()) {
            if (language.id.equals(id)) {
                return language;
            }
        }
        return CHINESE;
    }
}
