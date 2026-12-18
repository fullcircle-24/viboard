package dev.viboard.app.profile;

public final class HostProfile {
    public enum SupportStatus {
        PROVEN,
        CONDITIONAL
    }

    private final String id;
    private final String displayName;
    private final String shortName;
    private final SupportStatus supportStatus;
    private final boolean defaultMappingsAvailable;
    private final boolean presetMappingsAvailable;
    private final String proofNote;

    private HostProfile(
            String id,
            String displayName,
            String shortName,
            SupportStatus supportStatus,
            boolean defaultMappingsAvailable,
            boolean presetMappingsAvailable,
            String proofNote) {
        this.id = requireText(id, "id");
        this.displayName = requireText(displayName, "displayName");
        this.shortName = requireText(shortName, "shortName");
        this.supportStatus = supportStatus == null ? SupportStatus.CONDITIONAL : supportStatus;
        this.defaultMappingsAvailable = defaultMappingsAvailable;
        this.presetMappingsAvailable = presetMappingsAvailable;
        this.proofNote = requireText(proofNote, "proofNote");
        if (this.supportStatus != SupportStatus.PROVEN && defaultMappingsAvailable) {
            throw new IllegalArgumentException("conditional host cannot expose default mappings yet");
        }
        if (defaultMappingsAvailable && !presetMappingsAvailable) {
            throw new IllegalArgumentException("default mappings require preset mappings");
        }
    }

    public static HostProfile of(
            String id,
            String displayName,
            String shortName,
            SupportStatus supportStatus,
            boolean defaultMappingsAvailable,
            boolean presetMappingsAvailable,
            String proofNote) {
        return new HostProfile(id, displayName, shortName, supportStatus,
                defaultMappingsAvailable, presetMappingsAvailable, proofNote);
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

    public SupportStatus supportStatus() {
        return supportStatus;
    }

    public boolean proven() {
        return supportStatus == SupportStatus.PROVEN;
    }

    public boolean defaultMappingsAvailable() {
        return defaultMappingsAvailable;
    }

    public boolean presetMappingsAvailable() {
        return presetMappingsAvailable;
    }

    public String proofNote() {
        return proofNote;
    }

    private static String requireText(String value, String label) {
        if (value == null || value.trim().length() == 0) {
            throw new IllegalArgumentException(label + " must not be empty");
        }
        return value.trim();
    }
}
