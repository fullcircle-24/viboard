package dev.viboard.app.profile;

public final class ToolProfile {
    private final String id;
    private final String displayName;
    private final String shortName;
    private final boolean enabled;
    private final boolean defaultOnLaunch;

    private ToolProfile(
            String id,
            String displayName,
            String shortName,
            boolean enabled,
            boolean defaultOnLaunch) {
        this.id = requireText(id, "id");
        this.displayName = requireText(displayName, "displayName");
        this.shortName = requireText(shortName, "shortName");
        this.enabled = enabled;
        this.defaultOnLaunch = defaultOnLaunch;
    }

    public static ToolProfile of(
            String id,
            String displayName,
            String shortName,
            boolean enabled,
            boolean defaultOnLaunch) {
        return new ToolProfile(id, displayName, shortName, enabled, defaultOnLaunch);
    }

    public ToolProfile withEnabled(boolean nextEnabled) {
        return new ToolProfile(id, displayName, shortName, nextEnabled, defaultOnLaunch);
    }

    public ToolProfile withDefaultOnLaunch(boolean nextDefaultOnLaunch) {
        return new ToolProfile(id, displayName, shortName, enabled, nextDefaultOnLaunch);
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public String shortName() {
        return shortName;
    }

    public boolean enabled() {
        return enabled;
    }

    public boolean defaultOnLaunch() {
        return defaultOnLaunch;
    }

    private static String requireText(String value, String label) {
        if (value == null || value.trim().length() == 0) {
            throw new IllegalArgumentException(label + " must not be empty");
        }
        return value;
    }
}
