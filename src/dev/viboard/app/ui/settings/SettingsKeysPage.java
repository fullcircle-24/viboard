package dev.viboard.app.ui.settings;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.function.IntConsumer;

import dev.viboard.app.R;
import dev.viboard.app.settings.SideKeyStore;
import dev.viboard.app.profile.ShortcutLabels;
import dev.viboard.app.profile.SideKey;
import dev.viboard.app.ReleaseFeatureFlags;
import dev.viboard.app.profile.CommandPadCommand;
import dev.viboard.app.profile.CommandPadLayer;
import dev.viboard.app.profile.CommandPadMatrix;
import dev.viboard.app.profile.CommandPadProfileSet;
import dev.viboard.app.profile.DefaultCommandProfiles;
import dev.viboard.app.profile.HostProfileDefaults;
import dev.viboard.app.profile.KeyboardDeckDefaults;
import dev.viboard.app.profile.KeyboardDeckAction;
import dev.viboard.app.profile.KeyboardDeckActionKind;
import dev.viboard.app.profile.KeyboardDeckProfile;
import dev.viboard.app.profile.KeyboardDeckSlot;
import dev.viboard.app.profile.KeyboardDeckStore;
import dev.viboard.app.profile.ToolProfileDefaults;
import dev.viboard.app.profile.ToolProfileSet;
import dev.viboard.app.ui.main.KeyboardDeckLayout;

final class SettingsKeysPage {
    private final SettingsShellView.Listener listener;
    private final IntConsumer open;
    private final KeyboardDeckStore store;
    private final boolean windows;
    private final SideKeyStore sideKey;
    private String holdKey;
    private String holdCaption;
    private KeyboardDeckSlot voiceSlot = KeyboardDeckSlot.NORMAL;
    ToolProfileSet tools = ToolProfileDefaults.profileSet();
    CommandPadProfileSet commands = CommandPadProfileSet.defaults();
    KeyboardDeckProfile deck;
    private CommandPadsScreenState pads = CommandPadsScreenState.initial();
    private KeyboardDeckSlot slot = KeyboardDeckSlot.NORMAL;
    private SettingsUi u;

    SettingsKeysPage(Context context, String hostProfile,
            SettingsShellView.Listener listener, IntConsumer open) {
        this.listener = listener;
        this.open = open;
        windows = HostProfileDefaults.WINDOWS_ID.equals(hostProfile);
        store = new KeyboardDeckStore(context, hostProfile);
        sideKey = new SideKeyStore(context, windows);
        deck = store.load();
    }

    void editMic() {
        voiceSlot = deck.hasHold(KeyboardDeckDefaults.KEY_MIC) ? KeyboardDeckSlot.HOLD : KeyboardDeckSlot.NORMAL;
        open.accept(R.string.voice_shortcut);
    }

    void draw(SettingsUi ui, LinearLayout parent, int page) {
        u = ui;
        if (page == R.string.voice_shortcut || page == R.string.hold_shortcut) {
            boolean fromDeck = page == R.string.hold_shortcut;
            String key = fromDeck ? holdKey : KeyboardDeckDefaults.KEY_MIC;
            KeyboardDeckSlot layer = fromDeck ? KeyboardDeckSlot.HOLD : voiceSlot;
            String caption = fromDeck ? holdCaption : voiceLabel(layer);
            KeyboardDeckAction current = deck.actionFor(key, layer);
            new VoiceShortcutEditor(u, windows, caption, current, describe(current, layer),
                    layer == KeyboardDeckSlot.HOLD, action -> {
                        if (save(key, layer, action)) open.accept(fromDeck ? R.string.edit_deck : 0);
                    }).draw(parent);
        } else if (page == R.string.edit_commands) {
            commands(parent);
        } else if (page == R.string.edit_deck) {
            shortcuts(parent);
        } else {
            u.section(parent, R.string.voice_shortcut).append(windows ? "  ·  Win" : "  ·  Mac");
            LinearLayout mic = u.card(parent);
            for (KeyboardDeckSlot layer : new KeyboardDeckSlot[]{KeyboardDeckSlot.NORMAL,
                    KeyboardDeckSlot.HOLD, KeyboardDeckSlot.LONG_PRESS, KeyboardDeckSlot.FN}) {
                if (mic.getChildCount() > 0) u.divider(mic);
                bindingRow(mic, voiceLabel(layer), KeyboardDeckDefaults.KEY_MIC, layer,
                        () -> {
                            voiceSlot = layer;
                            open.accept(R.string.voice_shortcut);
                        });
            }
            u.note(parent, deck.hasHold(KeyboardDeckDefaults.KEY_MIC)
                    ? R.string.hold_active : R.string.voice_hint);
            new SideKeyEditor(sideKey, windows, () -> deck).draw(u, parent);
            u.section(parent, R.string.shortcuts);
            LinearLayout rows = u.card(parent);
            if (ReleaseFeatureFlags.SHOW_COMMAND_PAD_SETTINGS) {
                u.row(rows, u.t(R.string.edit_commands), u.t(R.string.command_description),
                        () -> open.accept(R.string.edit_commands));
                u.divider(rows);
            }
            u.row(rows, u.t(R.string.edit_deck), u.t(R.string.deck_description),
                    () -> open.accept(R.string.edit_deck));
            u.section(parent, R.string.computer);
            u.note(parent, R.string.computer_hint);
        }
    }

    private void commands(LinearLayout parent) {
        String[] ids = DefaultCommandProfiles.toolIds();
        LinearLayout toolsBar = u.group(false);
        for (String id : ids) {
            TextView option = u.button(tools.profileForId(id).shortName(),
                    pads.toolProfileId().equals(id), () -> {
                        pads = pads.withTool(id);
                        open.accept(R.string.edit_commands);
                    });
            option.setTextSize(13);
            u.inset(option, 2, 4);
            u.share(toolsBar, option, toolsBar.getChildCount() == 0 ? 0 : 4);
        }
        u.add(parent, toolsBar, 9);
        u.add(parent, u.segments(new String[]{u.t(R.string.tap), "FN"}, pads.layer().ordinal(),
                i -> {
                    pads = pads.withLayer(CommandPadLayer.values()[i]);
                    open.accept(R.string.edit_commands);
                }), 12);
        u.section(parent, R.string.commands);
        LinearLayout list = u.card(parent);
        for (int i = 0; i < CommandPadMatrix.PAD_COUNT; i++) {
            int index = i;
            CommandPadCommand command = pads.withSelectedIndex(i).selectedCommand(commands);
            if (i > 0) u.divider(list);
            u.row(list, u.strings.label(command.label()), command.actionText(), () -> edit(index));
        }
        u.add(parent, u.button(u.t(R.string.restore), false, () -> {
            AlertDialog dialog = dialog().setMessage(u.t(R.string.restore_commands))
                    .setPositiveButton(u.t(R.string.restore), (d, which) -> {
                        commands = commands.restoreDefaults(pads.toolProfileId());
                        changed();
                    }).show();
            expand(dialog);
        }), 16);
    }

    private AlertDialog.Builder dialog() {
        return new AlertDialog.Builder(u.context, u.colors.dark()
                ? android.R.style.Theme_Material_Dialog_Alert
                : android.R.style.Theme_Material_Light_Dialog_Alert)
                .setNegativeButton(u.t(R.string.cancel), null);
    }

    private void expand(AlertDialog dialog) {
        for (int id : new int[]{AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE}) {
            TextView button = dialog.getButton(id);
            button.setMinWidth(u.dp(82));
            button.setMinHeight(u.dp(50));
            button.setTextColor(u.colors.accent);
            button.setAllCaps(false);
        }
    }

    private void edit(int index) {
        pads = pads.withSelectedIndex(index);
        CommandPadCommand current = pads.selectedCommand(commands);
        AlertDialog.Builder builder = dialog();
        EditText input = new EditText(builder.getContext());
        input.setSingleLine(true);
        input.setMinHeight(u.dp(54));
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setText(current.actionText());
        input.setSelection(input.length());
        LinearLayout frame = u.group(true);
        u.inset(frame, 18, 6);
        u.add(frame, input, 0);
        AlertDialog dialog = builder.setTitle(u.t(R.string.edit_command))
                .setMessage(u.t(R.string.ascii_only)).setView(frame)
                .setPositiveButton(u.t(R.string.save), null).create();
        dialog.setOnShowListener(d -> {
            expand(dialog);
            input.requestFocus();
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String value = input.getText().toString().trim();
                if (value.isEmpty() || !value.matches("[ -~]+")) {
                    input.setError(u.t(value.isEmpty() ? R.string.empty_command : R.string.ascii_only));
                    return;
                }
                commands = commands.withCommand(pads.toolProfileId(), pads.layer(), index,
                        pads.editedCommand(commands, value));
                dialog.dismiss();
                changed();
            });
        });
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        dialog.show();
    }

    private void changed() {
        listener.onSettingsCommandPadsChanged(commands);
        open.accept(R.string.edit_commands);
    }

    private void shortcuts(LinearLayout parent) {
        u.add(parent, u.segments(new String[]{u.t(R.string.tap), "FN", u.t(R.string.long_press),
                        u.t(R.string.label_hold)},
                slot.ordinal(), i -> {
                    slot = KeyboardDeckSlot.values()[i];
                    open.accept(R.string.edit_deck);
                }), 8);
        u.note(parent, slot == KeyboardDeckSlot.HOLD ? R.string.hold_hint : R.string.key_config);
        LinearLayout list = u.card(parent);
        for (KeyboardDeckLayout.Entry entry : KeyboardDeckLayout.entries()) {
            if (entry.key() == KeyboardDeckLayout.Key.FN) continue;
            String id = entry.key().name();
            if (list.getChildCount() > 0) u.divider(list);
            String name = keyCaption(id, entry.label());
            bindingRow(list, name, id, slot, () -> {
                if (slot == KeyboardDeckSlot.HOLD) {
                    holdKey = id;
                    holdCaption = name;
                    open.accept(R.string.hold_shortcut);
                } else {
                    chooseAction(id, () -> open.accept(R.string.edit_deck));
                }
            });
        }
    }

    private String voiceLabel(KeyboardDeckSlot layer) {
        String mic = u.strings.label("Mic");
        if (layer == KeyboardDeckSlot.FN) return "FN + " + mic;
        if (layer == KeyboardDeckSlot.HOLD) return u.t(R.string.hold_to_talk);
        if (layer == KeyboardDeckSlot.LONG_PRESS) return u.t(R.string.voice_long_once);
        return mic + " · " + u.t(R.string.tap);
    }

    private void bindingRow(LinearLayout list, String label, String id, KeyboardDeckSlot layer,
            Runnable click) {
        boolean paused = deck.hasHold(id)
                && (layer == KeyboardDeckSlot.NORMAL || layer == KeyboardDeckSlot.LONG_PRESS);
        String hint = paused ? u.t(R.string.hold_paused) : null;
        if (layer == KeyboardDeckSlot.HOLD && id.equals(KeyboardDeckDefaults.KEY_MIC)) {
            hint = u.t(R.string.hold_until_release);
        }
        LinearLayout row = u.row(list, label, hint, click);
        TextView value = u.text(describe(deck.actionFor(id, layer), layer), 14,
                paused ? u.colors.secondary : u.colors.accent, true);
        value.setMaxWidth((int) (u.context.getResources().getDisplayMetrics().widthPixels * .45));
        row.addView(value, row.getChildCount() - 1);
    }

    private boolean save(String id, KeyboardDeckSlot layer, KeyboardDeckAction action) {
        if (KeyboardDeckDefaults.KEY_MIC.equals(id)
                && (layer == KeyboardDeckSlot.NORMAL || layer == KeyboardDeckSlot.HOLD)) {
            SideKey current = sideKey.load(deck);
            if (!current.middle && current.input.matches(action)) {
                android.widget.Toast.makeText(u.context, u.t(R.string.side_conflict),
                        android.widget.Toast.LENGTH_SHORT).show();
                return false;
            }
        }
        KeyboardDeckProfile next = deck.withAction(id, layer, action);
        if (store.save(next)) {
            deck = next;
            return true;
        }
        android.widget.Toast.makeText(u.context, u.t(R.string.voice_error),
                android.widget.Toast.LENGTH_SHORT).show();
        return false;
    }

    private String keyCaption(String id, String label) {
        switch (id) {
            case "UP": return "↑";
            case "DOWN": return "↓";
            case "LEFT": return "←";
            case "RIGHT": return "→";
            case "MIC": return u.strings.label("Mic");
            default: return u.strings.label(label);
        }
    }

    private String describe(KeyboardDeckAction a, KeyboardDeckSlot layer) {
        if (a.kind() == KeyboardDeckActionKind.TEXT_COMMAND) return a.text();
        if (a.kind() == KeyboardDeckActionKind.DISABLED) {
            return u.t(layer == KeyboardDeckSlot.HOLD ? R.string.off : R.string.disabled);
        }
        return u.strings.label(ShortcutLabels.forHost(a, windows));
    }

    private void chooseAction(String id, Runnable done) {
        Dialog dialog = new Dialog(u.context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout sheet = u.group(true);
        u.inset(sheet, 16, 16);
        sheet.setBackground(u.surface(u.colors.bodyTop, 20, 0));
        u.add(sheet, u.text(u.t(R.string.select_action), 20, u.colors.ink, true), 0);
        ScrollView scroll = new ScrollView(u.context);
        LinearLayout list = u.group(true);
        scroll.addView(list);
        ActionPickerCategory category = ActionPickerCategory.forKind(deck.actionFor(id, slot).kind());
        ActionPickerCategory[] categories = { ActionPickerCategory.SHORTCUT,
                ActionPickerCategory.TEXT, ActionPickerCategory.DISABLED };
        int active = category == categories[0] ? 0 : category == categories[1] ? 1 : 2;
        IntConsumer show = index -> {
            list.removeAllViews();
            ActionPickerCategory selected = categories[index];
            for (ActionPickerOption option : ActionPickerSheetOptions.optionsFor(selected, windows)) {
                String label = selected == ActionPickerCategory.DISABLED
                        ? u.t(R.string.disable_action) : u.strings.label(option.label());
                String detail = selected == ActionPickerCategory.TEXT ? u.t(R.string.send_enter) : null;
                u.row(list, label, detail, () -> {
                    if (!save(id, slot, option.action())) return;
                    dialog.dismiss();
                    done.run();
                });
                u.divider(list);
            }
            scroll.scrollTo(0, 0);
        };
        u.add(sheet, u.segments(new String[]{u.t(R.string.shortcut_action),
                u.t(R.string.text_action),u.t(R.string.disabled)}, active, show), 13);
        sheet.addView(scroll, new LinearLayout.LayoutParams(SettingsUi.FILL, 0, 1));
        u.add(sheet, u.button(u.t(R.string.cancel), false, dialog::dismiss), 9);
        show.accept(active);
        dialog.setContentView(sheet);
        Window window = dialog.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.setGravity(Gravity.BOTTOM);
        dialog.show();
        window.setLayout(SettingsUi.FILL, Math.round(u.context.getResources()
                .getDisplayMetrics().heightPixels * .76f));
    }
}
