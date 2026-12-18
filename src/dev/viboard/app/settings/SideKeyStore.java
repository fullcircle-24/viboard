package dev.viboard.app.settings;

import android.content.Context;
import android.content.SharedPreferences;
import dev.viboard.app.R;
import dev.viboard.app.i18n.UiText;
import dev.viboard.app.profile.KeyboardDeckProfile;
import dev.viboard.app.profile.SideKey;

public final class SideKeyStore {
    private final SharedPreferences prefs;
    private final boolean windows;
    private final String prefix;

    public SideKeyStore(Context context, boolean windows) {
        this.windows = windows;
        prefix = windows ? "win." : "mac.";
        prefs = context.getSharedPreferences("viboard_side_key", Context.MODE_PRIVATE);
        // Seed both profiles once. Translating the interface never changes an assigned action.
        if (!prefs.contains("default_middle")) {
            boolean english = "en".equals(context.getResources().getConfiguration()
                    .getLocales().get(0).getLanguage());
            prefs.edit().putBoolean("default_middle", english && !UiText.from(context).isChinese()).apply();
        }
    }

    public SideKey load(KeyboardDeckProfile deck) {
        SideKey.Input input = SideKey.Input.forHost(windows, prefs.getString(prefix + "input", ""));
        boolean middle = prefs.getBoolean(prefix + "middle", prefs.getBoolean("default_middle", true));
        if (input.conflicts(deck)) middle = true;
        return new SideKey(middle, input);
    }

    public void save(boolean middle, SideKey.Input input) {
        prefs.edit().putBoolean(prefix + "middle", middle)
                .putString(prefix + "input", input.name()).apply();
    }

    public static String label(UiText words, SideKey.Input input) {
        switch (input) {
            case LEFT_SHIFT: return words.get(R.string.side_left_shift);
            case RIGHT_SHIFT: return words.get(R.string.side_right_shift);
            case CTRL_SPACE: return "Ctrl + Space";
            case WIN_SPACE: return "Win + Space";
            case CAPS: return "Caps Lock";
            default: throw new IllegalArgumentException();
        }
    }
}
