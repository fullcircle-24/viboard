package dev.viboard.app.ui.main;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.SystemClock;

import dev.viboard.app.theme.ThemeTokens;

/** Two engraved scales. The existing home touch map owns all input and HID output. */
final class EdgeScrollView extends MainDesignView {
    private static final int HALF_TICKS = 8;
    private static final int PERIOD = 4;
    private static final long SETTLE_MS = 190;
    private final DeckFinish finish;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float left = StitchHomeLayoutSpec.holdButton().centerX();
    private final float right = StitchHomeLayoutSpec.modeButton().centerX();
    private float startY;
    private float offset;
    private boolean onLeft;
    private boolean touching;
    private boolean locked;

    void setLocked(boolean value) {
        locked = value;
        invalidate();
    }
    private long releasedAt;

    EdgeScrollView(Context context, ThemeTokens theme) {
        super(context, scrollBounds());
        finish = DeckFinish.forTheme(theme);
        paint.setStrokeCap(Paint.Cap.ROUND);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    private static RectF scrollBounds() {
        RectF assembly = StitchHomeLayoutSpec.trackballAssembly();
        return new RectF(0, assembly.top + 8, MainShellGeometry.DESIGN_WIDTH,
                StitchHomeLayoutSpec.holdButton().top - 6);
    }

    void start(float x, float y) {
        onLeft = x < designRect().centerX();
        startY = y;
        offset = 0;
        touching = true;
        invalidate();
    }

    void move(float y) {
        if (!touching) return;
        // Use raw finger travel even when a slow swipe hasn't produced a wheel step yet.
        float pitch = designRect().height() / (HALF_TICKS * 2);
        offset = (float) Math.IEEEremainder((y - startY) / pitch, PERIOD);
        invalidate();
    }

    void end() {
        if (!touching) return;
        touching = false;
        releasedAt = SystemClock.uptimeMillis();
        invalidate();
    }

    @Override
    protected void onDetachedFromWindow() {
        touching = false;
        releasedAt = 0;
        offset = 0;
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float strength = touching ? 1f : Math.max(0f,
                1f - (SystemClock.uptimeMillis() - releasedAt) / (float) SETTLE_MS);
        if (!touching && strength > 0f) postInvalidateOnAnimation();
        float sx = getWidth() / designRect().width();
        float unit = Math.min(sx, getHeight() / designRect().height());
        drawScale(canvas, left * sx, unit, onLeft ? strength : 0);
        drawScale(canvas, right * sx, unit, onLeft ? 0 : strength);
    }

    private void drawSigns(Canvas canvas, float x, float unit) {
        float h = getHeight(), mid = h * .5f, r = 11f * unit;
        paint.setStrokeWidth(3.3f * unit);
        paint.setColor(finish.accent);
        canvas.drawLine(x - r, h * .075f, x + r, h * .075f, paint);
        canvas.drawLine(x, h * .075f - r, x, h * .075f + r, paint);
        canvas.drawLine(x - r, h * .925f, x + r, h * .925f, paint);
        float d = x < getWidth() * .5f ? r * 1.9f : -r * 1.9f;
        canvas.drawLine(x - d, mid, x + d, mid, paint);
        canvas.drawLine(x + d, mid, x + d * .47f, mid - r, paint);
        canvas.drawLine(x + d, mid, x + d * .47f, mid + r, paint);
    }

    private void drawScale(Canvas canvas, float x, float unit, float strength) {
        float half = getHeight() * .5f;
        int ink = DeckFinish.mix(finish.secondary, finish.accent, locked ? .84f : strength);
        if (locked) drawSigns(canvas, x, unit);
        float phase = offset * strength * strength;
        for (int i = -HALF_TICKS - PERIOD / 2; i <= HALF_TICKS + PERIOD / 2; i++) {
            float pos = (i + phase) / HALF_TICKS;
            if (Math.abs(pos) >= 1) continue;
            // Foreshorten the top and bottom like the curved surface of a scroll wheel.
            if (locked && (Math.abs(pos) < .16f || Math.abs(pos) > .63f)) continue;
            float depth = 1f - pos * pos;
            float y = half * (1f + pos * (1.28f - .28f * pos * pos));
            boolean major = i % PERIOD == 0;
            float radius = (major ? 21f : 11f) * unit * (.77f + .23f * depth);
            float opacity = depth * depth * (major ? .49f : .34f) * (1f + strength * .78f);
            paint.setStrokeWidth(Math.max(1f, unit * (major ? 2.5f : 1.9f)));
            float lip = y + unit * 1.45f;
            paint.setColor(DeckFinish.alpha(0xffffffff, Math.round(opacity * (finish.dark() ? 58 : 226))));
            canvas.drawLine(x - radius, lip, x + radius, lip, paint);
            paint.setColor(DeckFinish.alpha(ink, Math.round(opacity * 255)));
            canvas.drawLine(x - radius, y, x + radius, y, paint);
        }
    }
}
