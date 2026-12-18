package dev.viboard.app.ui.main;

public final class MainShellGeometryProbe {
    public static void main(String[] args) {
        assertDesignSpace();
        assertCommandPads();
        assertTopControls();
        assertDraftZones();
        assertTrackballGeometry();
        assertBottomControls();
        System.out.println("MainShellGeometryProbe passed");
    }

    private static void assertDesignSpace() {
        assertTrue(MainShellGeometry.DESIGN_WIDTH == 853f, "unexpected design width");
        assertTrue(MainShellGeometry.DESIGN_HEIGHT == 1844f, "unexpected design height");
    }

    private static void assertCommandPads() {
        assertTrue(MainShellGeometry.commandPadCount() == 4, "expected four command pads");
        assertBounds(MainShellGeometry.commandPad(0), 36, 148, 220, 318);
        assertBounds(MainShellGeometry.commandPad(1), 240, 148, 424, 318);
        assertBounds(MainShellGeometry.commandPad(2), 444, 148, 628, 318);
        assertBounds(MainShellGeometry.commandPad(3), 648, 148, 832, 318);
        assertTrue(MainShellGeometry.commandPad(0).contains(128f, 233f), "pad 0 center miss");
        assertTrue(!MainShellGeometry.commandPad(0).contains(230f, 233f), "pad 0 overhit");
        assertTrue(MainShellGeometry.commandPadIndexAt(128f, 233f) == 0, "pad 0 index miss");
        assertTrue(MainShellGeometry.commandPadIndexAt(740f, 233f) == 3, "pad 3 index miss");
        assertTrue(MainShellGeometry.commandPadIndexAt(10f, 226f) == -1, "pad empty overhit");
    }

    private static void assertTopControls() {
        assertBounds(MainShellGeometry.toolButton(), 456, 55, 708, 118);
        assertBounds(MainShellGeometry.settingsButton(), 733, 55, 818, 118);
        assertBounds(MainShellGeometry.timeBattery(), 32, 56, 372, 110);
        assertTrue(MainShellGeometry.toolButton().contains(582f, 86f), "tool hit miss");
        assertTrue(MainShellGeometry.settingsButton().contains(775f, 86f), "settings hit miss");
        assertTrue(!MainShellGeometry.toolButton().contains(725f, 86f), "tool/settings overlap");
    }

    private static void assertDraftZones() {
        assertBounds(MainShellGeometry.draftChrome(), 30, 352, 823, 575);
        assertBounds(MainShellGeometry.draftEdit(), 76, 392, 740, 540);
        assertBounds(MainShellGeometry.draftFocus(), 30, 352, 823, 575);
        assertBounds(MainShellGeometry.draftDiagnostic(), 68, 525, 620, 570);
        assertTrue(MainShellGeometry.draftFocus().contains(50f, 395f), "focus outer miss");
        assertTrue(!MainShellGeometry.draftEdit().contains(50f, 395f), "edit should be tighter");
    }

    private static void assertTrackballGeometry() {
        assertBounds(MainShellGeometry.trackballOverlay(), 277, 830, 576, 1129);
        assertTrue(MainShellGeometry.TRACKBALL_CENTER_X == 426f, "trackball x drift");
        assertTrue(MainShellGeometry.TRACKBALL_CENTER_Y == 980f, "trackball y drift");
        assertTrue(MainShellGeometry.TRACKBALL_RADIUS == 150f, "trackball radius drift");
        assertTrue(
                MainShellGeometry.trackballOverlay().contains(
                        MainShellGeometry.TRACKBALL_CENTER_X,
                        MainShellGeometry.TRACKBALL_CENTER_Y),
                "overlay must contain trackball center");
    }

    private static void assertBottomControls() {
        assertBounds(MainShellGeometry.holdButton(), 52, 1060, 220, 1232);
        assertBounds(MainShellGeometry.modeButton(), 633, 1060, 801, 1232);
        assertBounds(MainShellGeometry.sendButton(), 36, 606, 817, 684);
        assertBounds(MainShellGeometry.sendHit(), 29, 599, 824, 691);
        assertTrue(MainShellGeometry.holdButton().contains(136f, 1146f), "hold hit miss");
        assertTrue(MainShellGeometry.modeButton().contains(717f, 1146f), "mode hit miss");
        assertTrue(MainShellGeometry.sendHit().contains(29f, 599f), "send hit edge miss");
        assertTrue(!MainShellGeometry.sendButton().contains(29f, 599f), "send visual should stay tighter");
    }

    private static void assertBounds(
            MainShellGeometry.Bounds bounds,
            int left,
            int top,
            int right,
            int bottom) {
        if (bounds.left() != left
                || bounds.top() != top
                || bounds.right() != right
                || bounds.bottom() != bottom) {
            throw new AssertionError("Unexpected bounds: "
                    + bounds.left() + "," + bounds.top()
                    + "," + bounds.right() + "," + bounds.bottom());
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private MainShellGeometryProbe() {
    }
}
