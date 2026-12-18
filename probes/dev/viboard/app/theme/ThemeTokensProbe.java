package dev.viboard.app.theme;

public final class ThemeTokensProbe {
    public static void main(String[] args) {
        ThemeTokens[] themes = ThemeTokens.defaults();
        if (themes.length != 3) {
            throw new AssertionError("expected 3 themes but was " + themes.length);
        }
        assertTheme(themes[0], "hardware_dark", "Hardware Dark", 0xffe2dccf, 0xff4adbcf);
        assertTheme(themes[1], "fresh_light", "Fresh Light", 0xff263433, 0xff19a99a);
        assertTheme(themes[2], "warm_code", "Warm Code", 0xff3f3931, 0xffb65f36);
        assertUniqueIds(themes);
        ThemeTokens[] mutated = ThemeTokens.defaults();
        mutated[0] = themes[1];
        assertEquals("hardware_dark", ThemeTokens.defaults()[0].id(), "defaults clone");
        assertEquals("fresh_light", ThemeTokens.forId("fresh_light").id(), "fresh lookup");
        assertEquals("hardware_dark", ThemeTokens.forId("missing").id(), "fallback lookup");
        System.out.println("ThemeTokensProbe passed");
    }

    private static void assertTheme(
            ThemeTokens tokens,
            String id,
            String displayName,
            int textPrimary,
            int textAccent) {
        assertEquals(id, tokens.id(), id + " id");
        assertEquals(displayName, tokens.displayName(), id + " displayName");
        assertColor(textPrimary, tokens.textPrimary(), id + " textPrimary");
        assertColor(textAccent, tokens.textAccent(), id + " textAccent");
        assertOpaque(tokens.appBackground(), id + " appBackground");
        assertOpaque(tokens.sendBottom(), id + " sendBottom");
    }

    private static void assertUniqueIds(ThemeTokens[] themes) {
        for (int i = 0; i < themes.length; i++) {
            for (int j = i + 1; j < themes.length; j++) {
                if (themes[i].id().equals(themes[j].id())) {
                    throw new AssertionError("duplicate theme id " + themes[i].id());
                }
            }
        }
    }

    private static void assertEquals(String expected, String actual, String label) {
        if (!expected.equals(actual)) {
            throw new AssertionError(label + " expected " + expected + " but was " + actual);
        }
    }

    private static void assertColor(int expected, int actual, String label) {
        if (expected != actual) {
            throw new AssertionError(label + " expected 0x"
                    + Integer.toHexString(expected) + " but was 0x" + Integer.toHexString(actual));
        }
    }

    private static void assertOpaque(int color, String label) {
        if (((color >>> 24) & 0xff) != 0xff) {
            throw new AssertionError(label + " must be opaque but was 0x" + Integer.toHexString(color));
        }
    }

    private ThemeTokensProbe() {
    }
}
