package dev.viboard.app.ui.main;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;

import dev.viboard.app.theme.ThemeTokens;

public final class HoldLockIndicatorView extends MainDesignView {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ThemeTokens themeTokens;
    private boolean locked;

    public HoldLockIndicatorView(Context context, ThemeTokens themeTokens, RectF designRect) {
        super(context, designRect);
        this.themeTokens = themeTokens;
    }

    public void setLocked(boolean locked) {
        if (this.locked == locked) {
            return;
        }
        this.locked = locked;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int accent = themeTokens == null ? Color.rgb(255, 189, 74) : themeTokens.textAmber();
        if (!locked) {
            return;
        }
        float cx = getWidth() * 0.5f;
        float cy = getHeight() * 0.5f;
        float radius = Math.min(getWidth(), getHeight()) * 0.24f;
        paint.setShader(new RadialGradient(
                cx,
                cy,
                radius * 1.85f,
                Color.argb(210, Color.red(accent), Color.green(accent), Color.blue(accent)),
                Color.argb(0, Color.red(accent), Color.green(accent), Color.blue(accent)),
                Shader.TileMode.CLAMP));
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(cx, cy, radius * 1.85f, paint);
        paint.setShader(null);
        paint.setColor(accent);
        canvas.drawCircle(cx, cy, radius, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1f, radius * 0.18f));
        paint.setColor(Color.argb(170, 255, 245, 202));
        canvas.drawCircle(cx, cy, radius * 0.82f, paint);
        paint.setStyle(Paint.Style.FILL);
    }
}
