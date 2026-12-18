package dev.viboard.app.ui.main;

import android.graphics.RectF;

final class StitchHomeLayoutSpec {
    private static final float STITCH_WIDTH = 226f;
    private static final float STITCH_HEIGHT = 512f;
    static final float BALL_DIAMETER = 521f * TrackballFace.SPHERE_RATIO;
    private static final float MARGIN = 8f;
    private static final float GAP = 3f;
    private static final float COLUMN = (STITCH_WIDTH - MARGIN * 2 - GAP * 3) / 4;

    static RectF statusCluster() {
        return fromStitch(MARGIN, 19, dev.viboard.app.ReleaseFeatureFlags.SHOW_TOOL_SWITCHER ? 70 : 124, 44);
    }

    static RectF hostToggle() {
        return fromStitch(127, 19, 190, 44);
    }

    static RectF toolButton() {
        return fromStitch(73, 19, 124, 44);
    }

    static RectF settingsButton() {
        return fromStitch(194, 19, 218, 44);
    }

    static RectF commandPad(int index) {
        if (index < 0 || index >= 4) {
            throw new IllegalArgumentException("Unknown command pad index: " + index);
        }
        return columns(index, 1, 47, 91);
    }

    static RectF draftPanel() {
        return columns(0, 4, 95, 173);
    }

    static RectF draftEdit() {
        return fromStitch(16, 102, 215, 170);
    }

    static RectF clearButton() {
        return fromStitch(193, 148, 216, 171);
    }

    static RectF draftFocus() {
        return draftPanel();
    }

    static RectF sendButton() {
        return columns(0, 4, 176, 205);
    }

    static RectF trackballAssembly() {
        return new RectF(166f, 772f, 687f, 1293f);
    }

    static RectF trackballBall() {
        RectF assembly = trackballAssembly();
        float inset = (assembly.width() - BALL_DIAMETER) * .5f;
        assembly.inset(inset, inset);
        return assembly;
    }

    static RectF holdButton() {
        return fromStitch(MARGIN, 306, 47, 349);
    }

    static RectF holdLockIndicator() {
        return fromStitch(35, 310, 44, 319);
    }

    static RectF modeButton() {
        return fromStitch(179, 306, STITCH_WIDTH - MARGIN, 349);
    }

    static RectF keyboardPanel() {
        return columns(0, 4, 354, 505);
    }

    static RectF keyboardKey(KeyboardDeckLayout.Entry entry) {
        float pitch = (505f - 354f + GAP) / 4f;
        // Share exactly the last three rows, keeping the inter-key gap out of both hit boxes.
        if (entry.key() == KeyboardDeckLayout.Key.MIC || entry.key() == KeyboardDeckLayout.Key.ENTER) {
            float start = 354f + pitch;
            float mid = (start + 505f) * .5f;
            return entry.key() == KeyboardDeckLayout.Key.MIC
                    ? columns(3, 1, start, mid - GAP * .5f)
                    : columns(3, 1, mid + GAP * .5f, 505f);
        }
        float top = 354f + entry.row() * pitch;
        return columns(entry.column(), entry.columnSpan(), top, top + entry.rowSpan() * pitch - GAP);
    }

    private static RectF columns(int column, int span, float top, float bottom) {
        float left = MARGIN + column * (COLUMN + GAP);
        return fromStitch(left, top, left + span * (COLUMN + GAP) - GAP, bottom);
    }

    private static RectF fromStitch(float left, float top, float right, float bottom) {
        return new RectF(
                left * ReferenceHomeSliceMap.SOURCE_WIDTH / STITCH_WIDTH,
                top * ReferenceHomeSliceMap.SOURCE_HEIGHT / STITCH_HEIGHT,
                right * ReferenceHomeSliceMap.SOURCE_WIDTH / STITCH_WIDTH,
                bottom * ReferenceHomeSliceMap.SOURCE_HEIGHT / STITCH_HEIGHT);
    }

    private StitchHomeLayoutSpec() {
    }
}
