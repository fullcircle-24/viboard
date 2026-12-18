package dev.viboard.app.ui.main;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;

import dev.viboard.app.theme.ThemeTokens;

final class TrackballView extends MainDesignView {
    private final Bitmap face;
    private final RectF bounds = new RectF();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint shadow = new Paint(Paint.ANTI_ALIAS_FLAG);

    TrackballView(Context context, ThemeTokens theme) {
        super(context, MainReferenceHome.trackballAssemblyBounds(theme));
        face = TrackballFace.load(getResources(), theme, 1);
        setContentDescription(dev.viboard.app.i18n.UiText.from(context).get(dev.viboard.app.R.string.trackball));
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        float r = Math.min(width, height) * .5f;
        if (r <= 0) {
            return;
        }
        bounds.set(width * .5f - r, height * .5f - r, width * .5f + r, height * .5f + r);
        shadow.setShader(new RadialGradient(width * .5f, height * .5f + r * .018f, r,
                new int[]{0x80051322, 0x58051322, 0x00051322}, new float[]{0, .95f, 1},
                Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawOval(bounds, shadow);
        canvas.drawBitmap(face, null, bounds, paint);
    }
}
