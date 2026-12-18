package dev.viboard.app.ui.main;

import android.app.Activity;
import android.app.AlertDialog;
import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;

import java.util.function.Consumer;

import dev.viboard.app.R;
import dev.viboard.app.hid.KeyboardSendQueue;
import dev.viboard.app.i18n.UiText;
import dev.viboard.app.input.DraftSendState;
import dev.viboard.app.input.DraftSession;
import dev.viboard.app.profile.SendSettings;
import dev.viboard.app.theme.ThemeTokens;

/** Owns the editor across home rebuilds. Never persist the draft or its destination. */
public final class DraftPanel {
    private static final String EXTRA_DRAFT_TEXT = "dev.viboard.app.EXTRA_DRAFT_TEXT";
    private final Activity context;
    private final KeyboardSendQueue queue;
    private final DraftSession<BluetoothDevice> session = new DraftSession<>();
    private final SendSettings sendSettings = SendSettings.defaults();
    private UiText words;
    private EditText draftInput;
    private TextView draftDiagnosticView;
    private ControlButtonView sendControlView;
    private AlertDialog confirmation;
    private boolean connected;
    private String hostName;

    public DraftPanel(Activity context, KeyboardSendQueue queue) {
        this.context = context;
        this.queue = queue;
    }

    public void attach(MainShellTouchLayout designShell, ThemeTokens themeTokens,
            ControlButtonView sendButton, DynamicTrackballOverlay overlay) {
        words = UiText.from(context);
        sendControlView = sendButton;
        String saved = draftInput == null ? "" : draftInput.getText().toString();
        boolean focused = draftInput != null && draftInput.hasFocus();
        draftInput = new EditText(context);
        draftInput.setGravity(Gravity.TOP);
        draftInput.setMinLines(5);
        draftInput.setSingleLine(false);
        draftInput.setTextColor(themeTokens.textPrimary());
        draftInput.setHintTextColor(themeTokens.draftHint());
        draftInput.setTextSize(19);
        draftInput.setHint(words.get(R.string.draft));
        MainReferenceHome.configureDraftInput(draftInput, themeTokens);
        draftInput.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | InputType.TYPE_TEXT_FLAG_AUTO_CORRECT);
        draftInput.setImeOptions(EditorInfo.IME_FLAG_NO_EXTRACT_UI | EditorInfo.IME_ACTION_NONE);
        draftInput.setBackgroundColor(Color.TRANSPARENT);
        draftInput.setPadding(0, 0, dp(44), dp(4));
        draftInput.setOnClickListener(v -> showDraftKeyboard());
        draftInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                showDraftKeyboard();
            }
        });
        // Restore before observing edits, so a skin change cannot transfer draft ownership.
        if (!saved.isEmpty()) {
            draftInput.setText(saved);
            draftInput.setSelection(saved.length());
        }
        draftInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                session.edited(s.length() == 0);
                render();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        designShell.addView(draftInput);

        draftDiagnosticView = new TextView(context);
        draftDiagnosticView.setTextColor(themeTokens.textAccent());
        draftDiagnosticView.setTextSize(11);
        draftDiagnosticView.setBackgroundColor(themeTokens.draftDiagnosticBackground());
        draftDiagnosticView.setPadding(dp(6), dp(4), dp(6), dp(4));
        designShell.addView(draftDiagnosticView);
        designShell.addView(DraftChromeView.clearButton(context, themeTokens, v -> clearDraftText()));

        designShell.addView(overlay);
        designShell.bindSpecialChildren(draftInput, draftDiagnosticView, overlay);
        render();
        if (focused) focusDraftInput();
    }

    public void connectionChanged(BluetoothDevice host, String label) {
        dismissConfirmation();
        session.connect(host);
        connected = host != null;
        hostName = label;
    }

    public void dismissConfirmation() {
        if (confirmation != null) confirmation.dismiss();
        confirmation = null;
    }

    public long revision() {
        return session.revision();
    }

    public void clearIfUnchanged(long sentRevision) {
        if (revision() == sentRevision) draftInput.setText("");
    }

    public boolean clearAfterSend() {
        return sendSettings.clearAfterSend();
    }

    public void requestSend(Consumer<DraftSendState> send) {
        DraftSendState state = currentDraftState();
        if (!ready(state) || queue.typing()) return;
        String warning = session.changedTarget()
                ? words.get(R.string.draft_new_host).replace("%1$s", hostName) : "";
        if (state.hasControlKeys()) {
            if (!warning.isEmpty()) warning += "\n\n";
            warning += words.get(R.string.draft_control_keys);
        }
        if (warning.isEmpty()) {
            send.accept(state);
            return;
        }
        long initial = revision();
        dismissConfirmation();
        confirmation = new AlertDialog.Builder(context)
                .setTitle(words.get(R.string.draft_confirm))
                .setMessage(warning)
                .setNegativeButton(words.get(R.string.cancel), null)
                .setPositiveButton(words.get(R.string.label_send), (dialog, which) -> {
                    if (dialog == confirmation && initial == revision() && connected && !queue.typing()
                            && !context.isFinishing() && !context.isDestroyed()) {
                        send.accept(state);
                    }
                }).create();
        confirmation.setOnDismissListener(dialog -> {
            if (confirmation == dialog) confirmation = null;
        });
        confirmation.show();
    }

    private boolean ready(DraftSendState state) {
        return connected && state.showSendButton() && state.canAttemptSend();
    }

    public void applyDraftTextFromIntent(Intent intent) {
        if (intent == null || draftInput == null) {
            return;
        }
        String text = intent.getStringExtra(EXTRA_DRAFT_TEXT);
        if (text == null) {
            CharSequence extraText = intent.getCharSequenceExtra(Intent.EXTRA_TEXT);
            if (extraText != null) {
                text = extraText.toString();
            }
        }
        if (text == null) {
            return;
        }
        dismissConfirmation();
        draftInput.setText(text);
        draftInput.setSelection(draftInput.getText().length());
    }

    public void focusDraftInput() {
        if (draftInput == null) {
            return;
        }
        DraftSendState state = currentDraftState();
        if (!state.showDraftInput()) {
            return;
        }
        draftInput.setVisibility(View.VISIBLE);
        draftInput.requestFocus();
        draftInput.setSelection(draftInput.getText().length());
        showDraftKeyboard();
    }

    private void showDraftKeyboard() {
        if (draftInput == null) {
            return;
        }
        draftInput.post(() -> {
            InputMethodManager inputMethodManager =
                    (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (inputMethodManager != null) {
                inputMethodManager.showSoftInput(draftInput, InputMethodManager.SHOW_IMPLICIT);
            }
        });
    }

    public void hideDraftKeyboard() {
        if (draftInput == null) {
            return;
        }
        InputMethodManager inputMethodManager =
                (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (inputMethodManager != null) {
            inputMethodManager.hideSoftInputFromWindow(draftInput.getWindowToken(), 0);
        }
    }

    private void clearDraftText() {
        if (draftInput == null) {
            return;
        }
        draftInput.setText("");
        focusDraftInput();
        draftInput.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
    }

    private DraftSendState currentDraftState() {
        return DraftSendState.from(draftInput.getText().toString(), sendSettings);
    }

    public void render() {
        if (draftDiagnosticView == null) return;
        DraftSendState state = currentDraftState();
        draftDiagnosticView.setText(words.get(R.string.non_ascii));
        draftDiagnosticView.setVisibility(state.nonAsciiDetected() ? View.VISIBLE : View.GONE);
        draftInput.setVisibility(state.showDraftInput() ? View.VISIBLE : View.GONE);
        if (!state.showDraftInput()) hideDraftKeyboard();
        boolean typing = queue.typing();
        sendControlView.setDegradedVisual(!connected);
        sendControlView.setTitleText(words.get(typing ? R.string.stop_sending : R.string.label_send));
        sendControlView.setVisibility(typing || state.showSendButton() ? View.VISIBLE : View.GONE);
        sendControlView.setEnabled(typing || ready(state));
    }

    private int dp(int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
