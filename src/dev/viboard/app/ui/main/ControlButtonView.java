package dev.viboard.app.ui.main;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.view.View;

import dev.viboard.app.theme.ThemeTokens;

public class ControlButtonView extends View implements DesignPositioned {
    public static final int ICON_NONE = 0;
    public static final int ICON_PLAN = 1;
    public static final int ICON_REVIEW = 2;
    public static final int ICON_COMPACT = 3;
    public static final int ICON_STATUS = 4;
    public static final int ICON_REFRESH = 5;
    public static final int ICON_GEAR = 6;
    public static final int ICON_HOLD = 7;
    public static final int ICON_MODE = 8;
    public static final int ICON_SEND = 9;
    public static final int ICON_COPY = 10;
    public static final int ICON_PASTE = 11;
    public static final int ICON_DELETE = 12;
    public static final int ICON_FN = 13;
    public static final int ICON_ENTER = 14;
    public static final int ICON_UP = 15;
    public static final int ICON_TAB = 16;
    public static final int ICON_LEFT = 17;
    public static final int ICON_DOWN = 18;
    public static final int ICON_RIGHT = 19;
    public static final int ICON_IME = 20;
    public static final int ICON_MIC = 21;

    private final dev.viboard.app.i18n.UiText words;
    private final RectF designRect;
    public static final int ICON_LOCK = 22;
    public static final int ICON_MIDDLE = 23;
    private int iconKind;
    private final boolean sendStyle;
    private final ControlButtonPainter painter;
    private String title;
    private String subtitle;
    private boolean commandStyle;
    private boolean selectedVisual;
    private boolean degradedVisual;

    public ControlButtonView(
            Context context,
            ThemeTokens themeTokens,
            RectF designRect,
            String title,
            String subtitle,
            int iconKind) {
        this(context, themeTokens, designRect, title, subtitle, iconKind, false);
    }

    public ControlButtonView(
            Context context,
            ThemeTokens themeTokens,
            RectF designRect,
            String title,
            String subtitle,
            int iconKind,
            boolean sendStyle) {
        super(context);
        this.words = dev.viboard.app.i18n.UiText.from(context);
        this.designRect = new RectF(designRect);
        this.title = words.label(title);
        this.subtitle = words.label(subtitle);
        this.iconKind = iconKind;
        this.sendStyle = sendStyle;
        this.painter = new ControlButtonPainter(themeTokens);
        setWillNotDraw(false);
    }

    @Override
    public RectF designRect() {
        return designRect;
    }

    public void setIconKind(int kind) {
        iconKind = kind;
        invalidate();
    }

    public void setTitleText(String title) {
        this.title = words.label(title);
        invalidate();
    }

    public void setSubtitleText(String subtitle) {
        this.subtitle = words.label(subtitle);
        invalidate();
    }

    public void setSelectedVisual(boolean selectedVisual) {
        this.selectedVisual = selectedVisual;
        invalidate();
    }

    public void setDegradedVisual(boolean degradedVisual) {
        if (this.degradedVisual == degradedVisual) {
            return;
        }
        this.degradedVisual = degradedVisual;
        invalidate();
    }

    public void setCommandStyle(boolean commandStyle) {
        this.commandStyle = commandStyle;
        invalidate();
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        invalidate();
    }

    @Override
    public void setPressed(boolean pressed) {
        super.setPressed(pressed);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        painter.draw(
                canvas,
                getWidth(),
                getHeight(),
                isPressed(),
                isEnabled(),
                commandStyle,
                sendStyle,
                selectedVisual,
                degradedVisual,
                title,
                subtitle,
                iconKind);
    }
}
