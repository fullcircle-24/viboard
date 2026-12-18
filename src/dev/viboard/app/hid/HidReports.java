package dev.viboard.app.hid;

public final class HidReports {
    public static final int KEYBOARD_REPORT_SIZE = 8;
    public static final int MOUSE_REPORT_SIZE = 4;

    public static final int MOD_LEFT_CTRL = 1 << 0;
    public static final int MOD_LEFT_SHIFT = 1 << 1;
    public static final int MOD_LEFT_ALT = 1 << 2;
    public static final int MOD_LEFT_GUI = 1 << 3;
    public static final int MOD_RIGHT_CTRL = 1 << 4;
    public static final int MOD_RIGHT_SHIFT = 1 << 5;
    public static final int MOD_RIGHT_ALT = 1 << 6;
    public static final int MOD_RIGHT_GUI = 1 << 7;

    public static final int KEY_C = 0x06;
    public static final int KEY_H = 0x0B;
    public static final int KEY_V = 0x19;
    public static final int KEY_Z = 0x1D;
    public static final int KEY_SLASH = 0x38;
    public static final int KEY_RIGHT = 0x4F;
    public static final int KEY_LEFT = 0x50;

    /** The descriptor supports eight modifier bits and non-error usages through 0x65. */
    public static boolean validShortcut(int modifier, int usage) {
        return (modifier & ~0xff) == 0 && (usage == 0 ? modifier != 0 : usage >= 4 && usage <= 0x65);
    }

    public static int clampRelativeReportValue(int value) {
        return Math.max(-127, Math.min(127, value));
    }

    private HidReports() {
    }
}
