package dev.viboard.app.ui.main;

public final class ReferenceHomeSliceMap {
    public static final int SOURCE_WIDTH = 853;
    public static final int SOURCE_HEIGHT = 1896;
    public static final String HARDWARE_THEME_ID = "hardware_dark";
    public static final String FRESH_THEME_ID = "fresh_light";
    public static final String WARM_THEME_ID = "warm_code";

    public static String[] themeIds() {
        return new String[] {HARDWARE_THEME_ID, FRESH_THEME_ID, WARM_THEME_ID};
    }

    public static SliceSpec[] slicesForTheme(String themeId) {
        if (HARDWARE_THEME_ID.equals(themeId)) {
            return buildSlices(HARDWARE_THEME_ID, "dark");
        }
        if (FRESH_THEME_ID.equals(themeId)) {
            return buildSlices(FRESH_THEME_ID, "fresh");
        }
        if (WARM_THEME_ID.equals(themeId)) {
            return buildSlices(WARM_THEME_ID, "warm");
        }
        return new SliceSpec[0];
    }

    public static SliceSpec sliceFor(String themeId, SliceId id) {
        for (SliceSpec slice : slicesForTheme(themeId)) {
            if (slice.id() == id) {
                return slice;
            }
        }
        throw new IllegalArgumentException("Unknown reference-home slice: " + themeId + "/" + id);
    }

    public static boolean isReferenceSliceTheme(String themeId) {
        return HARDWARE_THEME_ID.equals(themeId)
                || FRESH_THEME_ID.equals(themeId)
                || WARM_THEME_ID.equals(themeId);
    }

    private static SliceSpec[] buildSlices(String themeId, String prefix) {
        return new SliceSpec[] {
                spec(themeId, SliceId.STATUS_CLUSTER, prefix + "_status_cluster",
                        31, 38, 285, 105, ReusePolicy.DYNAMIC_TEXT),
                spec(themeId, SliceId.TOOL_BUTTON, prefix + "_tool_button",
                        462, 39, 718, 110, ReusePolicy.DYNAMIC_TEXT),
                spec(themeId, SliceId.SETTINGS_BUTTON, prefix + "_settings_button",
                        737, 39, 827, 112, ReusePolicy.DYNAMIC_STATE),
                spec(themeId, SliceId.COMMAND_0, prefix + "_command_0",
                        37, 139, 225, 314, ReusePolicy.DYNAMIC_TEXT),
                spec(themeId, SliceId.COMMAND_1, prefix + "_command_1",
                        241, 139, 429, 314, ReusePolicy.DYNAMIC_TEXT),
                spec(themeId, SliceId.COMMAND_2, prefix + "_command_2",
                        444, 139, 630, 314, ReusePolicy.DYNAMIC_TEXT),
                spec(themeId, SliceId.COMMAND_3, prefix + "_command_3",
                        646, 139, 832, 314, ReusePolicy.DYNAMIC_TEXT),
                spec(themeId, SliceId.DRAFT_PANEL, prefix + "_component_input_box",
                        24, 339, 827, 657, ReusePolicy.DYNAMIC_TEXT),
                spec(themeId, SliceId.TRACKBALL_ASSEMBLY, prefix + "_component_trackball",
                        187, 779, 666, 1304, ReusePolicy.TEXTURE),
                spec(themeId, SliceId.TRACKBALL_BALL, prefix + "_trackball_ball",
                        261, 862, 594, 1199, ReusePolicy.TEXTURE),
                spec(themeId, SliceId.HOLD_BUTTON, prefix + "_hold_button",
                        31, 1106, 225, 1278, ReusePolicy.DYNAMIC_TEXT),
                spec(themeId, SliceId.MODE_BUTTON, prefix + "_mode_button",
                        628, 1106, 823, 1278, ReusePolicy.DYNAMIC_TEXT),
                spec(themeId, SliceId.SEND_BUTTON, prefix + "_send_button",
                        31, 706, 823, 778, ReusePolicy.DYNAMIC_STATE),
                spec(themeId, SliceId.KEYBOARD_DECK, prefix + "_keyboard_deck",
                        25, 1320, 828, 1874, ReusePolicy.DYNAMIC_TEXT)
        };
    }

    private static SliceSpec spec(
            String themeId,
            SliceId id,
            String resourceName,
            int left,
            int top,
            int right,
            int bottom,
            ReusePolicy reusePolicy) {
        return new SliceSpec(themeId, id, resourceName, left, top, right, bottom, reusePolicy);
    }

    public enum SliceId {
        STATUS_CLUSTER,
        TOOL_BUTTON,
        SETTINGS_BUTTON,
        COMMAND_0,
        COMMAND_1,
        COMMAND_2,
        COMMAND_3,
        DRAFT_PANEL,
        TRACKBALL_ASSEMBLY,
        TRACKBALL_BALL,
        HOLD_BUTTON,
        MODE_BUTTON,
        SEND_BUTTON,
        KEYBOARD_DECK
    }

    public enum ReusePolicy {
        TEXTURE,
        DYNAMIC_TEXT,
        DYNAMIC_STATE
    }

    public static final class SliceSpec {
        private final String themeId;
        private final SliceId id;
        private final String resourceName;
        private final int left;
        private final int top;
        private final int right;
        private final int bottom;
        private final ReusePolicy reusePolicy;

        private SliceSpec(
                String themeId,
                SliceId id,
                String resourceName,
                int left,
                int top,
                int right,
                int bottom,
                ReusePolicy reusePolicy) {
            if (left < 0 || top < 0 || right <= left || bottom <= top
                    || right > SOURCE_WIDTH || bottom > SOURCE_HEIGHT) {
                throw new IllegalArgumentException("Invalid slice bounds for " + id);
            }
            this.themeId = themeId;
            this.id = id;
            this.resourceName = resourceName;
            this.left = left;
            this.top = top;
            this.right = right;
            this.bottom = bottom;
            this.reusePolicy = reusePolicy;
        }

        public String themeId() {
            return themeId;
        }

        public SliceId id() {
            return id;
        }

        public String resourceName() {
            return resourceName;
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

        public ReusePolicy reusePolicy() {
            return reusePolicy;
        }
    }

    private ReferenceHomeSliceMap() {
    }
}
