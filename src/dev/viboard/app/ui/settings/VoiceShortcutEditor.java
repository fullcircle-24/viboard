package dev.viboard.app.ui.settings;

import android.app.AlertDialog;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import dev.viboard.app.R;
import dev.viboard.app.hid.HidReports;
import dev.viboard.app.hid.HidUsage;
import dev.viboard.app.profile.ShortcutLabels;
import dev.viboard.app.profile.KeyboardDeckAction;
import dev.viboard.app.profile.KeyboardDeckActionKind;

/** Edits a mic gesture or a held keyboard shortcut without sending a report to the host. */
final class VoiceShortcutEditor {
    private static final int[] MASKS = {
            HidReports.MOD_LEFT_CTRL, HidReports.MOD_LEFT_SHIFT, HidReports.MOD_LEFT_ALT,
            HidReports.MOD_LEFT_GUI, HidReports.MOD_RIGHT_CTRL, HidReports.MOD_RIGHT_SHIFT,
            HidReports.MOD_RIGHT_ALT, HidReports.MOD_RIGHT_GUI
    };
    private static final int F1 = 0x3a;
    private final SettingsUi u;
    private final String gesture;
    private final String current;
    private final Consumer<KeyboardDeckAction> save;
    private final String[] modifiers;
    private final List<String> names = new ArrayList<>();
    private final List<Integer> codes = new ArrayList<>();
    private final String gui;
    private final boolean windows;
    private final boolean hold;
    private int mask;
    private int usage;
    private TextView preview;
    private TextView mainKey;
    private TextView submit;
    private LinearLayout toggles;
    private LinearLayout choices;

    VoiceShortcutEditor(SettingsUi u, boolean windows, String gesture, KeyboardDeckAction action,
            String description, boolean hold, Consumer<KeyboardDeckAction> save) {
        this.u = u;
        this.gesture = gesture;
        this.windows = windows;
        this.current = description;
        this.save = save;
        this.hold = hold;
        gui = windows ? "Win" : "Cmd";
        modifiers = new String[]{"Left Ctrl", "Left Shift", ShortcutLabels.alt(windows, false), "Left " + gui,
                "Right Ctrl", "Right Shift", ShortcutLabels.alt(windows, true), "Right " + gui};
        addKey(0, "");
        addKey(HidUsage.KEY_SPACE, "Space");
        addKey(HidUsage.KEY_ENTER, "Enter");
        addKey(HidUsage.KEY_TAB, "Tab");
        addKey(HidUsage.KEY_ESCAPE, "Esc");
        addKey(HidUsage.KEY_BACKSPACE, "Backspace");
        addKey(HidUsage.KEY_DELETE_FORWARD, "Delete");
        addKey(HidUsage.KEY_LEFT, "←");
        addKey(HidUsage.KEY_UP, "↑");
        addKey(HidUsage.KEY_RIGHT, "→");
        addKey(HidUsage.KEY_DOWN, "↓");
        addKey(HidUsage.KEY_HOME, "Home");
        addKey(HidUsage.KEY_END, "End");
        addKey(HidUsage.KEY_PAGE_UP, "PgUp");
        addKey(HidUsage.KEY_PAGE_DOWN, "PgDn");
        addKey(HidUsage.KEY_SLASH, "/");
        for (int i = 0; i < 12; ++i) addKey(F1 + i, "F" + (i + 1));
        for (int i = 0; i < 26; ++i) addKey(HidUsage.KEY_A + i, String.valueOf((char) ('A' + i)));
        for (int i = 0; i < 10; ++i) addKey(HidUsage.KEY_1 + i, String.valueOf((i + 1) % 10));
        if (action.kind() == KeyboardDeckActionKind.KEYBOARD_SHORTCUT
                && codes.contains(action.usage()) && (action.modifier() & ~supportedMask()) == 0) {
            mask = action.modifier();
            usage = action.usage();
        }
    }

    private int supportedMask() {
        int result = 0;
        for (int bit : MASKS) result |= bit;
        return result;
    }

    private void addKey(int usage, String key) {
        codes.add(usage);
        names.add(key);
    }

    void draw(LinearLayout parent) {
        LinearLayout info = u.card(parent);
        u.info(info, gesture, current);
        u.note(parent, hold ? R.string.hold_hint : R.string.voice_release);
        u.section(parent, R.string.voice_presets);
        choices = u.card(parent);
        preset(ShortcutLabels.alt(windows, false), HidReports.MOD_LEFT_ALT, 0);
        preset(ShortcutLabels.alt(windows, true), HidReports.MOD_RIGHT_ALT, 0);
        if (hold) {
            if (windows) {
                preset("Right Ctrl", HidReports.MOD_RIGHT_CTRL, 0);
                preset("Right Ctrl+Right Shift", HidReports.MOD_RIGHT_CTRL | HidReports.MOD_RIGHT_SHIFT, 0);
            } else {
                preset("Right Command", HidReports.MOD_RIGHT_GUI, 0);
                preset("Right Command+Right Option", HidReports.MOD_RIGHT_GUI | HidReports.MOD_RIGHT_ALT, 0);
            }
            preset("Space", 0, HidUsage.KEY_SPACE);
        } else {
            if (windows) preset("Win+H", HidReports.MOD_LEFT_GUI, HidReports.KEY_H);
            preset("Ctrl+Space", HidReports.MOD_LEFT_CTRL, HidUsage.KEY_SPACE);
            preset(gui + "+Shift+Space", HidReports.MOD_LEFT_GUI | HidReports.MOD_LEFT_SHIFT,
                    HidUsage.KEY_SPACE);
            preset("Ctrl+Shift+Space", HidReports.MOD_LEFT_CTRL | HidReports.MOD_LEFT_SHIFT,
                    HidUsage.KEY_SPACE);
        }
        u.divider(choices);
        u.row(choices, u.t(hold ? R.string.hold_off : R.string.disable_action), null,
                () -> save.accept(KeyboardDeckAction.disabled()));

        u.section(parent, R.string.voice_custom);
        LinearLayout custom = u.card(parent);
        u.inset(custom, 12, 12);
        preview = u.text("", 17, u.colors.accent, true);
        preview.setGravity(Gravity.CENTER);
        u.add(custom, preview, 0);
        toggles = u.group(true);
        u.add(custom, toggles, 12);
        mainKey = u.button("", false, this::chooseKey);
        LinearLayout actions = u.group(false);
        u.share(actions, mainKey, 0);
        submit = u.button(u.t(R.string.save), true,
                () -> save.accept(KeyboardDeckAction.keyboardShortcut(label(), mask, usage)));
        submit.setMinWidth(u.dp(86));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(SettingsUi.WRAP, SettingsUi.WRAP);
        params.setMarginStart(u.dp(8));
        actions.addView(submit, params);
        u.add(custom, actions, 12);
        refresh();
    }

    private void preset(String name, int modifier, int key) {
        if (choices.getChildCount() > 0) u.divider(choices);
        u.row(choices, u.strings.label(name), null,
                () -> save.accept(KeyboardDeckAction.keyboardShortcut(name, modifier, key)));
    }

    private void chooseKey() {
        String[] titles = names.toArray(new String[0]);
        titles[0] = u.t(R.string.voice_modifier_only);
        new AlertDialog.Builder(u.context, u.colors.dark()
                ? android.R.style.Theme_Material_Dialog_Alert
                : android.R.style.Theme_Material_Light_Dialog_Alert)
                .setTitle(u.t(R.string.voice_pick))
                .setSingleChoiceItems(titles, codes.indexOf(usage), (dialog, i) -> {
                    usage = codes.get(i);
                    dialog.dismiss();
                    refresh();
                })
                .setNegativeButton(u.t(R.string.cancel), null).show();
    }

    private String label() {
        if (mask == HidReports.MOD_LEFT_ALT && usage == 0) return ShortcutLabels.alt(windows, false);
        if (!windows && usage == 0) {
            if (mask == HidReports.MOD_RIGHT_GUI) return "Right Command";
            if (mask == (HidReports.MOD_RIGHT_GUI | HidReports.MOD_RIGHT_ALT)) {
                return "Right Command+Right Option";
            }
        }
        if (mask == (HidReports.MOD_LEFT_GUI | HidReports.MOD_LEFT_SHIFT)
                && usage == HidUsage.KEY_SPACE) return gui + "+Shift+Space";
        List<String> keys = new ArrayList<>();
        for (int i = 0; i < MASKS.length; i++) {
            if ((mask & MASKS[i]) != 0) keys.add(modifiers[i]);
        }
        if (usage != 0) keys.add(names.get(codes.indexOf(usage)));
        return String.join("+", keys);
    }

    private void refresh() {
        toggles.removeAllViews();
        LinearLayout row = u.group(false);
        u.add(toggles, row, 0);
        for (int i = 0; i < MASKS.length; ++i) {
            if (i == 4) {
                row = u.group(false);
                u.add(toggles, row, 6);
            }
            int bit = MASKS[i];
            boolean selected = (mask & bit) != 0;
            TextView toggle = u.button(u.strings.label(modifiers[i]), selected, () -> {
                mask ^= bit;
                refresh();
            });
            toggle.setSelected(selected);
            toggle.setTextSize(13);
            toggle.setAutoSizeTextTypeUniformWithConfiguration(10, 13, 1,
                    android.util.TypedValue.COMPLEX_UNIT_SP);
            toggle.setMaxLines(1);
            u.inset(toggle, 1, 3);
            u.share(row, toggle, i % 4 == 0 ? 0 : 4);
        }
        mainKey.setText((usage == 0 ? u.t(R.string.voice_modifier_only)
                : u.t(R.string.voice_key) + "  ·  " + names.get(codes.indexOf(usage))) + "  ›");
        boolean valid = (mask | usage) != 0;
        preview.setText(valid ? u.strings.label(label()) : u.t(R.string.voice_choose));
        u.enable(submit, valid);
    }
}
