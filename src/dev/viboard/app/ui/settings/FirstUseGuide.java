package dev.viboard.app.ui.settings;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import dev.viboard.app.R;
import dev.viboard.app.i18n.UiText;
import dev.viboard.app.profile.ShortcutLabels;
import dev.viboard.app.profile.HostProfileDefaults;
import dev.viboard.app.profile.KeyboardDeckAction;
import dev.viboard.app.profile.KeyboardDeckDefaults;
import dev.viboard.app.profile.KeyboardDeckProfile;
import dev.viboard.app.profile.KeyboardDeckSlot;
import dev.viboard.app.profile.KeyboardDeckActionKind;
import dev.viboard.app.theme.ThemeTokens;
import dev.viboard.app.ui.main.ControlButtonView;
import dev.viboard.app.ui.main.GuideIcon;

/** Acknowledge on an explicit choice, never on disconnect or during an Android permission prompt. */
public final class FirstUseGuide {
    private static final String SEEN = "first_connection_guide_seen";
    private final Activity activity;
    private final SharedPreferences preferences;
    private Dialog dialog;
    private boolean automatic;
    private boolean pendingBallHint;

    public FirstUseGuide(Activity activity) {
        this.activity = activity;
        preferences = activity.getSharedPreferences("viboard_welcome", Context.MODE_PRIVATE);
    }

    public boolean unseen() {
        return !preferences.getBoolean(SEEN, false);
    }

    public void pause() {
        if (dialog != null) dialog.dismiss();
        dialog = null;
    }

    public void disconnected() {
        if (automatic) pause();
    }

    public boolean takeBallHint() {
        if (!pendingBallHint || dialog != null) return false;
        pendingBallHint = false;
        return true;
    }

    public void show(ThemeTokens theme, String host, KeyboardDeckProfile deck, boolean auto,
            Runnable configure) {
        if (dialog != null || activity.isFinishing() || activity.isDestroyed()
                || !activity.hasWindowFocus() || (auto && !unseen())) return;
        automatic = auto;
        SettingsUi u = new SettingsUi(activity, theme, UiText.from(activity));
        Dialog sheet = new Dialog(activity);
        sheet.requestWindowFeature(Window.FEATURE_NO_TITLE);
        sheet.setCanceledOnTouchOutside(false);
        sheet.setOnCancelListener(d -> acknowledge());
        dialog = sheet;

        // Keep the actions reachable when large fonts make the instructions scroll.
        LinearLayout panel = u.group(true);
        panel.setBackground(u.surface(u.colors.bodyTop, 24, u.line));
        u.inset(panel, 20, 18);
        ScrollView scroll = new ScrollView(activity);
        panel.addView(scroll, new LinearLayout.LayoutParams(SettingsUi.FILL, SettingsUi.WRAP, 1f));
        LinearLayout body = u.group(true);
        scroll.addView(body);
        u.add(body, u.text(u.t(R.string.quick_start), 14, u.colors.accent, true), 0);
        TextView title = u.text(u.t(R.string.welcome_title), 22, u.colors.ink, true);
        title.setAccessibilityHeading(true);
        u.add(body, title, 6);

        LinearLayout items = u.card(body, 18);
        LinearLayout mic = item(u, items, ControlButtonView.ICON_MIC, R.string.guide_voice,
                R.string.guide_voice_body);
        String preset = HostProfileDefaults.WINDOWS_ID.equals(host) ? "Win" : "Mac";
        boolean hold = deck.hasHold(KeyboardDeckDefaults.KEY_MIC);
        KeyboardDeckAction action = deck.actionFor(KeyboardDeckDefaults.KEY_MIC,
                hold ? KeyboardDeckSlot.HOLD : KeyboardDeckSlot.NORMAL);
        String shortcut = action.kind() == KeyboardDeckActionKind.KEYBOARD_SHORTCUT
                ? u.strings.label(ShortcutLabels.forHost(action, HostProfileDefaults.WINDOWS_ID.equals(host))) : u.t(R.string.guide_unset);
        u.add(mic, u.text(preset + "  ·  " + u.t(hold ? R.string.label_hold : R.string.tap) + "  ·  " + shortcut,
                14, u.colors.accent, true), 8);
        u.divider(items);
        item(u, items, ControlButtonView.ICON_HOLD, R.string.guide_ball, R.string.guide_ball_body);
        u.divider(items);
        item(u, items, ControlButtonView.ICON_ENTER, R.string.guide_enter, R.string.guide_enter_body);

        u.add(panel, u.button(u.t(R.string.guide_set_voice), true, () -> {
            acknowledge();
            sheet.dismiss();
            configure.run();
        }), 18);
        u.add(panel, u.button(u.t(R.string.guide_done), false, () -> {
            acknowledge();
            sheet.dismiss();
        }), 8);

        sheet.setContentView(panel);
        Window window = sheet.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.setDimAmount(.60f);
        int width = activity.getWindow().getDecorView().getWidth();
        window.setLayout(Math.min(u.dp(430), width - u.dp(32)), SettingsUi.WRAP);
        sheet.show();
    }

    private void acknowledge() {
        preferences.edit().putBoolean(SEEN, true).apply();
        pendingBallHint = true;
        dialog = null;
    }

    private static LinearLayout item(SettingsUi u, LinearLayout parent, int icon,
            int title, int description) {
        LinearLayout row = u.group(false);
        row.setGravity(Gravity.TOP);
        u.inset(row, 10, 13);
        GuideIcon mark = new GuideIcon(u.context, icon, u.colors.accent);
        mark.setBackground(u.surface(u.subtle, 11, 0));
        row.addView(mark, u.dp(35), u.dp(35));
        LinearLayout text = u.group(true);
        u.add(text, u.text(u.t(title), 16, u.colors.ink, true), 0);
        TextView detail = u.text(u.t(description), 14, u.colors.secondary, false);
        detail.setLineSpacing(u.dp(2), 1);
        u.add(text, detail, 5);
        u.share(row, text, 12);
        u.add(parent, row, 0);
        return text;
    }
}
