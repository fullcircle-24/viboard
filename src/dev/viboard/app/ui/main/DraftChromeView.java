package dev.viboard.app.ui.main;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

import dev.viboard.app.theme.ThemeTokens;

public final class DraftChromeView extends MainDesignView {
    private final DeckFinish finish;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public DraftChromeView(Context context, ThemeTokens theme, RectF designRect) {
        super(context, designRect);
        finish = DeckFinish.forTheme(theme);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float r = getWidth() * .036f;
        float inset = getWidth() * .005f;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(finish.dark() ? 0xff0f1114 : finish.faceTop);
        canvas.drawRoundRect(inset, inset, getWidth() - inset, getHeight() - inset, r, r, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1, getWidth() * .0018f));
        paint.setColor(DeckFinish.alpha(finish.secondary, 72));
        canvas.drawRoundRect(inset, inset, getWidth() - inset, getHeight() - inset, r, r, paint);
    }

    public static View clearButton(Context context, ThemeTokens theme, OnClickListener listener) {
        DeckFinish finish = DeckFinish.forTheme(theme);
        View clear = new MainDesignView(context, StitchHomeLayoutSpec.clearButton()) {
            private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);

            @Override
            protected void onDraw(Canvas canvas) {
                float x = getWidth() * .5f;
                float y = getHeight() * .5f;
                float r = Math.min(x, y) * .59f;
                ink.setColor(DeckFinish.alpha(finish.secondary, isPressed() ? 85 : 32));
                canvas.drawCircle(x, y, r, ink);
                ink.setColor(finish.secondary);
                ink.setStrokeWidth(r * .13f);
                ink.setStrokeCap(Paint.Cap.ROUND);
                float d = r * .34f;
                canvas.drawLine(x - d, y - d, x + d, y + d, ink);
                canvas.drawLine(x - d, y + d, x + d, y - d, ink);
            }
        };
        clear.setContentDescription(dev.viboard.app.i18n.UiText.from(context).get(dev.viboard.app.R.string.clear_draft));
        clear.setOnClickListener(listener);
        return clear;
    }
}
