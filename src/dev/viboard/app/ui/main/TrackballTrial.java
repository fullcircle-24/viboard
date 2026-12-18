package dev.viboard.app.ui.main;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.widget.FrameLayout;

import dev.viboard.app.R;
import dev.viboard.app.i18n.UiText;
import dev.viboard.app.input.TrackballInterpreter;
import dev.viboard.app.input.TrackballTuning;
import dev.viboard.app.theme.ThemeTokens;

public final class TrackballTrial extends FrameLayout {
    public interface Output {
        void move(int dx, int dy);
    }

    private final TrackballView bearing;
    private final DynamicTrackballOverlay ball;
    private final TrackballInterpreter interpreter = new TrackballInterpreter(0, 0, 1, 1, 400);
    private final RollingFeedback feedback = new RollingFeedback();
    private final RectF field = new RectF();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path cursor = new Path();
    private final Output output;
    private final DeckFinish colors;
    private final float dp;
    private float px = .48f, py = .47f;
    private float cx, cy, radius, scaleX, scaleY;
    private boolean rolling;

    public TrackballTrial(Context context, ThemeTokens theme, UiText strings, Output output) {
        super(context);
        this.output = output;
        dp = getResources().getDisplayMetrics().density;
        colors = DeckFinish.forTheme(theme);
        bearing = new TrackballView(context, theme);
        ball = new DynamicTrackballOverlay(context, theme);
        addView(bearing);
        addView(ball);
        setWillNotDraw(false);
        bearing.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setContentDescription(strings.get(R.string.try_here));
        cursor.moveTo(0, 0);
        cursor.lineTo(dp * 2, dp * 19);
        cursor.lineTo(dp * 7, dp * 14);
        cursor.lineTo(dp * 11, dp * 21);
        cursor.lineTo(dp * 15, dp * 19);
        cursor.lineTo(dp * 11, dp * 12);
        cursor.lineTo(dp * 18, dp * 11);
        cursor.close();
    }

    public void tune(TrackballTuning tuning) {
        interpreter.configure(tuning);
        feedback.configure(tuning);
        ball.configure(tuning);
    }

    public void sampleVibration(int level) {
        RollingFeedback.pulse(this, level);
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        int w = right - left, h = bottom - top;
        int size = Math.min(h, Math.round(w * .52f));
        int inner = Math.round(size * TrackballFace.SPHERE_RATIO);
        cx = size * .5f;
        cy = h * .5f;
        radius = inner * .5f;
        bearing.layout(0, (h-size)/2, size, (h-size)/2 + size);
        ball.layout(0, (h-size)/2, size, (h-size)/2 + size);
        field.set(size + dp * 9, (h-size)/2f + dp * 4, w, (h+size)/2f - dp * 4);
        scaleX = ReferenceHomeSliceMap.SOURCE_WIDTH / (float) getResources().getDisplayMetrics().widthPixels;
        scaleY = ReferenceHomeSliceMap.SOURCE_HEIGHT / (float) getResources().getDisplayMetrics().heightPixels;
        interpreter.setGeometry(0, 0, radius * Math.min(scaleX, scaleY));
        interpreter.setViewportScale(1f/scaleX, 1f/scaleY);
        interpreter.setTouchSlop(android.view.ViewConfiguration.get(getContext()).getScaledTouchSlop());
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = (event.getX() - cx) * scaleX;
        float y = (event.getY() - cy) * scaleY;
        long time = event.getEventTime();
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (Math.hypot(event.getX() - cx, event.getY() - cy) > radius) return false;
                getParent().requestDisallowInterceptTouchEvent(true);
                ball.stop();
                feedback.start();
                rolling = true;
                px = py = .5f;
                interpreter.down(x, y, time);
                ball.beginPress(time);
                invalidate();
                return true;
            case MotionEvent.ACTION_MOVE:
            case MotionEvent.ACTION_UP:
                if (!rolling) return true;
                TrackballInterpreter.Action a = interpreter.move(x, y, time);
                if (!interpreter.pendingClick()) ball.endPress();
                if (event.getActionMasked() == MotionEvent.ACTION_UP && interpreter.pendingClick()) {
                    a = interpreter.up(x, y, time);
                }
                if (a.kind() == TrackballInterpreter.Action.Kind.MOVE) {
                    px = Math.min(.87f, Math.max(.05f, px + a.dx() / 1330f));
                    py = Math.min(.84f, Math.max(.05f, py + a.dy() / 1330f));
                    ball.addMotion(a.rawDx() * StitchHomeLayoutSpec.BALL_DIAMETER / (scaleX * 2 * radius),
                            a.rawDy() * StitchHomeLayoutSpec.BALL_DIAMETER / (scaleY * 2 * radius));
                    feedback.move(this, a.rawDx(), a.rawDy());
                    output.move(a.dx(), a.dy());
                    invalidate();
                }
                if (event.getActionMasked() == MotionEvent.ACTION_UP) finish(true);
                return true;
            case MotionEvent.ACTION_CANCEL:
            case MotionEvent.ACTION_POINTER_DOWN:
                finish(false);
                return true;
            default:
                return true;
        }
    }

    private void finish(boolean glide) {
        rolling = false;
        ball.endPress();
        interpreter.cancel();
        if (glide) ball.release(); else ball.stop();
        if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
    }

    @Override
    protected void onDetachedFromWindow() {
        finish(false);
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(colors.bodyBottom);
        canvas.drawRoundRect(field, 14*dp, 14*dp, paint);
        paint.setColor(DeckFinish.alpha(colors.secondary, 75));
        for (float i = -4; i <= 4; i++) {
            for (float j = -4; j <= 4; j++) {
                canvas.drawCircle(field.centerX() + i * field.width() / 10,
                        field.centerY() + j * field.height() / 10, .9f * dp, paint);
            }
        }
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp);
        paint.setColor(DeckFinish.alpha(colors.accent, 110));
        canvas.drawCircle(field.centerX(), field.centerY(), dp*14, paint);
        canvas.save();
        canvas.translate(field.left + px * field.width(), field.top + py * field.height());
        paint.setStrokeWidth(dp * 3f);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setColor(colors.faceTop);
        canvas.drawPath(cursor, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(colors.accent);
        canvas.drawPath(cursor, paint);
        canvas.restore();
    }
}
