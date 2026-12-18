package dev.viboard.app.ui.main;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.text.TextUtils;

import dev.viboard.app.theme.ThemeTokens;

public final class ConnectionStatusView extends MainDesignView {
    private final DeckFinish finish;
    private final TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private String hostLabel = "No host";
    private boolean connected;

    public ConnectionStatusView(Context context, ThemeTokens theme, RectF designRect) {
        super(context, designRect);
        finish = DeckFinish.forTheme(theme);
        paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
    }

    public void setConnectionState(String hostLabel, boolean connected) {
        this.hostLabel = TextUtils.isEmpty(hostLabel) ? "No host" : hostLabel;
        this.connected = connected;
        setContentDescription(this.hostLabel);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float h = getHeight();
        float y = h * .50f;
        int indicator = connected ? finish.accent : finish.secondary;
        paint.setColor(DeckFinish.alpha(indicator, 34));
        canvas.drawCircle(h * .25f, y, h * .175f, paint);
        paint.setColor(indicator);
        canvas.drawCircle(h * .25f, y, h * .09f, paint);
        paint.setTextSize(Math.min(h * .334f, getWidth() * .083f));
        paint.setColor(finish.ink);
        String caption = TextUtils.ellipsize(hostLabel, paint, getWidth() - h * .63f,
                TextUtils.TruncateAt.END).toString();
        canvas.drawText(caption, h * .585f, y - (paint.ascent() + paint.descent()) * .5f, paint);
    }
}
