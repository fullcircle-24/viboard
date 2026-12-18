package dev.viboard.app.ui.main;

import android.os.Build;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.View;

import dev.viboard.app.input.TrackballTuning;

final class RollingFeedback {
    private long lastTick;
    private long lastMotion;
    private float travel;
    private int level;

    void configure(TrackballTuning tuning) {
        level = tuning.vibration;
        start();
    }

    void start() {
        travel = 0;
        lastMotion = SystemClock.uptimeMillis();
    }

    void move(View view, float dx, float dy) {
        if (level == 0) return;
        long now = SystemClock.uptimeMillis();
        float distance = (float) Math.hypot(dx, dy);
        float speed = distance / Math.max(1, now - lastMotion);
        lastMotion = now;
        travel += distance;
        if (travel < 14f) return;
        travel %= 14f;
        if (speed < .95f && now - lastTick >= 54) {
            pulse(view, level);
            lastTick = now;
        }
    }

    void step(View view) {
        long now = SystemClock.uptimeMillis();
        if (now - lastTick < 45) return;
        lastTick = now;
        pulse(view, level);
    }

    static void pulse(View view, int level) {
        if (level == 0) return;
        int effect;
        if (level == 3) {
            effect = HapticFeedbackConstants.VIRTUAL_KEY;
        } else if (Build.VERSION.SDK_INT >= 34) {
            effect = level == 1 ? HapticFeedbackConstants.SEGMENT_FREQUENT_TICK
                    : HapticFeedbackConstants.SEGMENT_TICK;
        } else {
            effect = level == 1 ? HapticFeedbackConstants.CLOCK_TICK
                    : HapticFeedbackConstants.KEYBOARD_TAP;
        }
        view.performHapticFeedback(effect);
    }
}
