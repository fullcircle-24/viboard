package dev.viboard.app.ui.main;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.widget.TextView;
import dev.viboard.app.R;
import dev.viboard.app.i18n.UiText;
import android.graphics.drawable.GradientDrawable;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;

import dev.viboard.app.theme.ThemeTokens;

public class MainShellLayout extends FrameLayout {
    private final boolean fillViewportHeight;
    private final ThemeTokens themeTokens;
    protected final EdgeScrollView edgeScroll;
    private View pressedControl;
    private final Paint guidePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final String guide;
    private boolean showGuide;
    private boolean showPairing;
    private final String pairingHint;
    private View draftInput;
    private View draftDiagnosticView;
    protected DynamicTrackballOverlay trackballOverlay;

    public MainShellLayout(Context context, ThemeTokens themeTokens) {
        super(context);
        this.themeTokens = themeTokens;
        fillViewportHeight = MainReferenceHome.usesReferenceHome(themeTokens);
        setWillNotDraw(false);
        setFocusable(true);
        setHapticFeedbackEnabled(true);
        edgeScroll = new EdgeScrollView(context, themeTokens);
        addView(edgeScroll);
        DeckFinish finish = DeckFinish.forTheme(themeTokens);
        guide = UiText.from(context).get(R.string.side_gestures);
        pairingHint = UiText.from(context).get(R.string.pairing_home_hint);
        guidePaint.setColor(finish.accent);
        guidePaint.setTextAlign(Paint.Align.CENTER);
        setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{finish.bodyTop, finish.bodyBottom}));
    }

    protected View findControlAt(float x, float y) {
        for (int i = getChildCount() - 1; i >= 0; i--) {
            View child = getChildAt(i);
            if (child.getVisibility() != VISIBLE || !child.isEnabled()) continue;
            if (child instanceof ControlButtonView || child instanceof HostToggleOverlayView) {
                RectF bounds = ((DesignPositioned) child).designRect();
                if (!bounds.contains(x, y)) continue;
                if (child instanceof HostToggleOverlayView) {
                    ((HostToggleOverlayView) child).pressSide(x >= bounds.centerX());
                }
                return child;
            }
        }
        return null;
    }

    protected void setPressedControl(View control) {
        if (pressedControl == control) {
            return;
        }
        if (pressedControl != null) {
            pressedControl.setPressed(false);
        }
        pressedControl = control;
        if (pressedControl != null) {
            pressedControl.setPressed(true);
            performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
        }
    }

    public void setEdgeMode(boolean locked, boolean dragging) {
        if (locked != showGuide) {
            showGuide = locked;
            edgeScroll.setLocked(locked);
            invalidate();
        }
        edgeScroll.setAlpha(dragging ? .22f : 1f);
    }

    public void setPairingHint(boolean visible) {
        if (showPairing == visible) return;
        showPairing = visible;
        invalidate();
    }

    @Override protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        if ((!showGuide && !showPairing) || !(draftInput instanceof TextView) || draftInput.getVisibility() != VISIBLE
                || ((TextView) draftInput).length() != 0 || draftInput.hasFocus()) return;
        guidePaint.setTextSize(Math.min(getWidth() * .034f, draftInput.getHeight() * .16f));
        String message = showGuide ? guide : pairingHint;
        float factor = getWidth() * .80f / Math.max(1f, guidePaint.measureText(message));
        if (factor < 1f) guidePaint.setTextSize(guidePaint.getTextSize() * factor);
        canvas.drawText(message, getWidth() * .5f, draftInput.getBottom() - getWidth() * .025f, guidePaint);
    }

    public void bindSpecialChildren(
            View draftInput,
            View draftDiagnosticView,
            DynamicTrackballOverlay trackballOverlay) {
        this.draftInput = draftInput;
        this.draftDiagnosticView = draftDiagnosticView;
        this.trackballOverlay = trackballOverlay;
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (trackballOverlay != null) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_CANCEL) {
                trackballOverlay.stop();
            } else if (action == MotionEvent.ACTION_UP) {
                trackballOverlay.endPress();
                trackballOverlay.release();
            }
        }
        return super.dispatchTouchEvent(event);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int height = fillViewportHeight
                ? MeasureSpec.getSize(heightMeasureSpec)
                : Math.round(width * MainShellGeometry.DESIGN_HEIGHT / MainShellGeometry.DESIGN_WIDTH);
        int exactWidth = MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY);
        int exactHeight = MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY);
        for (int i = 0; i < getChildCount(); i++) {
            getChildAt(i).measure(exactWidth, exactHeight);
        }
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        int width = right - left;
        int height = bottom - top;
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (child == draftInput) {
                layoutDesignChild(child, MainReferenceHome.draftEditBounds(themeTokens));
            } else if (child == draftDiagnosticView) {
                layoutDesignChild(child, MainReferenceHome.draftEditBounds(themeTokens));
            } else if (child == trackballOverlay) {
                layoutDesignChild(child, MainReferenceHome.trackballAssemblyBounds(themeTokens));
            } else if (child instanceof DesignPositioned) {
                layoutDesignChild(child, ((DesignPositioned) child).designRect());
            } else {
                child.layout(0, 0, width, height);
            }
        }
    }

    protected float toDesignX(float x) {
        return x / designScale();
    }

    protected float toDesignY(float y) {
        return y / designScaleY();
    }

    protected boolean isInside(float x, float y, RectF rect) {
        return x >= rect.left && x <= rect.right && y >= rect.top && y <= rect.bottom;
    }

    private void layoutDesignChild(View child, RectF rect) {
        float scaleX = designScaleX();
        float scaleY = designScaleY();
        child.layout(
                Math.round(rect.left * scaleX),
                Math.round(rect.top * scaleY),
                Math.round(rect.right * scaleX),
                Math.round(rect.bottom * scaleY));
    }

    private void layoutDesignChild(View child, MainShellGeometry.Bounds bounds) {
        float scaleX = designScaleX();
        float scaleY = designScaleY();
        child.layout(
                Math.round(bounds.left() * scaleX),
                Math.round(bounds.top() * scaleY),
                Math.round(bounds.right() * scaleX),
                Math.round(bounds.bottom() * scaleY));
    }

    private float designScale() {
        return designScaleX();
    }

    protected float designScaleX() {
        return Math.max(1f, getWidth()) / MainShellGeometry.DESIGN_WIDTH;
    }

    protected float designScaleY() {
        if (MainReferenceHome.usesStitchLayout(themeTokens)) {
            return Math.max(1f, getHeight()) / ReferenceHomeSliceMap.SOURCE_HEIGHT;
        }
        return designScaleX();
    }
}
