package dev.viboard.app.ui.main;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

final class ControlButtonIcons {
    static void draw(Canvas canvas, Paint paint, Path path, int kind, float cx, float cy, float size, int color) {
        paint.setColor(color);
        paint.setStrokeWidth(Math.max(1.4f, size * (kind == ControlButtonView.ICON_MIC ? .085f : .108f)));
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStyle(Paint.Style.STROKE);
        path.reset();
        switch (kind) {
            case ControlButtonView.ICON_PLAN:
                canvas.drawLine(cx, cy - size * 0.8f, cx, cy - size * 0.2f, paint);
                canvas.drawLine(cx - size * 0.7f, cy + size * 0.15f, cx + size * 0.7f, cy + size * 0.15f, paint);
                canvas.drawLine(cx - size * 0.7f, cy + size * 0.15f, cx - size * 0.7f, cy + size * 0.65f, paint);
                canvas.drawLine(cx, cy - size * 0.2f, cx, cy + size * 0.65f, paint);
                canvas.drawLine(cx + size * 0.7f, cy + size * 0.15f, cx + size * 0.7f, cy + size * 0.65f, paint);
                canvas.drawCircle(cx, cy - size * 0.9f, size * 0.18f, paint);
                canvas.drawCircle(cx - size * 0.7f, cy + size * 0.8f, size * 0.18f, paint);
                canvas.drawCircle(cx, cy + size * 0.8f, size * 0.18f, paint);
                canvas.drawCircle(cx + size * 0.7f, cy + size * 0.8f, size * 0.18f, paint);
                break;
            case ControlButtonView.ICON_REVIEW:
                canvas.drawCircle(cx - size * 0.12f, cy - size * 0.08f, size * 0.62f, paint);
                canvas.drawLine(cx + size * 0.34f, cy + size * 0.38f, cx + size * 0.88f, cy + size * 0.92f, paint);
                break;
            case ControlButtonView.ICON_COMPACT:
                canvas.drawLine(cx - size * 0.55f, cy, cx - size * 0.12f, cy - size * 0.45f, paint);
                canvas.drawLine(cx - size * 0.55f, cy, cx - size * 0.12f, cy + size * 0.45f, paint);
                canvas.drawLine(cx + size * 0.55f, cy, cx + size * 0.12f, cy - size * 0.45f, paint);
                canvas.drawLine(cx + size * 0.55f, cy, cx + size * 0.12f, cy + size * 0.45f, paint);
                break;
            case ControlButtonView.ICON_STATUS:
                path.moveTo(cx - size, cy + size * 0.25f);
                path.lineTo(cx - size * 0.38f, cy + size * 0.25f);
                path.lineTo(cx - size * 0.10f, cy - size * 0.65f);
                path.lineTo(cx + size * 0.16f, cy + size * 0.56f);
                path.lineTo(cx + size * 0.42f, cy);
                path.lineTo(cx + size, cy);
                canvas.drawPath(path, paint);
                break;
            case ControlButtonView.ICON_REFRESH:
                RectF arc = new RectF(cx - size, cy - size, cx + size, cy + size);
                canvas.drawArc(arc, -40f, 295f, false, paint);
                path.moveTo(cx + size * 0.92f, cy - size * 0.24f);
                path.lineTo(cx + size * 0.92f, cy - size * 0.82f);
                path.lineTo(cx + size * 0.40f, cy - size * 0.62f);
                canvas.drawPath(path, paint);
                break;
            case ControlButtonView.ICON_GEAR:
                paint.setStrokeWidth(size * .14f);
                for (int i = 0; i < 8; i++) {
                    double a = i * Math.PI / 4;
                    for (int step = 0; step < 4; step++) {
                        double angle = a + (step - 1.5) * Math.PI / 16;
                        float r = size * (step == 0 || step == 3 ? .72f : .94f);
                        float x = cx + r * (float) Math.cos(angle);
                        float y = cy + r * (float) Math.sin(angle);
                        if (i == 0 && step == 0) {
                            path.moveTo(x, y);
                        } else {
                            path.lineTo(x, y);
                        }
                    }
                }
                path.close();
                canvas.drawPath(path, paint);
                canvas.drawCircle(cx, cy, size * .31f, paint);
                break;
            case ControlButtonView.ICON_MIDDLE:
            case ControlButtonView.ICON_HOLD:
                RectF mouse = new RectF(cx - size * 0.42f, cy - size * 0.72f, cx + size * 0.42f, cy + size * 0.72f);
                canvas.drawRoundRect(mouse, size * 0.28f, size * 0.28f, paint);
                if (kind == ControlButtonView.ICON_MIDDLE) {
                    canvas.drawLine(mouse.left, cy - size * .12f, mouse.right, cy - size * .12f, paint);
                    paint.setStrokeWidth(size * .17f);
                    canvas.drawLine(cx, cy - size * .49f, cx, cy - size * .29f, paint);
                } else {
                    canvas.drawLine(cx, cy - size * .72f, cx, cy - size * .18f, paint);
                }
                break;
            case ControlButtonView.ICON_MODE:
                for (int side = -1; side <= 1; side += 2) {
                    float y = cy - side * size * .38f;
                    float tip = cx + side * size * .86f;
                    canvas.drawLine(cx - side * size * .86f, y, tip, y, paint);
                    canvas.drawLine(tip, y, cx + side * size * .49f, y - side * size * .37f, paint);
                }
                break;
            case ControlButtonView.ICON_LOCK:
                canvas.drawRoundRect(cx - size * .67f, cy - size * .16f, cx + size * .67f,
                        cy + size * .81f, size * .16f, size * .16f, paint);
                canvas.drawArc(cx - size * .41f, cy - size * .84f, cx + size * .41f,
                        cy + size * .56f, 180, 180, false, paint);
                canvas.drawLine(cx, cy + size * .22f, cx, cy + size * .43f, paint);
                break;
            case ControlButtonView.ICON_SEND:
                path.moveTo(cx - size * 0.85f, cy - size * 0.25f);
                path.lineTo(cx + size * 0.9f, cy - size * 0.8f);
                path.lineTo(cx + size * 0.32f, cy + size * 0.85f);
                path.lineTo(cx - size * 0.08f, cy + size * 0.22f);
                path.lineTo(cx - size * 0.85f, cy - size * 0.25f);
                path.moveTo(cx - size * 0.08f, cy + size * 0.22f);
                path.lineTo(cx + size * 0.9f, cy - size * 0.8f);
                canvas.drawPath(path, paint);
                break;
            case ControlButtonView.ICON_COPY:
                canvas.drawRect(cx - size * 0.45f, cy - size * 0.55f, cx + size * 0.35f, cy + size * 0.45f, paint);
                canvas.drawRect(cx - size * 0.15f, cy - size * 0.25f, cx + size * 0.65f, cy + size * 0.75f, paint);
                break;
            case ControlButtonView.ICON_PASTE:
                canvas.drawRect(cx - size * 0.52f, cy - size * 0.45f, cx + size * 0.52f, cy + size * 0.70f, paint);
                canvas.drawRoundRect(new RectF(cx - size * 0.28f, cy - size * 0.72f, cx + size * 0.28f, cy - size * 0.30f),
                        size * 0.12f, size * 0.12f, paint);
                break;
            case ControlButtonView.ICON_DELETE:
                path.moveTo(cx - size * 0.8f, cy);
                path.lineTo(cx - size * 0.35f, cy - size * 0.48f);
                path.lineTo(cx + size * 0.78f, cy - size * 0.48f);
                path.lineTo(cx + size * 0.78f, cy + size * 0.48f);
                path.lineTo(cx - size * 0.35f, cy + size * 0.48f);
                path.close();
                canvas.drawPath(path, paint);
                canvas.drawLine(cx, cy - size * 0.22f, cx + size * 0.36f, cy + size * 0.22f, paint);
                canvas.drawLine(cx + size * 0.36f, cy - size * 0.22f, cx, cy + size * 0.22f, paint);
                break;
            case ControlButtonView.ICON_FN:
                paint.setStrokeWidth(Math.max(3f, size * 0.16f));
                canvas.drawLine(cx - size * 0.35f, cy - size * 0.65f, cx + size * 0.35f, cy - size * 0.65f, paint);
                break;
            case ControlButtonView.ICON_ENTER:
                path.moveTo(cx + size * 0.62f, cy - size * 0.45f);
                path.lineTo(cx + size * 0.62f, cy + size * 0.38f);
                path.lineTo(cx - size * 0.45f, cy + size * 0.38f);
                path.moveTo(cx - size * 0.18f, cy + size * 0.1f);
                path.lineTo(cx - size * 0.45f, cy + size * 0.38f);
                path.lineTo(cx - size * 0.18f, cy + size * 0.66f);
                canvas.drawPath(path, paint);
                break;
            case ControlButtonView.ICON_UP:
            case ControlButtonView.ICON_DOWN:
            case ControlButtonView.ICON_LEFT:
            case ControlButtonView.ICON_RIGHT:
                drawArrow(canvas, paint, kind, cx, cy, size);
                break;
            case ControlButtonView.ICON_TAB:
                drawArrow(canvas, paint, ControlButtonView.ICON_RIGHT, cx - size * 0.12f, cy, size * 0.78f);
                canvas.drawLine(cx + size * 0.65f, cy - size * 0.55f, cx + size * 0.65f, cy + size * 0.55f, paint);
                break;
            case ControlButtonView.ICON_IME:
                RectF board = new RectF(cx - size * 0.92f, cy - size * 0.48f, cx + size * 0.92f, cy + size * 0.48f);
                canvas.drawRoundRect(board, size * 0.12f, size * 0.12f, paint);
                paint.setStyle(Paint.Style.FILL);
                for (int row = 0; row < 2; row++) {
                    for (int col = 0; col < 5; col++) {
                        canvas.drawCircle(cx - size * 0.56f + col * size * 0.28f,
                                cy - size * 0.16f + row * size * 0.24f, size * 0.035f, paint);
                    }
                }
                paint.setStyle(Paint.Style.STROKE);
                break;
            case ControlButtonView.ICON_MIC:
                RectF stem = new RectF(cx - size * 0.32f, cy - size * 0.78f, cx + size * 0.32f, cy + size * 0.28f);
                canvas.drawRoundRect(stem, size * 0.28f, size * 0.28f, paint);
                canvas.drawLine(cx - size * .58f, cy - size * .08f, cx - size * .58f, cy, paint);
                canvas.drawLine(cx + size * .58f, cy - size * .08f, cx + size * .58f, cy, paint);
                canvas.drawArc(cx - size * .58f, cy - size * .56f, cx + size * .58f,
                        cy + size * .56f, 0, 180, false, paint);
                canvas.drawLine(cx, cy + size * 0.56f, cx, cy + size * 0.88f, paint);
                canvas.drawLine(cx - size * 0.34f, cy + size * 0.88f, cx + size * 0.34f, cy + size * 0.88f, paint);
                break;
            default:
                break;
        }
        paint.setStyle(Paint.Style.FILL);
        paint.setStrokeCap(Paint.Cap.BUTT);
    }

    private static void drawArrow(Canvas canvas, Paint paint, int kind, float cx, float cy, float size) {
        float dx = 0f;
        float dy = 0f;
        if (kind == ControlButtonView.ICON_UP) {
            dy = -1f;
        } else if (kind == ControlButtonView.ICON_DOWN) {
            dy = 1f;
        } else if (kind == ControlButtonView.ICON_LEFT) {
            dx = -1f;
        } else {
            dx = 1f;
        }
        float tailX = cx - dx * size * 0.58f;
        float tailY = cy - dy * size * 0.58f;
        float headX = cx + dx * size * 0.58f;
        float headY = cy + dy * size * 0.58f;
        canvas.drawLine(tailX, tailY, headX, headY, paint);
        if (dx != 0f) {
            canvas.drawLine(headX, headY, headX - dx * size * 0.34f, headY - size * 0.30f, paint);
            canvas.drawLine(headX, headY, headX - dx * size * 0.34f, headY + size * 0.30f, paint);
        } else {
            canvas.drawLine(headX, headY, headX - size * 0.30f, headY - dy * size * 0.34f, paint);
            canvas.drawLine(headX, headY, headX + size * 0.30f, headY - dy * size * 0.34f, paint);
        }
    }

    private ControlButtonIcons() {
    }
}
