package dev.viboard.app.ui.settings;

import dev.viboard.app.profile.ToolProfileDefaults;
import dev.viboard.app.profile.ToolProfileSet;

public final class ToolProfilesScreenProbe {
    public static void main(String[] args) {
        assertMutationFlow();
        System.out.println("ToolProfilesScreenProbe passed");
    }

    private static void assertMutationFlow() {
        ToolProfileSet set = ToolProfileDefaults.profileSet()
                .withProfile(ToolProfileDefaults.forId("claude").withEnabled(false));
        assertEquals("cursor", set.nextEnabledAfter("codex").id(), "disabled Claude skipped");
        set = set.withProfile(set.profileForId("claude").withEnabled(true)).withDefaultProfile("claude");
        assertEquals("claude", set.launchProfile().id(), "Claude default");
        set = set.moveProfile("claude", -1);
        assertEquals("claude", set.profiles()[0].id(), "Claude moved up");
        assertEquals("codex", set.nextEnabledAfter("claude").id(), "cycle follows moved order");
    }

    private static void assertEquals(Object expected, Object actual, String label) {
        if (!expected.equals(actual)) throw new AssertionError(label + ": " + actual);
    }
}
