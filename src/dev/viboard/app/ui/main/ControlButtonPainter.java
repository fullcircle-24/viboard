package dev.viboard.app.ui.main;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import dev.viboard.app.theme.ThemeTokens;

import static dev.viboard.app.ui.main.ControlButtonView.*;
import static dev.viboard.app.ui.main.DeckFinish.alpha;
import static dev.viboard.app.ui.main.DeckFinish.mix;

/** One keycap and legend per touch target, including tall and double-width keys. */
final class ControlButtonPainter {
    private static final Typeface MEDIUM = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    private final DeckFinish finish;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final Path path = new Path();
    private final RectF face = new RectF();
    private final RectF rim = new RectF();
    private final int danger;
    private LinearGradient gradient;
    private int gradientTop;
    private int gradientBottom;
    private float gradientHeight;

    ControlButtonPainter(ThemeTokens theme) {
        finish = DeckFinish.forTheme(theme);
        danger = finish.dark() ? theme.textDanger() : mix(theme.textDanger(), 0xff751f11, .35f);
        paint.setTextAlign(Paint.Align.CENTER);
    }

    void draw(Canvas canvas, int width, int height, boolean pressed, boolean enabled,
            boolean command, boolean send, boolean selected, boolean degraded,
            String title, String subtitle, int icon) {
        title = title == null ? "" : title;
        subtitle = subtitle == null ? "" : subtitle;
        if (width <= 0 || height <= 0) {
            return;
        }
        boolean action = icon == ICON_LOCK || ControlButtonStateRules.actionHighlight(icon, send, enabled, degraded);
        boolean active = ControlButtonStateRules.selectedGlowActive(selected, icon);
        boolean quiet = degraded || !enabled;
        float unit = Math.min(width, height);
        float radius = Math.min(unit * .235f, width * .135f);
        if (send) {
            radius = height * .21f;
        } else if (icon == ICON_MIC) {
            radius = width * .135f;
        }
        drawFace(canvas, width, height, radius, pressed, active, action, send);
        float x = face.centerX();
        float y = face.centerY();
        float h = face.height();
        float w = face.width();
        int ink = action ? finish.actionInk : active ? finish.accent : finish.ink;
        int label = icon == ICON_LOCK ? ink : quiet ? finish.secondary : finish.accent;
        if (icon == ICON_GEAR) {
            symbol(canvas, icon, x, y, unit * .223f, ink);
        } else if (send) {
            inline(canvas, icon, title, x, y, h * .35f, h * .201f,
                    w * .8f, action ? ink : finish.secondary);
        } else if (icon == ICON_MIC) {
            symbol(canvas, icon, x, face.top + h * .365f, Math.min(w * .18f, h * .15f), ink);
            text(canvas, title, x, face.top + h * .765f,
                    Math.min(w * .17f, h * .164f), w * .90f, ink, true);
        } else if (icon == ICON_FN) {
            float bar = w * .083f;
            paint.setColor(active ? finish.accent : alpha(finish.secondary, 120));
            canvas.drawRoundRect(x - bar, y - h * .29f, x + bar, y - h * .245f, bar, bar, paint);
            text(canvas, title, x, y + h * .05f, h * .286f, w * .85f, ink, true);
        } else if (command || icon == ICON_MODE || icon == ICON_HOLD || icon == ICON_LOCK || icon == ICON_MIDDLE) {
            float size = Math.min(w, h);
            float scale = icon == ICON_COMPACT ? 1.32f : (icon == ICON_HOLD || icon == ICON_MIDDLE) ? 1.18f : 1f;
            symbol(canvas, icon, x, face.top + h * .224f, size * .13f * scale,
                    quiet ? finish.secondary : ink);
            text(canvas, title, x, face.top + h * .545f, size * .18f, w * .89f, ink, true);
            text(canvas, subtitle, x, face.top + h * .800f, size * .144f, w * .89f, label, false);
        } else if (icon == ICON_REFRESH) {
            inline(canvas, icon, title, x, y, h * .32f, h * .16f, w * .86f, ink);
        } else {
            // The taller Enter key keeps the same type scale as its neighbours.
            if (icon == ICON_ENTER) h = Math.min(h, w * .74f);
            float mainY = subtitle.isEmpty() ? y : y - h * .145f;
            if (title.isEmpty()) {
                symbol(canvas, icon, x, mainY, h * .267f, ink);
            } else if (icon == ICON_NONE || title.length() > 6) {
                text(canvas, title, x, mainY, h * .269f, w * .88f, ink, true);
            } else {
                inline(canvas, icon, title, x, mainY, h * .252f, h * .164f,
                        w * .89f, icon == ICON_DELETE ? danger : ink);
            }
            text(canvas, subtitle, x, y + h * .232f, h * .195f, w * .90f, label, false);
        }
    }

    private void drawFace(Canvas canvas, float width, float height, float radius,
            boolean pressed, boolean active, boolean action, boolean send) {
        // The highlight, side wall and contact shadow stay inside the touch bounds.
        float px = Math.max(1f, radius * .045f);
        float lift = pressed ? 0 : radius * .143f;
        float pad = radius * .15f;
        face.set(pad, pad + radius * .143f - lift, width - pad, height - pad * 1.5f - lift);
        int top = action ? finish.actionTop : finish.faceTop;
        int bottom = action ? finish.actionBottom : finish.faceBottom;
        if (active || (send && !action)) {
            top = mix(top, finish.accent, active ? .18f : .07f);
            bottom = mix(bottom, finish.accent, active ? .16f : .06f);
        }
        if (pressed) {
            int tint = action ? finish.actionInk : finish.accent;
            top = mix(bottom, tint, action ? .23f : .20f);
            bottom = mix(bottom, tint, .10f);
        }

        paint.setStyle(Paint.Style.FILL);
        for (int i = 3; i >= 1; --i) {
            float blur = radius * .042f * i;
            rim.set(face);
            rim.inset(-blur, -blur);
            rim.offset(0, lift + radius * .065f);
            paint.setColor(alpha(0xff141823, finish.dark() ? 44 : 9));
            canvas.drawRoundRect(rim, radius + blur, radius + blur, paint);
        }
        rim.set(face);
        rim.bottom += lift;
        paint.setColor(action ? mix(bottom, 0xff000000, .22f) : finish.edge);
        canvas.drawRoundRect(rim, radius, radius, paint);
        if (gradient == null || gradientTop != top || gradientBottom != bottom
                || gradientHeight != height) {
            gradient = new LinearGradient(0, 0, 0, height, top, bottom, Shader.TileMode.CLAMP);
            gradientTop = top;
            gradientBottom = bottom;
            gradientHeight = height;
        }
        paint.setShader(gradient);
        canvas.drawRoundRect(face, radius, radius, paint);
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(active ? px * 2.8f : px);
        paint.setColor(active ? finish.accent : action ? 0x23000000
                : finish.dark() ? 0xff090b0e : alpha(finish.secondary, 62));
        canvas.drawRoundRect(face, radius, radius, paint);
        if (pressed) {
            float inset = Math.max(px * 2f, radius * .105f);
            rim.set(face);
            rim.inset(inset, inset);
            paint.setStrokeWidth(px * 1.65f);
            paint.setColor(alpha(action ? finish.actionInk : finish.accent, action ? 196 : 172));
            canvas.drawRoundRect(rim, radius - inset, radius - inset, paint);
        } else if (!active) {
            rim.set(face);
            rim.inset(px, px);
            paint.setColor(action ? 0x3dffffff : finish.dark() ? 0x28ffffff : 0xd0ffffff);
            canvas.drawRoundRect(rim, radius - px, radius - px, paint);
        }
        paint.setStyle(Paint.Style.FILL);
    }

    private void inline(Canvas canvas, int icon, String title, float x, float y,
            float font, float size, float maxWidth, int color) {
        paint.setTypeface(MEDIUM);
        paint.setTextSize(font);
        float labelWidth = paint.measureText(title);
        float gap = size * .52f;
        float total = size * 1.7f + gap + labelWidth;
        float scale = Math.min(1f, maxWidth / total);
        symbol(canvas, icon, x - (gap + labelWidth) * scale * .5f, y, size * scale, color);
        text(canvas, title, x + (size * 1.7f + gap) * scale * .5f, y, font * scale,
                maxWidth, color, true);
    }

    private void text(Canvas canvas, String value, float x, float y, float size,
            float maxWidth, int color, boolean medium) {
        if (value.isEmpty()) {
            return;
        }
        paint.setColor(color);
        paint.setTypeface(medium ? MEDIUM : Typeface.DEFAULT);
        paint.setTextSize(size);
        float width = paint.measureText(value);
        if (width > maxWidth) {
            paint.setTextSize(size * maxWidth / width);
        }
        canvas.drawText(value, x, y - (paint.ascent() + paint.descent()) * .5f, paint);
    }

    private void symbol(Canvas canvas, int icon, float x, float y, float size, int color) {
        ControlButtonIcons.draw(canvas, paint, path, icon, x, y, size, color);
    }
}
