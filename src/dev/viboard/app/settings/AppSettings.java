package dev.viboard.app.settings;

import dev.viboard.app.i18n.AppLanguage;
import dev.viboard.app.theme.ThemeTokens;

public final class AppSettings {
    private final String languageId;
    private final String themeId;

    private AppSettings(String languageId, String themeId) {
        this.languageId = AppLanguage.forId(languageId).id();
        this.themeId = ThemeTokens.forId(themeId).id();
    }

    public static AppSettings defaults() {
        return new AppSettings(AppLanguage.CHINESE.id(), ThemeTokens.hardwareDark().id());
    }

    public static AppSettings of(String languageId, String themeId) {
        return new AppSettings(languageId, themeId);
    }

    public AppSettings withLanguage(String languageId) {
        return new AppSettings(languageId, themeId);
    }

    public AppSettings withTheme(String themeId) {
        return new AppSettings(languageId, themeId);
    }

    public String languageId() {
        return languageId;
    }

    public String themeId() {
        return themeId;
    }

    public AppLanguage language() {
        return AppLanguage.forId(languageId);
    }

    public ThemeTokens theme() {
        return ThemeTokens.forId(themeId);
    }
}
