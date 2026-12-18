package dev.viboard.app.ui.main;

import dev.viboard.app.theme.ThemeTokens;

final class ReferenceComponentAssets {
    static String trackball(ThemeTokens themeTokens) {
        return assetName(themeTokens, "trackball", "normal");
    }

    static String inputBox(ThemeTokens themeTokens) {
        return assetName(themeTokens, "input_box", "normal");
    }

    private static String assetName(ThemeTokens themeTokens, String component, String state) {
        String prefix = themePrefix(themeTokens);
        if (prefix == null) {
            return null;
        }
        return "viboard_" + prefix + "_component_" + component + "_" + state;
    }

    private static String themePrefix(ThemeTokens themeTokens) {
        if (themeTokens == null) {
            return null;
        }
        if ("hardware_dark".equals(themeTokens.id())) {
            return "dark";
        }
        if ("fresh_light".equals(themeTokens.id())) {
            return "fresh";
        }
        if ("warm_code".equals(themeTokens.id())) {
            return "warm";
        }
        return null;
    }

    private ReferenceComponentAssets() {
    }
}
