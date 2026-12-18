package dev.viboard.app.profile;

public final class ToolProfileProbe {
    public static void main(String[] args) {
        ToolProfile[] defaults = ToolProfileDefaults.profiles();
        assertEquals(4, defaults.length, "default profile count");
        assertProfile(defaults[0], "codex", "Codex", "Codex", true, true);
        assertProfile(defaults[1], "claude", "Claude", "Claude", true, false);
        assertProfile(defaults[2], "cursor", "Cursor", "Cursor", true, false);
        assertProfile(defaults[3], "antigravity", "Antigravity", "AG", true, false);
        assertUniqueIds(defaults);
        assertRejectsDuplicateIds(defaults);

        ToolProfile[] mutated = ToolProfileDefaults.profiles();
        mutated[0] = mutated[1];
        assertEquals("codex", ToolProfileDefaults.profiles()[0].id(), "defaults clone");
        assertEquals("cursor", ToolProfileDefaults.forId("cursor").id(), "default lookup");
        assertEquals("codex", ToolProfileDefaults.forId("missing").id(), "default fallback");

        ToolProfileSet set = ToolProfileDefaults.profileSet();
        assertEquals("codex", set.launchProfile().id(), "launch profile");
        assertEquals("claude", set.nextEnabledAfter("codex").id(), "cycle to Claude");
        assertEquals("antigravity", set.previousEnabledBefore("codex").id(), "reverse wraps to AG");

        ToolProfile disabledClaude = set.profileForId("claude").withEnabled(false);
        ToolProfileSet skipped = set.withProfile(disabledClaude);
        assertEquals("cursor", skipped.nextEnabledAfter("codex").id(), "disabled profile skipped");
        assertEquals("antigravity", skipped.previousEnabledBefore("codex").id(), "reverse skip disabled");

        ToolProfileSet cursorDefault = skipped.withDefaultProfile("cursor");
        assertEquals("cursor", cursorDefault.launchProfile().id(), "changed launch default");
        assertEquals(1, countDefaultProfiles(cursorDefault.profiles()), "single launch default");
        ToolProfileSet reordered = cursorDefault.moveProfile("cursor", -2);
        assertEquals("cursor", reordered.profiles()[0].id(), "move profile to first");
        assertEquals("codex", reordered.nextEnabledAfter("cursor").id(), "cycle follows reordered list");

        ToolProfileSet allDisabled = ToolProfileSet.of(new ToolProfile[] {
                defaults[0].withEnabled(false),
                defaults[1].withEnabled(false)
        });
        assertEquals("codex", allDisabled.launchProfile().id(), "all disabled fallback enables first");
        assertEquals(true, allDisabled.launchProfile().enabled(), "all disabled fallback enabled");

        System.out.println("ToolProfileProbe passed");
    }

    private static void assertProfile(
            ToolProfile profile,
            String id,
            String displayName,
            String shortName,
            boolean enabled,
            boolean defaultOnLaunch) {
        assertEquals(id, profile.id(), id + " id");
        assertEquals(displayName, profile.displayName(), id + " displayName");
        assertEquals(shortName, profile.shortName(), id + " shortName");
        assertEquals(enabled, profile.enabled(), id + " enabled");
        assertEquals(defaultOnLaunch, profile.defaultOnLaunch(), id + " defaultOnLaunch");
    }

    private static void assertUniqueIds(ToolProfile[] profiles) {
        for (int i = 0; i < profiles.length; i++) {
            for (int j = i + 1; j < profiles.length; j++) {
                if (profiles[i].id().equals(profiles[j].id())) {
                    throw new AssertionError("duplicate profile id " + profiles[i].id());
                }
            }
        }
    }

    private static int countDefaultProfiles(ToolProfile[] profiles) {
        int count = 0;
        for (ToolProfile profile : profiles) {
            if (profile.defaultOnLaunch()) {
                count++;
            }
        }
        return count;
    }

    private static void assertRejectsDuplicateIds(ToolProfile[] defaults) {
        try {
            ToolProfileSet.of(new ToolProfile[] {
                    defaults[0],
                    defaults[0].withEnabled(false)
            });
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("duplicate profile ids should be rejected");
    }

    private static void assertEquals(String expected, String actual, String label) {
        if (!expected.equals(actual)) {
            throw new AssertionError(label + " expected " + expected + " but was " + actual);
        }
    }

    private static void assertEquals(int expected, int actual, String label) {
        if (expected != actual) {
            throw new AssertionError(label + " expected " + expected + " but was " + actual);
        }
    }

    private static void assertEquals(boolean expected, boolean actual, String label) {
        if (expected != actual) {
            throw new AssertionError(label + " expected " + expected + " but was " + actual);
        }
    }

    private ToolProfileProbe() {
    }
}
