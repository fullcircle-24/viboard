package dev.viboard.app.ui.main;

import android.content.Context;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.MotionEvent;
import android.view.ViewConfiguration;

import dev.viboard.app.input.EdgeGesture;
import dev.viboard.app.input.HoldState;
import dev.viboard.app.input.ModeMoveState;
import dev.viboard.app.input.TrackballInterpreter;
import dev.viboard.app.input.TrackballModeState;
import dev.viboard.app.profile.KeyboardDeckSlot;
import dev.viboard.app.theme.ThemeTokens;

public class MainShellTouchLayout extends MainShellLayout {
    private static final long KEYBOARD_DECK_LONG_PRESS_MS = 450L;

    public interface Delegate {
        boolean canSendReportsNow();

        void onHoldUnavailable();

        boolean onHoldAction(HoldState.Action action);

        void onTrackballModeOutput(TrackballModeState.Output output);

        void onTrackballMotion(float rawDx, float rawDy);

        void onLeftClick();

        void onRightClick();

        void onToolTap();

        void onSettingsTap();

        void onHostToggle(boolean windows);

        void onModeMoveChanged();

        void onSideKeyTap();

        void onEdgeStep(EdgeGesture.Kind kind, int steps);

        void onSendTap();

        void onCommandPad(int index);

        boolean beginKeyHold(KeyboardDeckLayout.Entry entry);
        void endKeyHold();
        void onKeyboardDeckKey(KeyboardDeckLayout.Entry entry, KeyboardDeckSlot slot);

        void onFnStart(long nowMs);

        void onFnFinish(long nowMs);

        void onFnCancel();
    }

    private final TrackballInterpreter trackballInterpreter;
    private final HoldState holdState;
    private final ModeMoveState modeMoveState;
    private final TrackballModeState trackballModeState;
    private final Delegate delegate;
    private final ThemeTokens themeTokens;
    private final RollingFeedback feedback = new RollingFeedback();
    private int initialTap = HomeTouchMap.NO_TAP;
    private boolean ignoreUntilDown;
    private boolean fnTouchActive;
    private boolean holdTouchActive;
    private boolean holdTrackballActive;
    private boolean holdTrackballMoved;
    private boolean modeTouchActive;
    private final EdgeGesture edge;
    private final float density;
    private final int slop;
    private float downX, downY;
    private final Runnable lockMode = this::lockIfHeld;
    private boolean edgeTrackballActive;
    private boolean edgeTrackballScroll;
    private boolean keyboardDeckTouchActive;
    private boolean keyboardDeckTouchConsumed;
    private long keyboardDeckTouchDownMs;
    private KeyboardDeckLayout.Entry keyboardDeckTouchEntry;

    public MainShellTouchLayout(
            Context context,
            ThemeTokens themeTokens,
            TrackballInterpreter trackballInterpreter,
            HoldState holdState,
            ModeMoveState modeMoveState,
            TrackballModeState trackballModeState,
            Delegate delegate) {
        super(context, themeTokens);
        this.trackballInterpreter = trackballInterpreter;
        density = getResources().getDisplayMetrics().density;
        slop = ViewConfiguration.get(context).getScaledTouchSlop();
        trackballInterpreter.setTouchSlop(slop);
        edge = new EdgeGesture((kind, steps) -> {
            if (delegate.canSendReportsNow()) {
                feedback.step(this);
                delegate.onEdgeStep(kind, steps);
            }
        });
        this.holdState = holdState;
        this.modeMoveState = modeMoveState;
        this.trackballModeState = trackballModeState;
        this.delegate = delegate;
        this.themeTokens = themeTokens;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        dev.viboard.app.input.TrackballTuning tuning =
                new dev.viboard.app.settings.TrackballStore(getContext()).load();
        trackballInterpreter.configure(tuning);
        feedback.configure(tuning);
        if (trackballOverlay != null) trackballOverlay.configure(tuning);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);
        trackballInterpreter.setViewportScale(designScaleX(), designScaleY());
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent event) {
        return !StitchHomeLayoutSpec.draftFocus().contains(
                toDesignX(event.getX()), toDesignY(event.getY()));
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int actionType = event.getActionMasked();
        if (actionType == MotionEvent.ACTION_DOWN) {
            if (keyboardDeckTouchActive) cancelContact();
            ignoreUntilDown = false;
        }
        if (ignoreUntilDown) return true;
        float x = toDesignX(event.getX());
        float y = toDesignY(event.getY());
        long nowMs = event.getEventTime();
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                feedback.start();
                initialTap = HomeTouchMap.tapAt(themeTokens, x, y);
                View hitControl = findControlAt(x, y);
                if (hitControl == null && initialTap != HomeTouchMap.NO_TAP) {
                    initialTap = HomeTouchMap.NO_TAP;
                }
                if (KeyboardDeckReferenceBounds.isFnKey(themeTokens, x, y)) {
                    fnTouchActive = true;
                    delegate.onFnStart(nowMs);
                    setPressedControl(hitControl);
                    return true;
                }
                if (StitchHomeLayoutSpec.holdButton().contains(x, y)) {
                    startHoldTouch(nowMs, hitControl);
                    return true;
                }
                if (StitchHomeLayoutSpec.modeButton().contains(x, y)) {
                    startModeTouch(event, hitControl);
                    return true;
                }
                KeyboardDeckLayout.Entry deckEntry = KeyboardDeckReferenceBounds.hitTest(themeTokens, x, y);
                if (deckEntry != null) {
                    startKeyboardDeckTouch(deckEntry, nowMs, hitControl);
                    return true;
                }
                if (startEdgeTrackballTouchIfNeeded(x, y, nowMs)) {
                    setPressedControl(hitControl);
                    return true;
                }
                trackballInterpreter.down(x, y, nowMs);
                if (trackballInterpreter.pendingClick() && delegate.canSendReportsNow()
                        && !holdState.isLocked() && trackballOverlay != null) {
                    trackballOverlay.beginPress(nowMs);
                }
                setPressedControl(hitControl);
                return true;
            case MotionEvent.ACTION_POINTER_DOWN:
            case MotionEvent.ACTION_POINTER_UP:
            case MotionEvent.ACTION_CANCEL:
                cancelContact();
                return true;
            case MotionEvent.ACTION_MOVE:
                if (holdTouchActive) {
                    handleHoldTouchMove(x, y, nowMs);
                } else if (modeTouchActive) {
                    checkModeSlop(event);
                } else if (keyboardDeckTouchActive) {
                    handleKeyboardDeckTouchMove(x, y);
                } else if (edgeTrackballActive) {
                    handleEdgeTrackballMove(x, y, nowMs);
                } else {
                    if (initialTap != HomeTouchMap.NO_TAP && initialTap != HomeTouchMap.tapAt(themeTokens, x, y)) {
                        initialTap = HomeTouchMap.NO_TAP;
                        setPressedControl(null);
                    }
                    handleTrackballAction(trackballInterpreter.move(x, y, nowMs));
                    if (!trackballInterpreter.pendingClick() && trackballOverlay != null) trackballOverlay.endPress();
                }
                return true;
            case MotionEvent.ACTION_UP:
                if (fnTouchActive) {
                    delegate.onFnFinish(nowMs);
                    fnTouchActive = false;
                    setPressedControl(null);
                    return true;
                }
                if (holdTouchActive) {
                    finishHoldTouch(nowMs);
                    setPressedControl(null);
                    return true;
                }
                if (modeTouchActive) {
                    checkModeSlop(event);
                    removeCallbacks(lockMode);
                    modeTouchActive = false;
                    handleModeAction(modeMoveState.release(nowMs));
                    setPressedControl(null);
                    return true;
                }
                if (keyboardDeckTouchActive) {
                    finishKeyboardDeckTouch(x, y, nowMs);
                    setPressedControl(null);
                    return true;
                }
                if (edgeTrackballActive) {
                    handleEdgeTrackballMove(x, y, nowMs);
                    finishEdgeTrackballTouch();
                    setPressedControl(null);
                    return true;
                }
                // Android may deliver the final segment only in ACTION_UP.
                handleTrackballAction(trackballInterpreter.move(x, y, nowMs));
                TrackballInterpreter.Action action = trackballInterpreter.up(x, y, nowMs);
                boolean handled = handleTrackballAction(action);
                handleTrackballGestureEnd();
                if (!handled && initialTap != HomeTouchMap.NO_TAP && initialTap == HomeTouchMap.tapAt(themeTokens, x, y)) {
                    HomeTouchMap.handleTap(initialTap, delegate);
                }
                setPressedControl(null);
                return true;
            default:
                return true;
        }
    }

    /** Never reinterpret the second finger or the rest of an old link's touch as a new command. */
    private void cancelContact() {
        ignoreUntilDown = true;
        initialTap = HomeTouchMap.NO_TAP;
        cancelBallPress();
        handleTrackballGestureCancel();
        if (fnTouchActive) delegate.onFnCancel();
        fnTouchActive = false;
        if (holdTouchActive) delegate.onHoldAction(holdState.unlock());
        holdTouchActive = holdTrackballActive = holdTrackballMoved = false;
        cancelModePress();
        if (edgeTrackballActive) finishEdgeTrackballTouch();
        if (keyboardDeckTouchActive) delegate.endKeyHold();
        keyboardDeckTouchActive = keyboardDeckTouchConsumed = false;
        keyboardDeckTouchEntry = null;
        setPressedControl(null);
    }

    public void cancelHostTouches() {
        if (!HomeTouchMap.local(initialTap)) cancelContact();
        cancelSideGestures();
    }

    private void cancelBallPress() {
        trackballInterpreter.cancel();
        if (trackballOverlay != null) trackballOverlay.endPress();
    }

    private void startHoldTouch(long nowMs, View hitControl) {
        if (!delegate.canSendReportsNow()) {
            delegate.onHoldUnavailable();
            setPressedControl(null);
            return;
        }
        if (modeMoveState.isLocked()) {
            modeMoveState.reset();
            delegate.onModeMoveChanged();
        }
        holdTouchActive = delegate.onHoldAction(holdState.press(nowMs));
        if (!holdTouchActive) {
            ignoreUntilDown = true;
            return;
        }
        holdTrackballActive = false;
        holdTrackballMoved = false;
        trackballInterpreter.cancel();
        setPressedControl(hitControl);
    }

    private void startModeTouch(MotionEvent event, View button) {
        if (holdState.isMouseDown()) {
            delegate.onHoldAction(holdState.unlock());
            return;
        }
        downX = event.getX();
        downY = event.getY();
        modeTouchActive = true;
        modeMoveState.press(event.getEventTime());
        postDelayed(lockMode, ModeMoveState.LOCK_MS);
        setPressedControl(button);
    }

    private void checkModeSlop(MotionEvent event) {
        if (Math.hypot(event.getX() - downX, event.getY() - downY) > slop) cancelModePress();
    }

    private void cancelModePress() {
        removeCallbacks(lockMode);
        modeMoveState.cancelPress();
        if (modeTouchActive) setPressedControl(null);
        modeTouchActive = false;
    }

    private void lockIfHeld() {
        handleModeAction(modeMoveState.timeout(android.os.SystemClock.uptimeMillis()));
    }

    private void handleModeAction(ModeMoveState.Action action) {
        if (action == ModeMoveState.Action.TAP) delegate.onSideKeyTap();
        else if (action != ModeMoveState.Action.NONE) delegate.onModeMoveChanged();
    }

    private void cancelSideGestures() {
        cancelModePress();
        modeMoveState.reset();
        if (edgeTrackballActive) finishEdgeTrackballTouch();
    }

    @Override protected void onDetachedFromWindow() {
        cancelHostTouches();
        super.onDetachedFromWindow();
    }

    private void startKeyboardDeckTouch(
            KeyboardDeckLayout.Entry entry,
            long nowMs,
            View hitControl) {
        keyboardDeckTouchActive = true;
        keyboardDeckTouchConsumed = delegate.beginKeyHold(entry);
        keyboardDeckTouchEntry = entry;
        keyboardDeckTouchDownMs = nowMs;
        trackballInterpreter.cancel();
        setPressedControl(hitControl);
    }

    private void handleKeyboardDeckTouchMove(float x, float y) {
        if (keyboardDeckTouchEntry == null || !isInsideDeckEntry(x, y, keyboardDeckTouchEntry)) {
            delegate.endKeyHold();
            keyboardDeckTouchConsumed = true;
            setPressedControl(null);
        }
    }

    private void finishKeyboardDeckTouch(float x, float y, long nowMs) {
        KeyboardDeckLayout.Entry entry = keyboardDeckTouchEntry;
        boolean inside = entry != null && isInsideDeckEntry(x, y, entry);
        boolean longPress = nowMs - keyboardDeckTouchDownMs >= KEYBOARD_DECK_LONG_PRESS_MS;
        delegate.endKeyHold();
        keyboardDeckTouchActive = false;
        keyboardDeckTouchEntry = null;
        if (!keyboardDeckTouchConsumed && inside && entry != null) {
            delegate.onKeyboardDeckKey(entry,
                    longPress ? KeyboardDeckSlot.LONG_PRESS : KeyboardDeckSlot.NORMAL);
            if (longPress) performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        }
        keyboardDeckTouchConsumed = false;
    }

    private boolean isInsideDeckEntry(float x, float y, KeyboardDeckLayout.Entry entry) {
        return KeyboardDeckReferenceBounds.bounds(themeTokens, entry).contains(x, y);
    }

    private void handleHoldTouchMove(float x, float y, long nowMs) {
        if (!trackballInterpreter.contains(x, y)) {
            return;
        }
        if (!holdTrackballActive) {
            trackballInterpreter.beginRelative(x, y, nowMs);
            holdTrackballActive = true;
            return;
        }
        TrackballInterpreter.Action action = trackballInterpreter.move(x, y, nowMs);
        if (action.kind() == TrackballInterpreter.Action.Kind.MOVE) {
            holdTrackballMoved = true;
        }
        handleTrackballAction(action);
    }

    private void finishHoldTouch(long nowMs) {
        trackballInterpreter.cancel();
        handleTrackballGestureCancel();
        delegate.onHoldAction(holdState.release(nowMs, holdTrackballMoved));
        holdTouchActive = false;
        holdTrackballActive = false;
        holdTrackballMoved = false;
    }

    private boolean startEdgeTrackballTouchIfNeeded(float x, float y, long nowMs) {
        if (!HomeTouchMap.isTrackballEdgeZone(x, y, designScaleX(), designScaleY())) return false;
        edgeTrackballActive = true;
        edgeTrackballScroll = !holdState.isMouseDown();
        if (edgeTrackballScroll) {
            trackballInterpreter.cancel();
            edgeScroll.start(x, y);
            edge.start(x * designScaleX() / density, y * designScaleY() / density,
                    x < MainShellGeometry.DESIGN_WIDTH * .5f, modeMoveState.isLocked());
        } else {
            trackballInterpreter.beginRelative(x, y, nowMs);
        }
        return true;
    }

    private void handleEdgeTrackballMove(float x, float y, long nowMs) {
        if (!edgeTrackballScroll) {
            handleTrackballAction(trackballInterpreter.move(x, y, nowMs));
            return;
        }
        edgeScroll.move(y);
        edge.move(x * designScaleX() / density, y * designScaleY() / density);
    }

    private void finishEdgeTrackballTouch() {
        edge.cancel();
        edgeScroll.end();
        trackballInterpreter.cancel();
        edgeTrackballActive = false;
        edgeTrackballScroll = false;
    }

    private boolean handleTrackballAction(TrackballInterpreter.Action action) {
        switch (action.kind()) {
            case MOVE:
                TrackballModeState.Output output =
                        trackballModeState.move(
                                action.dx(),
                                action.dy(),
                                holdState.isMouseDown());
                if (!handleTrackballModeOutput(output)) {
                    return false;
                }
                delegate.onTrackballMotion(action.rawDx(), action.rawDy());
                feedback.move(this, action.rawDx(), action.rawDy());
                return true;
            case LEFT_CLICK:
                if (holdState.isLocked()) {
                    delegate.onHoldAction(holdState.unlock());
                    return true;
                }
                delegate.onLeftClick();
                return true;
            case RIGHT_CLICK:
                if (holdState.isLocked()) delegate.onHoldAction(holdState.unlock());
                else delegate.onRightClick();
                return true;
            case NONE:
            default:
                return action.consumed();
        }
    }

    private boolean handleTrackballModeOutput(TrackballModeState.Output output) {
        if (output.kind() == TrackballModeState.Output.Kind.NONE) {
            return false;
        }
        delegate.onTrackballModeOutput(output);
        return true;
    }

    private void handleTrackballGestureEnd() {
        TrackballModeState.Output output = trackballModeState.finishGesture();
        if (output.kind() != TrackballModeState.Output.Kind.NONE) {
            handleTrackballModeOutput(output);
            performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        }
    }

    private void handleTrackballGestureCancel() {
        if (trackballModeState.isSelectDragActive()) {
            TrackballModeState.Output output = trackballModeState.finishGesture();
            handleTrackballModeOutput(output);
        } else {
            trackballModeState.cancelGesture();
        }
    }
}
