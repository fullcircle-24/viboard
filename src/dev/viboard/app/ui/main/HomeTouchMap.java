package dev.viboard.app.ui.main;

import android.graphics.RectF;

import dev.viboard.app.ReleaseFeatureFlags;
import dev.viboard.app.theme.ThemeTokens;

final class HomeTouchMap {
    static final int NO_TAP = -1;
    private static final int SETTINGS = -2;
    private static final int SEND = -3;
    private static final int TOOL = -4;
    private static final int HOST_MAC = -5;
    private static final int HOST_WIN = -6;

    static int tapAt(ThemeTokens themeTokens, float x, float y) {
        RectF host = StitchHomeLayoutSpec.hostToggle();
        if (host.contains(x, y)) {
            return x < host.centerX() ? HOST_MAC : HOST_WIN;
        }
        if (ReleaseFeatureFlags.SHOW_TOOL_SWITCHER && StitchHomeLayoutSpec.toolButton().contains(x, y)) {
            return TOOL;
        }
        if (StitchHomeLayoutSpec.settingsButton().contains(x, y)) {
            return SETTINGS;
        }
        if (StitchHomeLayoutSpec.sendButton().contains(x, y)) {
            return SEND;
        }
        return MainReferenceHome.commandPadIndexAt(themeTokens, x, y);
    }

    static boolean local(int target) {
        return target == SETTINGS || target == TOOL || target == HOST_MAC || target == HOST_WIN;
    }

    static void handleTap(int target, MainShellTouchLayout.Delegate delegate) {
        switch (target) {
            case HOST_MAC:
            case HOST_WIN:
                delegate.onHostToggle(target == HOST_WIN);
                break;
            case TOOL:
                delegate.onToolTap();
                break;
            case SETTINGS:
                delegate.onSettingsTap();
                break;
            case SEND:
                delegate.onSendTap();
                break;
            default:
                if (target >= 0) {
                    delegate.onCommandPad(target);
                }
        }
    }

    static boolean isTrackballEdgeZone(float x, float y, float scaleX, float scaleY) {
        RectF assembly = StitchHomeLayoutSpec.trackballAssembly();
        if (y < assembly.top || y >= assembly.bottom
                || StitchHomeLayoutSpec.holdButton().contains(x, y)
                || StitchHomeLayoutSpec.modeButton().contains(x, y)) {
            return false;
        }
        float scale = Math.min(scaleX, scaleY) / scaleX;
        return Math.abs(x - assembly.centerX()) > (StitchHomeLayoutSpec.BALL_DIAMETER * .5f + 8) * scale;
    }

    private HomeTouchMap() {
    }
}
