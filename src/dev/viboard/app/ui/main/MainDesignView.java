package dev.viboard.app.ui.main;

import android.content.Context;
import android.graphics.RectF;
import android.view.View;

abstract class MainDesignView extends View implements DesignPositioned {
    private final RectF designRect;

    MainDesignView(Context context, RectF designRect) {
        super(context);
        this.designRect = new RectF(designRect);
        setWillNotDraw(false);
    }

    @Override
    public RectF designRect() {
        return designRect;
    }
}
