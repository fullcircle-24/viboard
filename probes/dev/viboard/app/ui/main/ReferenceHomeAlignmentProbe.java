package dev.viboard.app.ui.main;

import dev.viboard.app.theme.ThemeTokens;

public final class ReferenceHomeAlignmentProbe {
    public static void main(String[] args) {
        ThemeTokens fresh = ThemeTokens.freshLight();
        ThemeTokens warm = ThemeTokens.warmCode();
        ThemeTokens dark = ThemeTokens.hardwareDark();

        assertTrue(!MainReferenceHome.showsTimeBattery(fresh), "fresh should not show extra time battery card");
        assertTrue(!MainReferenceHome.showsTimeBattery(warm), "warm should not show extra time battery card");
        assertTrue(!MainReferenceHome.showsTimeBattery(dark), "dark should not show extra time battery card");

        assertTrue(DynamicTrackballOverlay.usesReferenceBallBase(fresh), "fresh uses reference ball texture");
        assertTrue(DynamicTrackballOverlay.usesReferenceBallBase(warm), "warm uses reference ball texture");
        assertTrue(DynamicTrackballOverlay.usesReferenceBallBase(dark), "dark uses reference ball texture");

        assertEquals("Model",
                CommandPadMainController.displaySubtitleForTheme(fresh, false, "FN: Model"),
                "fresh normal subtitle removes FN prefix");
        assertEquals("FN: Model",
                CommandPadMainController.displaySubtitleForTheme(warm, false, "FN: Model"),
                "warm normal subtitle keeps FN prefix");
        assertEquals("N: Plan",
                CommandPadMainController.displaySubtitleForTheme(fresh, true, "N: Plan"),
                "fresh FN subtitle keeps normal-layer prefix");

        System.out.println("ReferenceHomeAlignmentProbe passed");
    }

    private static void assertEquals(String expected, String actual, String message) {
        if (!expected.equals(actual)) {
            throw new AssertionError(message + ": expected " + expected + ", got " + actual);
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private ReferenceHomeAlignmentProbe() {
    }
}
