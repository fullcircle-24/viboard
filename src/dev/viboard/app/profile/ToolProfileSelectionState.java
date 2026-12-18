package dev.viboard.app.profile;

public final class ToolProfileSelectionState {
    private final ToolProfileSet profileSet;
    private final String selectedProfileId;

    private ToolProfileSelectionState(ToolProfileSet profileSet, String selectedProfileId) {
        this.profileSet = profileSet == null ? ToolProfileDefaults.profileSet() : profileSet;
        this.selectedProfileId = normalizeSelected(this.profileSet, selectedProfileId);
    }

    public static ToolProfileSelectionState defaults() {
        ToolProfileSet defaults = ToolProfileDefaults.profileSet();
        return new ToolProfileSelectionState(defaults, defaults.launchProfile().id());
    }

    public ToolProfileSelectionState withProfileSet(ToolProfileSet nextProfileSet) {
        ToolProfileSet safeSet = nextProfileSet == null ? ToolProfileDefaults.profileSet() : nextProfileSet;
        return new ToolProfileSelectionState(safeSet, safeSet.launchProfile().id());
    }

    public ToolProfileSelectionState cycleNext() {
        ToolProfile next = profileSet.nextEnabledAfter(selectedProfileId);
        return new ToolProfileSelectionState(profileSet, next.id());
    }

    public ToolProfileSet profileSet() {
        return profileSet;
    }

    public ToolProfile currentProfile() {
        return profileSet.profileForId(selectedProfileId);
    }

    public String currentDisplayName() {
        return currentProfile().displayName();
    }

    public String buttonTitle() {
        return "Tool: " + currentProfile().shortName();
    }

    public String selectedProfileId() {
        return selectedProfileId;
    }

    private static String normalizeSelected(ToolProfileSet profileSet, String selectedProfileId) {
        ToolProfile selected = profileSet.profileForId(selectedProfileId);
        if (selected.enabled()) {
            return selected.id();
        }
        return profileSet.launchProfile().id();
    }
}
