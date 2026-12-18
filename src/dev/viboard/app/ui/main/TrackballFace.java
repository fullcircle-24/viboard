package dev.viboard.app.ui.main;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import dev.viboard.app.R;
import dev.viboard.app.theme.ThemeTokens;

/** Orthographic Blender exports have a 520-unit frame and a 201-unit sphere radius. */
public final class TrackballFace {
    static final float SPHERE_RATIO = 402f / 520f;

    public static Bitmap load(Resources resources, ThemeTokens theme, int sample) {
        int drawable = MainReferenceHome.usesWarmReference(theme) ? R.drawable.viboard_warm_trackball
                : MainReferenceHome.usesFreshReference(theme) ? R.drawable.viboard_fresh_trackball
                : R.drawable.viboard_dark_trackball;
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sample;
        options.inScaled = false;
        return BitmapFactory.decodeResource(resources, drawable, options);
    }

    private TrackballFace() {
    }
}
