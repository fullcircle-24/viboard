package dev.viboard.app.ui.main;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

/** Uses the same pictograms as the remote without adding another input target. */
public final class GuideIcon extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final int kind;
    private final int color;

    public GuideIcon(Context context, int kind, int color) {
        super(context);
        this.kind = kind;
        this.color = color;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        ControlButtonIcons.draw(canvas, paint, path, kind, getWidth() * .5f,
                getHeight() * .5f, getWidth() * .32f, color);
    }
}
