package dev.viboard.app.ui.main;

import dev.viboard.app.hid.HidReports;
import dev.viboard.app.hid.HidUsage;

public final class KeyboardDeckLayout {
    private static final Entry[] ENTRIES = new Entry[] {
            entry(Key.ESC, "Esc", "~", "Escape", 0, 0, 1, 1,
                    49, 1383, 210, 1460, 0, HidUsage.KEY_ESCAPE,
                    "Escape", 0, HidUsage.KEY_ESCAPE),
            entry(Key.COPY, "Copy", "Cut", "Cmd+C", 0, 1, 1, 1, 241, 1383, 411, 1460,
                    HidReports.MOD_LEFT_GUI, HidReports.KEY_C,
                    "Cmd+X", HidReports.MOD_LEFT_GUI, HidUsage.KEY_X),
            entry(Key.PASTE, "Paste", "Plain", "Cmd+V", 0, 2, 1, 1, 441, 1383, 610, 1460,
                    HidReports.MOD_LEFT_GUI, HidReports.KEY_V,
                    "Cmd+Shift+V", HidReports.MOD_LEFT_GUI | HidReports.MOD_LEFT_SHIFT, HidReports.KEY_V),
            entry(Key.DELETE, "Delete", "Del", "Backspace", 0, 3, 1, 1, 640, 1383, 812, 1460,
                    0, HidUsage.KEY_BACKSPACE,
                    "Forward Delete", 0, HidUsage.KEY_DELETE_FORWARD),
            entry(Key.TAB, "Tab", "Shift Tab", "Tab", 1, 0, 1, 1,
                    49, 1479, 210, 1555, 0, HidUsage.KEY_TAB,
                    "Shift+Tab", HidReports.MOD_LEFT_SHIFT, HidUsage.KEY_TAB),
            entry(Key.UP, "Up", "PgUp", "Arrow Up", 1, 1, 1, 1,
                    241, 1479, 411, 1555, 0, HidUsage.KEY_UP,
                    "Page Up", 0, HidUsage.KEY_PAGE_UP),
            entry(Key.SLASH, "/", "Slash", "Slash", 1, 2, 1, 1,
                    441, 1479, 610, 1555, 0, HidUsage.KEY_SLASH,
                    "Question", HidReports.MOD_LEFT_SHIFT, HidUsage.KEY_SLASH),
            entry(Key.MIC, "MIC", "Dictate", "Left Alt", 1, 3, 1, 2, 640, 1479, 812, 1657,
                    HidReports.MOD_LEFT_ALT, 0,
                    "Left Alt", HidReports.MOD_LEFT_ALT, 0),
            entry(Key.LEFT, "Left", "Home", "Arrow Left", 2, 0, 1, 1,
                    49, 1578, 210, 1657, 0, HidUsage.KEY_LEFT,
                    "Home", 0, HidUsage.KEY_HOME),
            entry(Key.DOWN, "Down", "PgDn", "Arrow Down", 2, 1, 1, 1,
                    241, 1578, 411, 1657, 0, HidUsage.KEY_DOWN,
                    "Page Down", 0, HidUsage.KEY_PAGE_DOWN),
            entry(Key.RIGHT, "Right", "End", "Arrow Right", 2, 2, 1, 1,
                    441, 1578, 610, 1657, 0, HidUsage.KEY_RIGHT,
                    "End", 0, HidUsage.KEY_END),
            entry(Key.FN, "FN", "", "FN layer", 3, 0, 1, 1, 49, 1680, 210, 1794, 0, 0,
                    "FN layer", 0, 0),
            entry(Key.SPACE, "Space", "Cmd Tab", "Space", 3, 1, 2, 1, 241, 1680, 610, 1794,
                    0, HidUsage.KEY_SPACE,
                    "Cmd+Tab", HidReports.MOD_LEFT_GUI, HidUsage.KEY_TAB),
            entry(Key.ENTER, "Enter", "Cmd Enter", "Enter", 3, 3, 1, 1, 640, 1680, 812, 1794,
                    0, HidUsage.KEY_ENTER,
                    "Cmd+Enter", HidReports.MOD_LEFT_GUI, HidUsage.KEY_ENTER)
    };

    public static Entry[] entries() {
        return ENTRIES.clone();
    }

    public static Entry entryFor(Key key) {
        for (Entry entry : ENTRIES) {
            if (entry.key() == key) {
                return entry;
            }
        }
        throw new IllegalArgumentException("Unknown keyboard deck key: " + key);
    }

    public static Entry hitTest(float x, float y) {
        for (Entry entry : ENTRIES) {
            if (entry.bounds().contains(x, y)) {
                return entry;
            }
        }
        return null;
    }

    private static Entry entry(
            Key key,
            String label,
            String fnLabel,
            String actionLabel,
            int row,
            int column,
            int columnSpan,
            int rowSpan,
            int left,
            int top,
            int right,
            int bottom,
            int modifier,
            int usage,
            String fnActionLabel,
            int fnModifier,
            int fnUsage) {
        return new Entry(
                key,
                label,
                fnLabel,
                actionLabel,
                row,
                column,
                columnSpan,
                rowSpan,
                modifier,
                usage,
                fnActionLabel,
                fnModifier,
                fnUsage,
                new Bounds(left, top, right, bottom));
    }

    public enum Key {
        SHIFT,
        CTRL,
        ALT_RIGHT,
        CMD,
        BACKSLASH,
        ESC,
        COPY,
        PASTE,
        DELETE,
        TAB,
        UP,
        SLASH,
        MIC,
        CAPS,
        LEFT,
        DOWN,
        RIGHT,
        FN,
        SPACE,
        ENTER
    }

    public static final class Entry {
        private final Key key;
        private final String label;
        private final String fnLabel;
        private final String actionLabel;
        private final int row;
        private final int column;
        private final int columnSpan;
        private final int rowSpan;
        private final int modifier;
        private final int usage;
        private final String fnActionLabel;
        private final int fnModifier;
        private final int fnUsage;
        private final Bounds bounds;

        private Entry(
                Key key,
                String label,
                String fnLabel,
                String actionLabel,
                int row,
                int column,
                int columnSpan,
                int rowSpan,
                int modifier,
                int usage,
                String fnActionLabel,
                int fnModifier,
                int fnUsage,
                Bounds bounds) {
            this.key = key;
            this.label = label;
            this.fnLabel = fnLabel;
            this.actionLabel = actionLabel;
            this.row = row;
            this.column = column;
            this.columnSpan = columnSpan;
            this.rowSpan = rowSpan;
            this.modifier = modifier;
            this.usage = usage;
            this.fnActionLabel = fnActionLabel;
            this.fnModifier = fnModifier;
            this.fnUsage = fnUsage;
            this.bounds = bounds;
        }

        public Key key() {
            return key;
        }

        public String label() {
            return label;
        }

        public String fnLabel() {
            return fnLabel;
        }

        public String actionLabel() {
            return actionLabel;
        }

        public String actionLabel(boolean fnActive) {
            return fnActive ? fnActionLabel : actionLabel;
        }

        public int row() {
            return row;
        }

        public int column() {
            return column;
        }

        public int columnSpan() {
            return columnSpan;
        }

        public int rowSpan() {
            return rowSpan;
        }

        public int modifier() {
            return modifier;
        }

        public int modifier(boolean fnActive) {
            return fnActive ? fnModifier : modifier;
        }

        public int usage() {
            return usage;
        }

        public int usage(boolean fnActive) {
            return fnActive ? fnUsage : usage;
        }

        public Bounds bounds() {
            return bounds;
        }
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

        public boolean contains(float x, float y) {
            return x >= left && x <= right && y >= top && y <= bottom;
        }
    }

    private KeyboardDeckLayout() {
    }
}
