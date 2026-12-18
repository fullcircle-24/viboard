package dev.viboard.app.profile;

public final class ToolProfileDefaults {
    public static final String CODEX_ID = "codex";
    public static final String CLAUDE_ID = "claude";
    public static final String CURSOR_ID = "cursor";
    public static final String ANTIGRAVITY_ID = "antigravity";

    private static final ToolProfile[] DEFAULT_PROFILES = {
            ToolProfile.of(CODEX_ID, "Codex", "Codex", true, true),
            ToolProfile.of(CLAUDE_ID, "Claude", "Claude", true, false),
            ToolProfile.of(CURSOR_ID, "Cursor", "Cursor", true, false),
            ToolProfile.of(ANTIGRAVITY_ID, "Antigravity", "AG", true, false)
    };

    public static ToolProfile[] profiles() {
        return DEFAULT_PROFILES.clone();
    }

    public static ToolProfileSet profileSet() {
        return ToolProfileSet.of(profiles());
    }

    public static ToolProfile forId(String id) {
        for (ToolProfile profile : DEFAULT_PROFILES) {
            if (profile.id().equals(id)) {
                return profile;
            }
        }
        return DEFAULT_PROFILES[0];
    }

    private ToolProfileDefaults() {
    }
}
