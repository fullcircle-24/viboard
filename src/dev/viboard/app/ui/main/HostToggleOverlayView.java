package dev.viboard.app.ui.main;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;

import dev.viboard.app.theme.ThemeTokens;

public final class HostToggleOverlayView extends MainDesignView {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final DeckFinish finish;
    private boolean windowsHost;
    private boolean pressedWindows;

    void pressSide(boolean windows) {
        pressedWindows = windows;
    }

    public HostToggleOverlayView(Context context, ThemeTokens theme, RectF designRect) {
        super(context, designRect);
        finish = DeckFinish.forTheme(theme);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        setHostMode(false);
    }

    public void setHostMode(boolean windowsHost) {
        this.windowsHost = windowsHost;
        setContentDescription(windowsHost ? "Windows shortcuts" : "Mac shortcuts");
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float h = getHeight();
        float w = getWidth() * .5f;
        float r = h * .22f;
        paint.setColor(DeckFinish.alpha(finish.secondary, 39));
        canvas.drawRoundRect(0, h * .06f, getWidth(), h * .94f, r, r, paint);
        float left = windowsHost ? w : 0;
        paint.setColor(finish.faceTop);
        canvas.drawRoundRect(left + h * .055f, h * .115f, left + w - h * .055f, h * .885f,
                r * .83f, r * .83f, paint);
        if (isPressed()) {
            float start = pressedWindows ? w : 0;
            paint.setColor(DeckFinish.alpha(finish.accent, 63));
            canvas.drawRoundRect(start, h * .08f, start + w, h * .92f, r, r, paint);
        }
        paint.setTextSize(Math.min(h * .30f, w * .27f));
        float baseline = (h - paint.ascent() - paint.descent()) * .5f;
        paint.setColor(windowsHost ? finish.secondary : finish.accent);
        canvas.drawText("Mac", w * .5f, baseline, paint);
        paint.setColor(windowsHost ? finish.accent : finish.secondary);
        canvas.drawText("Win", w * 1.5f, baseline, paint);
    }
}
