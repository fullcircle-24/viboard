package dev.viboard.app.ui.main;

import java.util.HashSet;
import java.util.Set;

public final class ReferenceHomeSliceMapProbe {
    public static void main(String[] args) {
        assertTrue(ReferenceHomeSliceMap.SOURCE_WIDTH == (int) MainShellGeometry.DESIGN_WIDTH,
                "slice source width matches main design width");
        assertTrue(ReferenceHomeSliceMap.SOURCE_HEIGHT == 1896,
                "slice source height matches new toggle bitmap design height");
        assertTrue(ReferenceHomeSliceMap.themeIds().length == 3, "three reference slice themes");

        for (String themeId : ReferenceHomeSliceMap.themeIds()) {
            assertTheme(themeId);
        }
        System.out.println("ReferenceHomeSliceMapProbe passed");
    }

    private static void assertTheme(String themeId) {
        ReferenceHomeSliceMap.SliceSpec[] slices = ReferenceHomeSliceMap.slicesForTheme(themeId);
        assertTrue(slices.length == ReferenceHomeSliceMap.SliceId.values().length,
                "slice count for " + themeId);
        Set<ReferenceHomeSliceMap.SliceId> ids = new HashSet<>();
        Set<String> resources = new HashSet<>();
        for (ReferenceHomeSliceMap.SliceSpec slice : slices) {
            assertTrue(ids.add(slice.id()), "unique slice id " + slice.id());
            assertTrue(resources.add(slice.resourceName()), "unique resource " + slice.resourceName());
            assertTrue(slice.width() > 0 && slice.height() > 0, "positive bounds " + slice.id());
            assertTrue(slice.left() >= 0 && slice.top() >= 0, "slice starts inside source " + slice.id());
            assertTrue(slice.right() <= ReferenceHomeSliceMap.SOURCE_WIDTH
                    && slice.bottom() <= ReferenceHomeSliceMap.SOURCE_HEIGHT,
                    "slice ends inside source " + slice.id());
        }

        for (ReferenceHomeSliceMap.SliceId id : ReferenceHomeSliceMap.SliceId.values()) {
            assertTrue(ids.contains(id), "theme has " + id);
        }
        assertCommandPadCoverage(themeId);
        assertTrackballCoverage(themeId);
        assertHoldModeBounds(themeId);
        assertSendCoverage(themeId);
        assertKeyboardDeckCoverage(themeId);
        assertDynamicReplacementPolicy(themeId);
    }

    private static void assertCommandPadCoverage(String themeId) {
        for (int i = 0; i < MainShellGeometry.commandPadCount(); i++) {
            ReferenceHomeSliceMap.SliceSpec slice = ReferenceHomeSliceMap.sliceFor(
                    themeId,
                    commandSliceId(i));
            MainShellGeometry.Bounds command = MainShellGeometry.commandPad(i);
            assertTrue(overlaps(slice, command), "command pad overlap " + themeId + " #" + i);
        }
    }

    private static ReferenceHomeSliceMap.SliceId commandSliceId(int index) {
        switch (index) {
            case 0:
                return ReferenceHomeSliceMap.SliceId.COMMAND_0;
            case 1:
                return ReferenceHomeSliceMap.SliceId.COMMAND_1;
            case 2:
                return ReferenceHomeSliceMap.SliceId.COMMAND_2;
            case 3:
                return ReferenceHomeSliceMap.SliceId.COMMAND_3;
            default:
                throw new IllegalArgumentException("Unknown command index " + index);
        }
    }

    private static void assertTrackballCoverage(String themeId) {
        ReferenceHomeSliceMap.SliceSpec assembly = ReferenceHomeSliceMap.sliceFor(
                themeId,
                ReferenceHomeSliceMap.SliceId.TRACKBALL_ASSEMBLY);
        ReferenceHomeSliceMap.SliceSpec ball = ReferenceHomeSliceMap.sliceFor(
                themeId,
                ReferenceHomeSliceMap.SliceId.TRACKBALL_BALL);
        float ballCenterX = (ball.left() + ball.right()) / 2f;
        float ballCenterY = (ball.top() + ball.bottom()) / 2f;
        assertTrue(assembly.contains(ballCenterX, ballCenterY),
                "trackball assembly contains ball center for " + themeId);
        assertTrue(assembly.left() <= ball.left() && assembly.top() <= ball.top()
                        && assembly.right() >= ball.right() && assembly.bottom() >= ball.bottom(),
                "trackball ball is inside assembly for " + themeId);
    }

    private static void assertSendCoverage(String themeId) {
        ReferenceHomeSliceMap.SliceSpec send = ReferenceHomeSliceMap.sliceFor(
                themeId,
                ReferenceHomeSliceMap.SliceId.SEND_BUTTON);
        assertTrue(send.left() == 31 && send.top() == 706
                        && send.right() == 823 && send.bottom() == 778,
                "send uses new toggle bitmap hit bounds for " + themeId);
    }

    private static void assertHoldModeBounds(String themeId) {
        ReferenceHomeSliceMap.SliceSpec hold = ReferenceHomeSliceMap.sliceFor(
                themeId,
                ReferenceHomeSliceMap.SliceId.HOLD_BUTTON);
        assertTrue(hold.left() == 31 && hold.top() == 1106
                        && hold.right() == 225 && hold.bottom() == 1278,
                "hold uses new reference hit bounds for " + themeId);
        ReferenceHomeSliceMap.SliceSpec mode = ReferenceHomeSliceMap.sliceFor(
                themeId,
                ReferenceHomeSliceMap.SliceId.MODE_BUTTON);
        assertTrue(mode.left() == 628 && mode.top() == 1106
                        && mode.right() == 823 && mode.bottom() == 1278,
                "mode uses new reference hit bounds for " + themeId);
    }

    private static void assertKeyboardDeckCoverage(String themeId) {
        ReferenceHomeSliceMap.SliceSpec deck = ReferenceHomeSliceMap.sliceFor(
                themeId,
                ReferenceHomeSliceMap.SliceId.KEYBOARD_DECK);
        for (KeyboardDeckLayout.Entry entry : KeyboardDeckLayout.entries()) {
            assertTrue(overlaps(deck, entry.bounds()), "keyboard entry overlap " + themeId + " " + entry.key());
        }
    }

    private static void assertDynamicReplacementPolicy(String themeId) {
        int dynamicCount = 0;
        for (ReferenceHomeSliceMap.SliceSpec slice : ReferenceHomeSliceMap.slicesForTheme(themeId)) {
            if (slice.reusePolicy() != ReferenceHomeSliceMap.ReusePolicy.TEXTURE) {
                dynamicCount++;
            }
        }
        assertTrue(dynamicCount >= 10, "most slices need dynamic text/state replacement for " + themeId);
    }

    private static boolean overlaps(ReferenceHomeSliceMap.SliceSpec slice, MainShellGeometry.Bounds bounds) {
        return slice.left() < bounds.right()
                && slice.right() > bounds.left()
                && slice.top() < bounds.bottom()
                && slice.bottom() > bounds.top();
    }

    private static boolean overlaps(ReferenceHomeSliceMap.SliceSpec slice, KeyboardDeckLayout.Bounds bounds) {
        return slice.left() < bounds.right()
                && slice.right() > bounds.left()
                && slice.top() < bounds.bottom()
                && slice.bottom() > bounds.top();
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private ReferenceHomeSliceMapProbe() {
    }
}
