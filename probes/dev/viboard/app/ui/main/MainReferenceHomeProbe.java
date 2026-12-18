package dev.viboard.app.ui.main;

import dev.viboard.app.theme.ThemeTokens;

public final class MainReferenceHomeProbe {
    public static void main(String[] args) {
        assertFreshUsesStitchLayout();
        assertWarmUsesStitchLayout();
        assertDarkUsesStitchLayout();
        System.out.println("MainReferenceHomeProbe passed");
    }

    private static void assertFreshUsesStitchLayout() {
        ThemeTokens fresh = ThemeTokens.freshLight();
        assertTrue(MainReferenceHome.usesReferenceHome(fresh), "fresh uses shared home controls");
        assertTrue(MainReferenceHome.usesStitchLayout(fresh), "fresh uses stitch layout");
    }

    private static void assertWarmUsesStitchLayout() {
        ThemeTokens warm = ThemeTokens.warmCode();
        assertTrue(MainReferenceHome.usesReferenceHome(warm), "warm uses shared home controls");
        assertTrue(MainReferenceHome.usesStitchLayout(warm), "warm uses stitch layout");
    }

    private static void assertDarkUsesStitchLayout() {
        ThemeTokens dark = ThemeTokens.hardwareDark();
        assertTrue(MainReferenceHome.usesReferenceHome(dark), "dark uses shared home controls");
        assertTrue(MainReferenceHome.usesStitchLayout(dark), "dark uses stitch layout");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private MainReferenceHomeProbe() {
    }
}
