package dev.viboard.app.ui.settings;

import android.app.AlertDialog;
import android.widget.LinearLayout;
import android.widget.Toast;

import dev.viboard.app.R;
import dev.viboard.app.profile.KeyboardDeckProfile;
import dev.viboard.app.profile.SideKey;
import dev.viboard.app.settings.SideKeyStore;

import java.util.function.Supplier;

/** One key on the right of the ball. Voice shortcuts always keep their bindings. */
final class SideKeyEditor {
    private final SideKeyStore store;
    private final boolean windows;
    private final Supplier<KeyboardDeckProfile> deck;

    SideKeyEditor(SideKeyStore store, boolean windows, Supplier<KeyboardDeckProfile> deck) {
        this.store = store;
        this.windows = windows;
        this.deck = deck;
    }

    void draw(SettingsUi u, LinearLayout parent) {
        u.section(parent, R.string.side_key).append(windows ? "  ·  Win" : "  ·  Mac");
        LinearLayout card = u.card(parent);
        bind(u, card);
        u.note(parent, R.string.side_guide);
    }

    private void bind(SettingsUi u, LinearLayout card) {
        card.removeAllViews();
        SideKey key = store.load(deck.get());
        String[] choices = {u.t(R.string.side_input_action), u.t(R.string.side_middle_action)};
        LinearLayout bar = u.segments(choices, key.middle ? 1 : 0, index -> {
            if (index == 0 && key.input.conflicts(deck.get())) {
                pick(u, card, key);
            } else {
                store.save(index == 1, key.input);
            }
            bind(u, card);
        });
        u.inset(bar, 8, 8);
        u.add(card, bar, 0);
        if (!key.middle) {
            u.divider(card);
            u.row(card, u.t(R.string.side_shortcut), SideKeyStore.label(u.strings, key.input),
                    () -> pick(u, card, key));
        }
    }

    private void pick(SettingsUi u, LinearLayout card, SideKey key) {
        SideKey.Input[] presets = {SideKey.Input.LEFT_SHIFT, SideKey.Input.RIGHT_SHIFT,
                SideKey.Input.CTRL_SPACE, windows ? SideKey.Input.WIN_SPACE : SideKey.Input.CAPS};
        String[] labels = new String[presets.length];
        int checked = -1;
        for (int i = 0; i < presets.length; i++) {
            labels[i] = SideKeyStore.label(u.strings, presets[i]);
            if (!key.middle && key.input == presets[i]) checked = i;
        }
        new AlertDialog.Builder(u.context, u.colors.dark() ? android.R.style.Theme_Material_Dialog_Alert
                : android.R.style.Theme_Material_Light_Dialog_Alert)
                .setTitle(u.t(R.string.side_shortcut))
                .setSingleChoiceItems(labels, checked, (dialog, i) -> {
                    if (presets[i].conflicts(deck.get())) {
                        Toast.makeText(u.context, u.t(R.string.side_conflict), Toast.LENGTH_SHORT).show();
                    } else {
                        store.save(false, presets[i]);
                    }
                    dialog.dismiss();
                    bind(u, card);
                }).setNegativeButton(u.t(R.string.cancel), null).show();
    }
}
