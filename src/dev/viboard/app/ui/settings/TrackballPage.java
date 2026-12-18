package dev.viboard.app.ui.settings;

import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

import dev.viboard.app.R;
import dev.viboard.app.input.TrackballTuning;
import dev.viboard.app.settings.TrackballStore;
import dev.viboard.app.ui.main.TrackballTrial;

final class TrackballPage {
    private final SettingsUi u;
    private final TrackballStore store;
    private final TrackballTrial trial;
    private final Switch live;
    private final TextView explanation;
    private final SeekBar[] sliders = new SeekBar[3];
    private final TextView[] values = new TextView[3];
    private final LinearLayout vibration;
    private int strength;

    TrackballPage(SettingsUi u, LinearLayout preview, LinearLayout content,
            boolean connected, TrackballTrial.Output output) {
        this.u = u;
        store = new TrackballStore(u.context);
        TrackballTuning tuning = store.load();
        live = new Switch(u.context);
        live.setText(u.t(R.string.live_host));
        live.setTextColor(u.colors.ink);
        live.setTextSize(15);
        live.setMinHeight(u.dp(48));
        live.setSwitchPadding(u.dp(8));
        int[][] states = {{android.R.attr.state_checked}, {}};
        live.setThumbTintList(new ColorStateList(states, new int[]{u.colors.accent, u.colors.secondary}));
        live.setTrackTintList(new ColorStateList(states, new int[]{SettingsUi.tint(u.colors.accent,95),u.line}));

        LinearLayout demo = u.card(preview, 4);
        u.inset(demo, 14, 8);
        trial = new TrackballTrial(u.context, u.theme, u.strings, (x, y) -> {
            if (live.isEnabled() && live.isChecked()) output.move(x, y);
        });
        trial.tune(tuning);
        int height = u.context.getResources().getConfiguration().screenHeightDp;
        int size = Math.min(u.dp(Math.min(196, Math.max(120f, height - 693f))),
                Math.round(u.context.getResources().getDisplayMetrics().widthPixels * .425f));
        demo.addView(trial, SettingsUi.FILL, size);
        u.add(demo, live, 2);
        explanation = u.text("", 13, u.colors.secondary, false);
        u.add(demo, explanation, 0);
        live.setOnCheckedChangeListener((v, checked) -> updateHint());
        setConnected(connected);

        LinearLayout title = u.group(false);
        u.share(title, u.text(u.t(R.string.motion), 17, u.colors.ink, true), 0);
        TextView defaults = u.text(u.t(R.string.restore), 14, u.colors.accent, true);
        defaults.setGravity(Gravity.CENTER);
        u.interactive(defaults, 0, 10, 0, this::reset);
        u.inset(defaults, 10, 0);
        title.addView(defaults);
        u.add(content, title, 6);
        LinearLayout card = u.card(content);
        u.inset(card, 14, 10);
        slider(card, 0, R.string.sensitivity, 40, 200, tuning.sensitivity);
        slider(card, 1, R.string.acceleration, 0, 200, tuning.acceleration);
        slider(card, 2, R.string.damping, 0, 100, tuning.damping);
        u.add(card, u.text(u.t(R.string.vibration), 15, u.colors.ink, true), 3);
        strength = tuning.vibration;
        vibration = u.segments(new String[]{u.t(R.string.off),u.t(R.string.light),
                u.t(R.string.medium),u.t(R.string.strong)}, strength, selected -> {
            strength = selected;
            apply(true);
            trial.sampleVibration(strength);
        });
        u.add(card, vibration, 9);
        u.note(content, R.string.live_hint);

        u.section(content, R.string.home_gestures);
        LinearLayout guide = u.card(content);
        u.row(guide, u.t(R.string.trackball), u.t(R.string.ball_click_hint), null);
        u.divider(guide);
        u.row(guide, u.t(R.string.label_hold), u.t(R.string.hold_drag_hint), null);
        u.divider(guide);
        u.row(guide, u.t(R.string.side_key), u.t(R.string.edge_mode_hint), null);
        u.note(content, R.string.lock_hint);
    }

    void setConnected(boolean ready) {
        if (!ready) live.setChecked(false);
        u.enable(live, ready);
        updateHint();
    }

    private void updateHint() {
        explanation.setText(u.t(!live.isEnabled() ? R.string.connect_first
                : live.isChecked() ? R.string.local_only : R.string.try_here));
    }

    private void slider(LinearLayout card, int index, int label, int min, int max, int current) {
        LinearLayout heading = u.group(false);
        u.share(heading, u.text(u.t(label), 15, u.colors.ink, true), 0);
        values[index] = u.text(current + "%", 15, u.colors.accent, true);
        heading.addView(values[index]);
        u.add(card, heading, index == 0 ? 2 : 6);
        SeekBar bar = new SeekBar(u.context);
        bar.setContentDescription(u.t(label));
        bar.setMax((max - min) / 5);
        bar.setProgress((current - min) / 5);
        bar.setKeyProgressIncrement(1);
        bar.setProgressTintList(ColorStateList.valueOf(u.colors.accent));
        bar.setProgressBackgroundTintList(ColorStateList.valueOf(SettingsUi.tint(u.colors.secondary, 55)));
        GradientDrawable thumb = u.surface(u.colors.accent, 11, 0);
        thumb.setSize(u.dp(21), u.dp(21));
        bar.setThumb(thumb);
        bar.setThumbOffset(u.dp(11));
        bar.setThumbTintList(ColorStateList.valueOf(u.colors.accent));
        u.inset(bar, 12, 0);
        sliders[index] = bar;
        card.addView(bar, SettingsUi.FILL, u.dp(48));
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar source, int progress, boolean user) {
                values[index].setText((min + progress * 5) + "%");
                if (user) apply(!source.isPressed());
            }
            public void onStartTrackingTouch(SeekBar source) {
                source.getParent().requestDisallowInterceptTouchEvent(true);
            }
            public void onStopTrackingTouch(SeekBar source) {
                source.getParent().requestDisallowInterceptTouchEvent(false);
                apply(true);
            }
        });
    }

    private void apply(boolean persist) {
        TrackballTuning tuning = new TrackballTuning(40 + sliders[0].getProgress() * 5,
                sliders[1].getProgress() * 5, sliders[2].getProgress() * 5, strength);
        trial.tune(tuning);
        if (persist) store.save(tuning);
    }

    private void reset() {
        TrackballTuning defaults = TrackballTuning.DEFAULTS;
        sliders[0].setProgress((defaults.sensitivity - 40) / 5);
        sliders[1].setProgress(defaults.acceleration / 5);
        sliders[2].setProgress(defaults.damping / 5);
        strength = defaults.vibration;
        u.highlight(vibration, strength);
        apply(true);
    }
}
