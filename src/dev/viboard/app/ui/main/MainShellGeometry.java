package dev.viboard.app.ui.main;

import dev.viboard.app.input.TrackballInterpreter;

public final class MainShellGeometry {
    public static final float DESIGN_WIDTH = 853f;
    public static final float DESIGN_HEIGHT = 1844f;
    public static final float TRACKBALL_CENTER_X = 426f;
    public static final float TRACKBALL_CENTER_Y = 980f;
    public static final float TRACKBALL_RADIUS = 150f;

    private static final Bounds[] COMMAND_PADS = new Bounds[] {
            bounds(36, 148, 220, 318),
            bounds(240, 148, 424, 318),
            bounds(444, 148, 628, 318),
            bounds(648, 148, 832, 318)
    };

    private static final Bounds TOOL_BUTTON = bounds(456, 55, 708, 118);
    private static final Bounds SETTINGS_BUTTON = bounds(733, 55, 818, 118);
    private static final Bounds TIME_BATTERY = bounds(32, 56, 372, 110);
    private static final Bounds DRAFT_CHROME = bounds(30, 352, 823, 575);
    private static final Bounds DRAFT_EDIT = bounds(76, 392, 740, 540);
    private static final Bounds DRAFT_FOCUS = bounds(30, 352, 823, 575);
    private static final Bounds DRAFT_DIAGNOSTIC = bounds(68, 525, 620, 570);
    private static final Bounds TRACKBALL_OVERLAY = bounds(277, 830, 576, 1129);
    private static final Bounds HOLD_BUTTON = bounds(52, 1060, 220, 1232);
    private static final Bounds MODE_BUTTON = bounds(633, 1060, 801, 1232);
    private static final Bounds SEND_BUTTON = bounds(36, 606, 817, 684);
    private static final Bounds SEND_HIT = bounds(29, 599, 824, 691);

    public static Bounds commandPad(int index) {
        if (index < 0 || index >= COMMAND_PADS.length) {
            throw new IllegalArgumentException("Unknown command pad index: " + index);
        }
        return COMMAND_PADS[index];
    }

    public static int commandPadCount() {
        return COMMAND_PADS.length;
    }

    public static int commandPadIndexAt(float x, float y) {
        for (int i = 0; i < COMMAND_PADS.length; i++) {
            if (COMMAND_PADS[i].contains(x, y)) {
                return i;
            }
        }
        return -1;
    }

    public static Bounds toolButton() {
        return TOOL_BUTTON;
    }

    public static Bounds settingsButton() {
        return SETTINGS_BUTTON;
    }

    public static Bounds timeBattery() {
        return TIME_BATTERY;
    }

    public static Bounds draftChrome() {
        return DRAFT_CHROME;
    }

    public static Bounds draftEdit() {
        return DRAFT_EDIT;
    }

    public static Bounds draftFocus() {
        return DRAFT_FOCUS;
    }

    public static Bounds draftDiagnostic() {
        return DRAFT_DIAGNOSTIC;
    }

    public static Bounds trackballOverlay() {
        return TRACKBALL_OVERLAY;
    }

    public static Bounds holdButton() {
        return HOLD_BUTTON;
    }

    public static Bounds modeButton() {
        return MODE_BUTTON;
    }

    public static Bounds sendButton() {
        return SEND_BUTTON;
    }

    public static Bounds sendHit() {
        return SEND_HIT;
    }

    public static TrackballInterpreter trackballInterpreter() {
        return new TrackballInterpreter(
                TRACKBALL_CENTER_X,
                TRACKBALL_CENTER_Y,
                TRACKBALL_RADIUS,
                TrackballInterpreter.DEFAULT_MOVE_SCALE,
                TrackballInterpreter.RIGHT_CLICK_HOLD_MS);
    }

    private static Bounds bounds(int left, int top, int right, int bottom) {
        return new Bounds(left, top, right, bottom);
    }

    public static final class Bounds {
        private final int left;
        private final int top;
        private final int right;
        private final int bottom;

        private Bounds(int left, int top, int right, int bottom) {
            this.left = left;
            this.top = top;
            this.right = right;
            this.bottom = bottom;
        }

        public int left() {
            return left;
        }

        public int top() {
            return top;
        }

        public int right() {
            return right;
        }

        public int bottom() {
            return bottom;
        }

        public int width() {
            return right - left;
        }

        public int height() {
            return bottom - top;
        }

        public float centerX() {
            return (left + right) / 2f;
        }

        public float centerY() {
            return (top + bottom) / 2f;
        }

        public boolean contains(float x, float y) {
            return x >= left && x <= right && y >= top && y <= bottom;
        }
    }

    private MainShellGeometry() {
    }
}
