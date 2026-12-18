package dev.viboard.app.ui.main;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.BatteryManager;

import dev.viboard.app.theme.ThemeTokens;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class TimeBatteryView extends MainDesignView {
    private final ThemeTokens themeTokens;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            invalidate();
            postDelayed(this, 20_000L);
        }
    };

    public TimeBatteryView(Context context, ThemeTokens themeTokens, RectF designRect) {
        super(context, designRect);
        this.themeTokens = themeTokens;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        post(tick);
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(tick);
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        rect.set(1f, 1f, getWidth() - 1f, getHeight() - 1f);
        float radius = getHeight() * 0.22f;
        paint.setShader(new LinearGradient(
                0f,
                0f,
                0f,
                getHeight(),
                themeTokens.metalTop(),
                themeTokens.surfaceBottom(),
                Shader.TileMode.CLAMP));
        canvas.drawRoundRect(rect, radius, radius, paint);
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1f, getWidth() * 0.018f));
        paint.setColor(themeTokens.surfaceStroke());
        canvas.drawRoundRect(rect, radius, radius, paint);
        paint.setStyle(Paint.Style.FILL);

        paint.setTextAlign(Paint.Align.CENTER);
        paint.setFakeBoldText(true);
        paint.setColor(themeTokens.textPrimary());
        paint.setTextSize(getHeight() * 0.29f);
        canvas.drawText(new SimpleDateFormat("HH:mm", Locale.US).format(new Date()),
                getWidth() / 2f,
                getHeight() * 0.43f,
                paint);
        paint.setFakeBoldText(false);
        paint.setColor(themeTokens.textAccent());
        paint.setTextSize(getHeight() * 0.22f);
        canvas.drawText(batteryPercentText(), getWidth() / 2f, getHeight() * 0.75f, paint);
    }

    private String batteryPercentText() {
        Intent battery = getContext().registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (battery == null) {
            return "--%";
        }
        int level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
        if (level < 0 || scale <= 0) {
            return "--%";
        }
        return Math.round(level * 100f / scale) + "%";
    }
}
