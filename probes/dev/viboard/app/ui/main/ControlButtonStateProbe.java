package dev.viboard.app.ui.main;

public final class ControlButtonStateProbe {
    public static void main(String[] args) {
        assertActionHighlights();
        assertSelectedGlowBoundaries();
        System.out.println("ControlButtonStateProbe passed");
    }

    private static void assertActionHighlights() {
        for (int icon : new int[] {ControlButtonView.ICON_MIC, ControlButtonView.ICON_SEND}) {
            boolean send = icon == ControlButtonView.ICON_SEND;
            assertTrue(ControlButtonStateRules.actionHighlight(icon, send, true, false),
                    "Available mic and send controls use the accent color");
            assertFalse(ControlButtonStateRules.actionHighlight(icon, send, false, false),
                    "Disabled controls stay muted");
            assertFalse(ControlButtonStateRules.actionHighlight(icon, send, true, true),
                    "Degraded controls stay muted");
        }
        assertFalse(ControlButtonStateRules.actionHighlight(ControlButtonView.ICON_HOLD, false, true, false),
                "Hold has its own indicator");
    }

    private static void assertSelectedGlowBoundaries() {
        assertTrue(ControlButtonStateRules.selectedGlowActive(true, ControlButtonView.ICON_FN),
                "FN active needs selected glow");
        assertTrue(ControlButtonStateRules.selectedGlowActive(true, ControlButtonView.ICON_MODE),
                "Mode Scroll/Select needs selected glow");
        assertFalse(ControlButtonStateRules.selectedGlowActive(true, ControlButtonView.ICON_HOLD),
                "Hold uses its rail instead of a full selected glow");
        assertFalse(ControlButtonStateRules.selectedGlowActive(false, ControlButtonView.ICON_FN),
                "Inactive controls must not glow");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionError(message);
        }
    }

    private ControlButtonStateProbe() {
    }
}
