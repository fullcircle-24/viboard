package dev.viboard.app.ui.settings;

public final class SettingsAppAction {
    public enum Kind {
        SELECT_LANGUAGE,
        SELECT_THEME
    }

    private final Kind kind;
    private final String id;

    private SettingsAppAction(Kind kind, String id) {
        this.kind = kind;
        this.id = id;
    }

    static SettingsAppAction selectLanguage(String id) {
        return new SettingsAppAction(Kind.SELECT_LANGUAGE, id);
    }

    static SettingsAppAction selectTheme(String id) {
        return new SettingsAppAction(Kind.SELECT_THEME, id);
    }

    public Kind kind() {
        return kind;
    }

    public String id() {
        return id;
    }
}
