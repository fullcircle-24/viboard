package dev.viboard.app.ui.settings;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import dev.viboard.app.i18n.UiText;
import dev.viboard.app.theme.ThemeTokens;
import dev.viboard.app.ui.main.DeckFinish;

final class SettingsUi {
    static final int FILL = ViewGroup.LayoutParams.MATCH_PARENT;
    static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;
    final Context context;
    final ThemeTokens theme;
    final DeckFinish colors;
    final UiText strings;
    final int onAccent;
    final int subtle;
    final int line;

    SettingsUi(Context context, ThemeTokens theme, UiText strings) {
        this.context = context;
        this.theme = theme;
        this.strings = strings;
        colors = DeckFinish.forTheme(theme);
        onAccent = colors.dark() ? 0xff0b2a27 : 0xffffffff;
        subtle = tint(colors.accent, 24);
        line = tint(colors.secondary, 38);
    }

    String t(int id) { return strings.get(id); }

    static int tint(int color, int opacity) {
        return (color & 0x00ffffff) | (opacity << 24);
    }

    int dp(float d) { return Math.round(d * context.getResources().getDisplayMetrics().density); }

    LinearLayout group(boolean column) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(column ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        box.setGravity(Gravity.CENTER_VERTICAL);
        return box;
    }

    GradientDrawable surface(int color, float radius, int border) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(dp(radius));
        if (border != 0) bg.setStroke(Math.max(1, dp(.8f)), border);
        return bg;
    }

    void interactive(View view, int background, int radius, int border, Runnable action) {
        view.setBackground(new RippleDrawable(ColorStateList.valueOf(tint(colors.accent, 50)),
                surface(background, radius, border), surface(0xffffffff, radius, 0)));
        view.setFocusable(true);
        view.setOnClickListener(v -> action.run());
        view.setMinimumHeight(dp(48));
    }

    void inset(View view, int side, int vertical) {
        view.setPadding(dp(side), dp(vertical), dp(side), dp(vertical));
    }

    void add(LinearLayout parent, View child, int gap) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(FILL, WRAP);
        params.topMargin = dp(gap);
        parent.addView(child, params);
    }

    void share(LinearLayout parent, View child, int gap) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, WRAP, 1);
        params.setMarginStart(dp(gap));
        parent.addView(child, params);
    }

    TextView text(String value, float size, int color, boolean medium) {
        TextView v = new TextView(context);
        v.setText(value);
        v.setTextSize(size);
        v.setTextColor(color);
        if (medium) v.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        v.setIncludeFontPadding(false);
        v.setGravity(Gravity.CENTER_VERTICAL);
        return v;
    }

    LinearLayout card(LinearLayout parent) {
        return card(parent, 9);
    }

    LinearLayout card(LinearLayout parent, int gap) {
        LinearLayout box = group(true);
        box.setBackground(surface(colors.faceTop, 17, line));
        inset(box, 5, 5);
        add(parent, box, gap);
        return box;
    }

    TextView section(LinearLayout parent, int id) {
        TextView label = text(t(id), 14, colors.secondary, true);
        inset(label, 4, 0);
        add(parent, label, 19);
        return label;
    }

    void note(LinearLayout parent, int id) {
        TextView label = text(t(id), 13, colors.secondary, false);
        label.setLineSpacing(dp(2), 1);
        inset(label, 5, 2);
        add(parent, label, 8);
    }

    TextView button(String title, boolean accent, Runnable click) {
        TextView v = text(title, 15, accent ? onAccent : colors.accent, true);
        v.setGravity(Gravity.CENTER);
        interactive(v, accent ? colors.accent : subtle, 12, 0, click);
        inset(v, 7, 9);
        return v;
    }

    void enable(View view, boolean enabled) {
        view.setEnabled(enabled);
        view.setAlpha(enabled ? 1f : .5f);
    }

    LinearLayout row(LinearLayout parent, String name, String value, Runnable click) {
        LinearLayout r = group(false);
        LinearLayout labels = group(true);
        labels.addView(text(name, 16, colors.ink, true));
        if (value != null && !value.isEmpty()) {
            TextView detail = text(value, 13, colors.secondary, false);
            detail.setLineSpacing(dp(2), 1);
            add(labels, detail, 4);
        }
        share(r, labels, 0);
        if (click != null) {
            TextView next = text("›", 26, colors.secondary, false);
            next.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            next.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            r.addView(next, dp(25), WRAP);
            interactive(r, 0, 12, 0, click);
        }
        r.setMinimumHeight(dp(52));
        inset(r, 12, 12);
        add(parent, r, 0);
        return r;
    }

    void divider(LinearLayout parent) {
        View lineView = new View(context);
        lineView.setBackgroundColor(line);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(FILL, 1);
        lp.setMargins(dp(12), 0, dp(12), 0);
        parent.addView(lineView, lp);
    }

    void info(LinearLayout parent, String label, String value) {
        LinearLayout r = group(false);
        share(r, text(label, 14, colors.secondary, false), 0);
        TextView right = text(value, 14, colors.ink, true);
        right.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        right.setMaxWidth((int) (context.getResources().getDisplayMetrics().widthPixels * .54));
        r.addView(right);
        inset(r, 12, 9);
        add(parent, r, 0);
    }

    LinearLayout segments(String[] labels, int selected, java.util.function.IntConsumer select) {
        LinearLayout bar = group(false);
        bar.setBackground(surface(tint(colors.secondary, 24), 14, 0));
        inset(bar, 3, 3);
        for (int i = 0; i < labels.length; i++) {
            int index = i;
            TextView item = text(labels[i], 14, colors.secondary, true);
            item.setGravity(Gravity.CENTER);
            item.setMinHeight(dp(48));
            item.setPadding(dp(3),dp(4),dp(3),dp(4));
            item.setOnClickListener(v -> {
                highlight(bar, index);
                select.accept(index);
            });
            item.setFocusable(true);
            share(bar, item, 0);
        }
        highlight(bar, selected);
        return bar;
    }

    void highlight(LinearLayout bar, int selected) {
        for (int i = 0; i < bar.getChildCount(); i++) {
            TextView item = (TextView) bar.getChildAt(i);
            boolean active = i == selected;
            item.setSelected(active);
            item.setBackground(active ? surface(colors.faceTop, 11, line) : null);
            item.setTextColor(active ? colors.accent : colors.secondary);
        }
    }
}
