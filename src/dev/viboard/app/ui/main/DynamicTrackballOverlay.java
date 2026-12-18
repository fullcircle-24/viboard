package dev.viboard.app.ui.main;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.view.View;

import dev.viboard.app.R;
import dev.viboard.app.i18n.UiText;
import dev.viboard.app.input.TrackballInterpreter;
import dev.viboard.app.theme.ThemeTokens;

public final class DynamicTrackballOverlay extends View {
    private static final int BANDS = 7;
    private final BallRotation rotation = new BallRotation();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float[][] points = new float[BANDS][BallRotation.POINTS * 2];
    private final float[][] marks = new float[BANDS][9 * 12 * 3 * 4];
    private final int[] strokes = new int[BANDS];
    private final int[] counts = new int[BANDS];
    private final boolean dark;
    private final Paint pressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int accent;
    private long pressStart = -1L;
    private long hintUntil;
    private final Paint hintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final String clickHint;
    private int vibration;
    private final Runnable showProgress = this::invalidate;
    private final Runnable held = () -> {
        if (pressStart < 0) return;
        if (vibration > 0) performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
        invalidate();
    };
    private final Runnable coast = new Runnable() {
        @Override
        public void run() {
            if (rotation.advance(SystemClock.uptimeMillis())) {
                postOnAnimation(this);
            }
            invalidate();
        }
    };

    public DynamicTrackballOverlay(Context context, ThemeTokens theme) {
        super(context);
        DeckFinish finish = DeckFinish.forTheme(theme);
        dark = finish.dark();
        clickHint = UiText.from(context).get(R.string.ball_first_hint);
        hintPaint.setTextAlign(Paint.Align.CENTER);
        accent = finish.accent;
        pressPaint.setStyle(Paint.Style.STROKE);
        pressPaint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeCap(Paint.Cap.ROUND);
    }

    static boolean usesReferenceBallBase(ThemeTokens theme) {
        return MainReferenceHome.usesReferenceHome(theme);
    }

    void configure(dev.viboard.app.input.TrackballTuning tuning) {
        stop();
        vibration = tuning.vibration;
        rotation.setGlide(tuning.glideMillis());
    }

    public void showClickHint() {
        hintUntil = SystemClock.uptimeMillis() + 5000;
        postInvalidateDelayed(4740);
        invalidate();
    }

    private void drawClickHint(Canvas canvas, float radius) {
        long remaining = hintUntil - SystemClock.uptimeMillis();
        if (remaining <= 0 || radius <= 0) {
            hintUntil = 0;
            return;
        }
        float opacity = Math.min(1f, remaining / 260f);
        hintPaint.setTextSize(radius * .166f);
        float width = hintPaint.measureText(clickHint);
        if (width > radius * 1.94f) hintPaint.setTextSize(hintPaint.getTextSize() * radius * 1.94f / width);
        float half = hintPaint.measureText(clickHint) * .5f + radius * .15f;
        float h = radius * .212f;
        hintPaint.setColor(DeckFinish.alpha(0xff10171d, (int) (228 * opacity)));
        canvas.drawRoundRect(-half, -h, half, h, h, h, hintPaint);
        hintPaint.setColor(DeckFinish.alpha(0xffffffff, (int) (255 * opacity)));
        canvas.drawText(clickHint, 0, -(hintPaint.ascent() + hintPaint.descent()) * .5f, hintPaint);
        if (remaining <= 260) postInvalidateOnAnimation();
    }

    // The timer only gives feedback. HID is decided by the gesture on release.
    void beginPress(long eventTime) {
        endPress();
        if (hintUntil > eventTime) {
            hintUntil = eventTime + 200;
            invalidate();
        }
        pressStart = eventTime;
        postDelayed(showProgress, 120);
        postDelayed(held, Math.max(0, eventTime + TrackballInterpreter.RIGHT_CLICK_HOLD_MS
                - SystemClock.uptimeMillis()));
    }

    void endPress() {
        if (pressStart < 0) return;
        pressStart = -1;
        removeCallbacks(showProgress);
        removeCallbacks(held);
        invalidate();
    }

    void stop() {
        endPress();
        removeCallbacks(coast);
        rotation.stop();
    }

    void release() {
        if (rotation.release(SystemClock.uptimeMillis())) {
            postOnAnimation(coast);
        }
    }

    public void addMotion(float dx, float dy) {
        float radius = Math.min(getWidth(), getHeight()) * .5f;
        if (radius <= 0) {
            return;
        }
        float diameter = StitchHomeLayoutSpec.BALL_DIAMETER;
        rotation.drag(dx * getWidth() / diameter / radius, dy * getHeight() / diameter / radius,
                SystemClock.uptimeMillis());
        invalidate();
    }

    @Override
    protected void onDetachedFromWindow() {
        hintUntil = 0;
        stop();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float radius = Math.min(getWidth(), getHeight()) * .5f;
        rotation.project(radius, points, counts, marks, strokes);
        canvas.save();
        canvas.translate(getWidth() * .5f, getHeight() * .5f);
        for (int i = 1; i < BANDS; i++) {
            float t = (i + .5f) / BANDS;
            float diameter = Math.max(1f, radius * .019f * t);
            paint.setStrokeWidth(diameter);
            paint.setColor(DeckFinish.alpha(0xffffffff, (int) ((dark ? 58 : 174) * t)));
            canvas.translate(0, diameter * .37f);
            canvas.drawPoints(points[i], 0, counts[i], paint);
            canvas.translate(0, -diameter * .37f);
            paint.setColor(DeckFinish.alpha(0xff0a1016, (int) ((dark ? 145 : 65) * t)));
            canvas.drawPoints(points[i], 0, counts[i], paint);

            float width = radius * .022f * t;
            paint.setStrokeWidth(width * 1.52f);
            paint.setColor(dark ? 0xff2b3239 : 0x18827c73);
            canvas.drawLines(marks[i], 0, strokes[i], paint);
            paint.setStrokeWidth(width);
            paint.setColor(DeckFinish.alpha(0xffffffff, (int) ((dark ? 114 : 232) * t)));
            canvas.translate(0, width * .48f);
            canvas.drawLines(marks[i], 0, strokes[i], paint);
            canvas.translate(0, -width * .48f);
            paint.setColor(DeckFinish.alpha(0xff080d13, (int) ((dark ? 204 : 104) * t)));
            canvas.drawLines(marks[i], 0, strokes[i], paint);
        }
        if (pressStart >= 0) {
            float elapsed = SystemClock.uptimeMillis() - pressStart;
            float fraction = Math.max(0, Math.min(1f, (elapsed - 120f)
                    / (TrackballInterpreter.RIGHT_CLICK_HOLD_MS - 120f)));
            float r = radius * .95f;
            pressPaint.setStrokeWidth(radius * .025f);
            pressPaint.setColor(accent);
            canvas.drawArc(-r, -r, r, r, -90f, 360f * fraction, false, pressPaint);
            if (fraction < 1f) postInvalidateOnAnimation();
        }
        if (hintUntil > 0) drawClickHint(canvas, radius);
        canvas.restore();
    }
}
