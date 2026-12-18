package dev.viboard.app.ui.main;

import android.content.Context;
import android.graphics.RectF;
import android.widget.EditText;

import dev.viboard.app.input.TrackballInterpreter;
import dev.viboard.app.theme.ThemeTokens;

public final class MainReferenceHome {
    private static final String HARDWARE_THEME_ID = "hardware_dark";
    private static final String WARM_THEME_ID = "warm_code";
    private static final String FRESH_THEME_ID = "fresh_light";

    public static ConnectionStatusView addDynamicReferenceChrome(Context context, ThemeTokens theme, MainShellLayout shell) {
        if (context == null || shell == null || !usesStitchLayout(theme)) {
            return null;
        }
        shell.addView(new TrackballView(context, theme));
        ConnectionStatusView status = new ConnectionStatusView(context, theme, statusClusterBounds(theme));
        shell.addView(status);
        return status;
    }

    public static HostToggleOverlayView addHostToggleOverlay(
            Context context,
            ThemeTokens theme,
            MainShellLayout shell) {
        if (context == null || shell == null || !usesReferenceHome(theme)) {
            return null;
        }
        HostToggleOverlayView overlay = new HostToggleOverlayView(context, theme, hostToggleOverlayBounds(theme));
        shell.addView(overlay);
        return overlay;
    }

    public static void addTimeBatteryChrome(Context context, ThemeTokens theme, MainShellLayout shell) {
        if (context == null || shell == null || !showsTimeBattery(theme)) {
            return;
        }
        shell.addView(new TimeBatteryView(context, theme, rectFor(MainShellGeometry.timeBattery())));
    }

    public static boolean showsTimeBattery(ThemeTokens theme) {
        return !usesReferenceHome(theme);
    }

    public static RectF statusClusterBounds(ThemeTokens theme) {
        if (usesStitchLayout(theme)) {
            return StitchHomeLayoutSpec.statusCluster();
        }
        return rectFromSlice(theme, ReferenceHomeSliceMap.SliceId.STATUS_CLUSTER, new RectF(26, 35, 298, 112));
    }

    public static RectF hostToggleBounds(ThemeTokens theme) {
        if (usesStitchLayout(theme)) {
            return StitchHomeLayoutSpec.hostToggle();
        }
        if (usesReferenceHome(theme)) {
            return new RectF(61, 38, 285, 105);
        }
        RectF status = statusClusterBounds(theme);
        return new RectF(
                status.left + status.width() * 0.28f,
                status.top + status.height() * 0.10f,
                status.left + status.width() * 0.86f,
                status.bottom - status.height() * 0.10f);
    }

    public static RectF hostToggleOverlayBounds(ThemeTokens theme) {
        return hostToggleBounds(theme);
    }

    public static void configureDraftInput(EditText draftInput, ThemeTokens theme) {
        if (draftInput != null && usesReferenceHome(theme)) {
            draftInput.setHint(dev.viboard.app.i18n.UiText.from(draftInput.getContext()).get(dev.viboard.app.R.string.draft));
            draftInput.setHintTextColor(DeckFinish.forTheme(theme).secondary);
            draftInput.setTextSize(16);
        }
    }

    public static RectF draftChromeBounds(ThemeTokens theme) {
        if (usesStitchLayout(theme)) {
            return StitchHomeLayoutSpec.draftPanel();
        }
        return rectFromSlice(theme, ReferenceHomeSliceMap.SliceId.DRAFT_PANEL, rectFor(MainShellGeometry.draftChrome()));
    }

    public static RectF draftFocusBounds(ThemeTokens theme) {
        if (usesStitchLayout(theme)) {
            return StitchHomeLayoutSpec.draftFocus();
        }
        return rectFromSlice(theme, ReferenceHomeSliceMap.SliceId.DRAFT_PANEL, new RectF(32, 343, 821, 666));
    }

    static RectF draftEditBounds(ThemeTokens theme) {
        if (usesStitchLayout(theme)) {
            return StitchHomeLayoutSpec.draftEdit();
        }
        if (usesReferenceHome(theme)) {
            return new RectF(71, 390, 756, 593);
        }
        return rectFor(MainShellGeometry.draftEdit());
    }

    static int commandPadIndexAt(ThemeTokens theme, float x, float y) {
        if (!usesReferenceHome(theme)) {
            return MainShellGeometry.commandPadIndexAt(x, y);
        }
        for (int i = 0; i < MainShellGeometry.commandPadCount(); i++) {
            if (commandPadBounds(theme, i).contains(x, y)) {
                return i;
            }
        }
        return -1;
    }

    static RectF commandPadBounds(ThemeTokens theme, int index) {
        if (usesStitchLayout(theme)) {
            return StitchHomeLayoutSpec.commandPad(index);
        }
        if (usesReferenceHome(theme)) {
            return rectFromSlice(theme, commandSliceId(index), rectFor(MainShellGeometry.commandPad(index)));
        }
        return rectFor(MainShellGeometry.commandPad(index));
    }

    public static RectF toolButtonBounds(ThemeTokens theme) {
        if (usesStitchLayout(theme)) {
            return StitchHomeLayoutSpec.toolButton();
        }
        return rectFromSlice(theme, ReferenceHomeSliceMap.SliceId.TOOL_BUTTON, new RectF(456, 38, 708, 108));
    }

    public static RectF settingsButtonBounds(ThemeTokens theme) {
        if (usesStitchLayout(theme)) {
            return StitchHomeLayoutSpec.settingsButton();
        }
        return rectFromSlice(theme, ReferenceHomeSliceMap.SliceId.SETTINGS_BUTTON, new RectF(730, 38, 815, 108));
    }

    public static RectF sendButtonBounds(ThemeTokens theme) {
        if (usesStitchLayout(theme)) {
            return StitchHomeLayoutSpec.sendButton();
        }
        return rectFromSlice(theme, ReferenceHomeSliceMap.SliceId.SEND_BUTTON, rectFor(MainShellGeometry.sendButton()));
    }

    static RectF sendHitBounds(ThemeTokens theme) {
        return sendButtonBounds(theme);
    }

    public static RectF trackballOverlayBounds(ThemeTokens theme) {
        if (usesStitchLayout(theme)) {
            return StitchHomeLayoutSpec.trackballBall();
        }
        if (usesReferenceHome(theme)) {
            return rectFromSlice(
                    theme,
                    ReferenceHomeSliceMap.SliceId.TRACKBALL_BALL,
                    rectFor(MainShellGeometry.trackballOverlay()));
        }
        return rectFor(MainShellGeometry.trackballOverlay());
    }

    public static RectF trackballAssemblyBounds(ThemeTokens theme) {
        if (usesStitchLayout(theme)) {
            return StitchHomeLayoutSpec.trackballAssembly();
        }
        return rectFromSlice(
                theme,
                ReferenceHomeSliceMap.SliceId.TRACKBALL_ASSEMBLY,
                new RectF(174, 728, 678, 1232));
    }

    public static RectF holdButtonBounds(ThemeTokens theme) {
        if (usesStitchLayout(theme)) {
            return StitchHomeLayoutSpec.holdButton();
        }
        return rectFromSlice(theme, ReferenceHomeSliceMap.SliceId.HOLD_BUTTON, rectFor(MainShellGeometry.holdButton()));
    }

    public static RectF holdLockIndicatorBounds(ThemeTokens theme) {
        if (usesStitchLayout(theme)) {
            return StitchHomeLayoutSpec.holdLockIndicator();
        }
        if (usesReferenceHome(theme)) {
            return new RectF(198, 1233, 218, 1263);
        }
        return new RectF(190, 1155, 210, 1185);
    }

    public static RectF modeButtonBounds(ThemeTokens theme) {
        if (usesStitchLayout(theme)) {
            return StitchHomeLayoutSpec.modeButton();
        }
        return rectFromSlice(theme, ReferenceHomeSliceMap.SliceId.MODE_BUTTON, rectFor(MainShellGeometry.modeButton()));
    }

    public static boolean usesBakedTrackballControls(ThemeTokens theme) {
        return false;
    }

    public static TrackballInterpreter trackballInterpreter(ThemeTokens theme) {
        if (usesStitchLayout(theme)) {
            RectF ball = trackballOverlayBounds(theme);
            return new TrackballInterpreter(
                    (ball.left + ball.right) / 2f,
                    (ball.top + ball.bottom) / 2f,
                    Math.max(ball.width(), ball.height()) / 2f,
                    TrackballInterpreter.DEFAULT_MOVE_SCALE,
                    TrackballInterpreter.RIGHT_CLICK_HOLD_MS);
        }
        if (usesReferenceHome(theme)) {
            ReferenceHomeSliceMap.SliceSpec ball =
                    ReferenceHomeSliceMap.sliceFor(theme.id(), ReferenceHomeSliceMap.SliceId.TRACKBALL_BALL);
            return new TrackballInterpreter(
                    (ball.left() + ball.right()) / 2f,
                    (ball.top() + ball.bottom()) / 2f,
                    Math.max(ball.width(), ball.height()) / 2f,
                    TrackballInterpreter.DEFAULT_MOVE_SCALE,
                    TrackballInterpreter.RIGHT_CLICK_HOLD_MS);
        }
        float centerY = MainShellGeometry.TRACKBALL_CENTER_Y;
        return new TrackballInterpreter(
                MainShellGeometry.TRACKBALL_CENTER_X,
                centerY,
                MainShellGeometry.TRACKBALL_RADIUS,
                TrackballInterpreter.DEFAULT_MOVE_SCALE,
                TrackballInterpreter.RIGHT_CLICK_HOLD_MS);
    }

    static boolean usesWarmReference(ThemeTokens theme) {
        return theme != null && WARM_THEME_ID.equals(theme.id());
    }

    static boolean usesFreshReference(ThemeTokens theme) {
        return theme != null && FRESH_THEME_ID.equals(theme.id());
    }

    static boolean usesHardwareReference(ThemeTokens theme) {
        return theme != null && HARDWARE_THEME_ID.equals(theme.id());
    }

    static boolean usesReferenceHome(ThemeTokens theme) {
        return usesHardwareReference(theme) || usesWarmReference(theme) || usesFreshReference(theme);
    }

    static boolean usesStitchLayout(ThemeTokens theme) {
        return usesReferenceHome(theme);
    }

    private static RectF rectFromSlice(
            ThemeTokens theme,
            ReferenceHomeSliceMap.SliceId sliceId,
            RectF fallback) {
        if (theme == null || !ReferenceHomeSliceMap.isReferenceSliceTheme(theme.id())) {
            return fallback;
        }
        ReferenceHomeSliceMap.SliceSpec slice = ReferenceHomeSliceMap.sliceFor(theme.id(), sliceId);
        return new RectF(slice.left(), slice.top(), slice.right(), slice.bottom());
    }

    private static RectF rectFor(MainShellGeometry.Bounds bounds) {
        return new RectF(bounds.left(), bounds.top(), bounds.right(), bounds.bottom());
    }

    private static ReferenceHomeSliceMap.SliceId commandSliceId(int index) {
        switch (index) {
            case 0:
                return ReferenceHomeSliceMap.SliceId.COMMAND_0;
            case 1:
                return ReferenceHomeSliceMap.SliceId.COMMAND_1;
            case 2:
                return ReferenceHomeSliceMap.SliceId.COMMAND_2;
            case 3:
                return ReferenceHomeSliceMap.SliceId.COMMAND_3;
            default:
                throw new IllegalArgumentException("Unknown command pad index: " + index);
        }
    }

    private MainReferenceHome() {
    }
}
