package dev.viboard.app.profile;

public final class ToolProfileSelectionStateProbe {
    public static void main(String[] args) {
        ToolProfileSelectionState state = ToolProfileSelectionState.defaults();
        assertEquals("codex", state.currentProfile().id(), "default current");
        assertEquals("Tool: Codex", state.buttonTitle(), "default button title");

        state = state.cycleNext();
        assertEquals("claude", state.currentProfile().id(), "cycle to Claude");
        assertEquals("Claude", state.currentDisplayName(), "current display name");

        ToolProfileSet editedSet = ToolProfileDefaults.profileSet()
                .withProfile(ToolProfileDefaults.forId("claude").withEnabled(false))
                .withDefaultProfile("cursor");
        state = state.withProfileSet(editedSet);
        assertEquals("cursor", state.currentProfile().id(), "profile set applies launch default");
        state = state.cycleNext();
        assertEquals("antigravity", state.currentProfile().id(), "cycle skips disabled Claude");

        ToolProfileSet reordered = editedSet.moveProfile("antigravity", -3);
        state = state.withProfileSet(reordered);
        assertEquals("cursor", state.currentProfile().id(), "launch default survives reorder");
        state = state.cycleNext();
        assertEquals("antigravity", state.currentProfile().id(), "cycle follows reordered enabled list");
        assertEquals("Tool: AG", state.buttonTitle(), "short title for Antigravity");

        System.out.println("ToolProfileSelectionStateProbe passed");
    }

    private static void assertEquals(String expected, String actual, String label) {
        if (!expected.equals(actual)) {
            throw new AssertionError(label + " expected " + expected + " but was " + actual);
        }
    }

    private ToolProfileSelectionStateProbe() {
    }
}
