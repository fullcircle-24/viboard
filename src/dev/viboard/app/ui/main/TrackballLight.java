package dev.viboard.app.ui.main;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;

import dev.viboard.app.theme.ThemeTokens;

/** Right-click progress in the annular gap between the ball and the machined rim. */
final class TrackballLight {
    // All three Blender renders use the same 520-unit frame. The recess spans radii 200–210.
    private static final float GROOVE = 205f / 260f;
    private final Paint light = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int color;
    private float radius;
    private float spread;
    private RadialGradient reflection;

    TrackballLight(ThemeTokens theme) {
        color = MainReferenceHome.usesWarmReference(theme) ? 0xffff143e
                : MainReferenceHome.usesFreshReference(theme) ? 0xff00dcb0 : 0xff26ffeb;
        light.setStyle(Paint.Style.STROKE);
        light.setStrokeCap(Paint.Cap.ROUND);
    }

    void resize(float frameRadius) {
        radius = frameRadius * GROOVE;
        spread = frameRadius * .095f;
        if (radius <= 0) return;
        float outer = radius + spread;
        float center = radius / outer;
        float w = spread / outer;
        // Steeper falloff on the sphere side, softer reflected light along the metal bevel.
        reflection = new RadialGradient(0, 0, outer,
                new int[]{DeckFinish.alpha(color, 0), DeckFinish.alpha(color, 46),
                        DeckFinish.alpha(color, 180), color, DeckFinish.alpha(color, 145),
                        DeckFinish.alpha(color, 44), DeckFinish.alpha(color, 0)},
                new float[]{center - .82f*w, center - .44f*w, center - .18f*w,
                        center, center + .24f*w, center + .58f*w, 1f}, Shader.TileMode.CLAMP);
    }

    void draw(Canvas canvas, float fraction) {
        if (fraction <= 0 || radius <= 0) return;
        float sweep = 360f * fraction;
        light.setColor(0xffffffff);
        light.setShader(reflection);
        stroke(canvas, sweep, spread * 2);
        light.setShader(null);
        light.setColor(color);
        stroke(canvas, sweep, radius * .033f);
        light.setColor(DeckFinish.mix(color, 0xffffffff, fraction >= 1f ? .74f : .54f));
        stroke(canvas, sweep, Math.max(1f, radius * .012f));
    }

    private void stroke(Canvas canvas, float sweep, float width) {
        light.setStrokeWidth(width);
        if (sweep >= 360f) canvas.drawCircle(0, 0, radius, light);
        else canvas.drawArc(-radius, -radius, radius, radius, -90f, sweep, false, light);
    }
}
