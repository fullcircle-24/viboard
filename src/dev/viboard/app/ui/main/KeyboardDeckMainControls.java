package dev.viboard.app.ui.main;

import android.content.Context;
import android.view.View;

import dev.viboard.app.profile.ShortcutLabels;
import dev.viboard.app.profile.HostProfileDefaults;
import dev.viboard.app.profile.KeyboardDeckProfile;
import dev.viboard.app.profile.KeyboardDeckSlot;
import dev.viboard.app.theme.ThemeTokens;

public final class KeyboardDeckMainControls {
    public static ControlButtonView addControls(
            Context context,
            ThemeTokens theme,
            MainShellLayout shell,
            String hostProfileId,
            KeyboardDeckProfile profile) {
        ControlButtonView fnControl = null;
        boolean windowsHost = HostProfileDefaults.WINDOWS_ID.equals(hostProfileId);
        for (KeyboardDeckLayout.Entry entry : KeyboardDeckLayout.entries()) {
            ControlButtonView view = new ControlButtonView(
                    context,
                    theme,
                    KeyboardDeckReferenceBounds.bounds(theme, entry),
                    displayLabel(entry, windowsHost, profile),
                    displayFnLabel(entry, windowsHost, profile),
                    KeyboardDeckIcons.iconFor(entry.key()));
            view.setTag(entry);
            if (entry.key() == KeyboardDeckLayout.Key.FN) {
                fnControl = view;
            }
            shell.addView(view);
        }
        return fnControl;
    }

    public static void renderLayer(
            MainShellLayout shell,
            String hostProfileId,
            KeyboardDeckProfile profile,
            boolean fnActive) {
        if (shell == null) {
            return;
        }
        boolean windowsHost = HostProfileDefaults.WINDOWS_ID.equals(hostProfileId);
        for (int i = 0; i < shell.getChildCount(); i++) {
            View child = shell.getChildAt(i);
            if (!(child instanceof ControlButtonView)) {
                continue;
            }
            Object tag = child.getTag();
            if (!(tag instanceof KeyboardDeckLayout.Entry)) {
                continue;
            }
            KeyboardDeckLayout.Entry entry = (KeyboardDeckLayout.Entry) tag;
            ControlButtonView keyView = (ControlButtonView) child;
            String normal = displayLabel(entry, windowsHost, profile);
            String alternate = displayFnLabel(entry, windowsHost, profile);
            boolean swap = fnActive && !alternate.isEmpty();
            keyView.setTitleText(swap ? alternate : normal);
            keyView.setSubtitleText(swap ? normal : alternate);
        }
    }

    private static String displayLabel(
            KeyboardDeckLayout.Entry entry, boolean windowsHost, KeyboardDeckProfile profile) {
        if (profile.hasHold(entry.key().name())) {
            if (entry.key() == KeyboardDeckLayout.Key.MIC) return "Hold to talk";
            return ShortcutLabels.forHost(profile.actionFor(entry.key().name(), KeyboardDeckSlot.HOLD), windowsHost);
        }
        switch (entry.key()) {
            case SPACE:
                return ShortcutLabels.forHost(profile.actionFor(entry.key().name(), KeyboardDeckSlot.NORMAL), windowsHost);
            case UP:
            case LEFT:
            case DOWN:
            case RIGHT:
                return "";
            case MIC:
                return "Dictate";
            case CMD:
                return windowsHost ? "Win" : "Cmd";
            case CAPS:
                return "Caps Lock";
            default:
                return entry.label();
        }
    }

    static String displayFnLabel(
            KeyboardDeckLayout.Entry entry, boolean windowsHost, KeyboardDeckProfile profile) {
        if (entry.key() == KeyboardDeckLayout.Key.FN) {
            return "";
        }
        if (entry.key() == KeyboardDeckLayout.Key.SPACE || profile.hasHold(entry.key().name())) {
            return ShortcutLabels.forHost(profile.actionFor(entry.key().name(), KeyboardDeckSlot.FN), windowsHost);
        }
        if (entry.key() == KeyboardDeckLayout.Key.CMD) {
            return windowsHost ? "Cmd" : "Win";
        }
        if (entry.key() == KeyboardDeckLayout.Key.ENTER && windowsHost) {
            return "Ctrl Enter";
        }
        if (entry.key() == KeyboardDeckLayout.Key.MIC) {
            return "";
        }
        return entry.fnLabel();
    }

    private KeyboardDeckMainControls() {
    }
}
