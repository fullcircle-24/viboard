package dev.viboard.app.profile;

import dev.viboard.app.hid.HidReports;
import dev.viboard.app.hid.HidUsage;

public final class HostProfileDefaults {
    public static final String MACOS_ID = "macos";
    public static final String WINDOWS_ID = "windows";
    public static final String LINUX_ID = "linux";

    private static final HostProfile[] PROFILES = {
            HostProfile.of(
                    MACOS_ID,
                    "macOS",
                    "Mac",
                    HostProfile.SupportStatus.PROVEN,
                    true,
                    true,
                    "Verified on macOS over standard Android Bluetooth HID."),
            HostProfile.of(
                    WINDOWS_ID,
                    "Windows",
                    "Win",
                    HostProfile.SupportStatus.CONDITIONAL,
                    false,
                    true,
                    "Host defaults are pending Windows hardware proof."),
            HostProfile.of(
                    LINUX_ID,
                    "Linux",
                    "Linux",
                    HostProfile.SupportStatus.CONDITIONAL,
                    false,
                    true,
                    "Host defaults are pending Linux hardware proof.")
    };

    public static HostProfile[] profiles() {
        return PROFILES.clone();
    }

    public static HostProfile defaultProfile() {
        return PROFILES[0];
    }

    public static HostProfile forId(String id) {
        for (HostProfile profile : PROFILES) {
            if (profile.id().equals(id)) {
                return profile;
            }
        }
        return defaultProfile();
    }

    public static HostProfile[] provenProfiles() {
        return profilesWithStatus(HostProfile.SupportStatus.PROVEN);
    }

    public static HostProfile[] conditionalProfiles() {
        return profilesWithStatus(HostProfile.SupportStatus.CONDITIONAL);
    }

    public static CommandPadProfileSet commandPadProfileSetFor(String hostProfileId) {
        requireDefaultMappings(hostProfileId);
        return CommandPadProfileSet.of(DefaultCommandProfiles.matrices());
    }

    public static KeyboardDeckProfile keyboardDeckProfileFor(String hostProfileId) {
        requireDefaultMappings(hostProfileId);
        return KeyboardDeckProfile.defaults();
    }

    public static HostDefaultPreset presetFor(String hostProfileId) {
        HostProfile profile = forId(hostProfileId);
        if (!profile.presetMappingsAvailable()) {
            throw new IllegalArgumentException("host preset mappings are unavailable for "
                    + profile.displayName());
        }
        return HostDefaultPreset.of(profile,
                CommandPadProfileSet.of(DefaultCommandProfiles.matrices()),
                keyboardDeckPresetFor(profile.id()),
                caveatFor(profile));
    }

    public static HostDefaultPreset[] presets() {
        HostDefaultPreset[] presets = new HostDefaultPreset[PROFILES.length];
        for (int i = 0; i < PROFILES.length; i++) {
            presets[i] = presetFor(PROFILES[i].id());
        }
        return presets;
    }

    public static KeyboardDeckProfile keyboardDeckPresetFor(String hostProfileId) {
        HostProfile profile = forId(hostProfileId);
        if (profile.id().equals(WINDOWS_ID)) {
            return KeyboardDeckProfile.defaults()
                    .withAction(KeyboardDeckDefaults.KEY_CMD, KeyboardDeckSlot.NORMAL,
                            shortcut("Win", HidReports.MOD_LEFT_GUI, 0))
                    .withAction(KeyboardDeckDefaults.KEY_CMD, KeyboardDeckSlot.FN,
                            shortcut("Win", HidReports.MOD_LEFT_GUI, 0))
                    .withAction(KeyboardDeckDefaults.KEY_COPY, KeyboardDeckSlot.NORMAL,
                            shortcut("Ctrl+C", HidReports.MOD_LEFT_CTRL, HidReports.KEY_C))
                    .withAction(KeyboardDeckDefaults.KEY_PASTE, KeyboardDeckSlot.NORMAL,
                            shortcut("Ctrl+V", HidReports.MOD_LEFT_CTRL, HidReports.KEY_V))
                    .withAction(KeyboardDeckDefaults.KEY_COPY, KeyboardDeckSlot.FN,
                            shortcut("Ctrl+X", HidReports.MOD_LEFT_CTRL, HidUsage.KEY_X))
                    .withAction(KeyboardDeckDefaults.KEY_PASTE, KeyboardDeckSlot.FN,
                            shortcut("Ctrl+Shift+V",
                                    HidReports.MOD_LEFT_CTRL | HidReports.MOD_LEFT_SHIFT,
                                    HidReports.KEY_V))
                    .withAction(KeyboardDeckDefaults.KEY_ENTER, KeyboardDeckSlot.FN,
                            shortcut("Ctrl+Enter", HidReports.MOD_LEFT_CTRL, HidUsage.KEY_ENTER))
                    .withAction(KeyboardDeckDefaults.KEY_SPACE, KeyboardDeckSlot.FN,
                            shortcut("Alt+Tab", HidReports.MOD_LEFT_ALT, HidUsage.KEY_TAB))
                    .withAction(KeyboardDeckDefaults.KEY_MIC, KeyboardDeckSlot.FN,
                            shortcut("Win+Space", HidReports.MOD_LEFT_GUI, HidUsage.KEY_SPACE));
        }
        if (profile.id().equals(LINUX_ID)) {
            return KeyboardDeckProfile.defaults()
                    .withAction(KeyboardDeckDefaults.KEY_CMD, KeyboardDeckSlot.NORMAL,
                            shortcut("Meta", HidReports.MOD_LEFT_GUI, 0))
                    .withAction(KeyboardDeckDefaults.KEY_CMD, KeyboardDeckSlot.FN,
                            shortcut("Meta", HidReports.MOD_LEFT_GUI, 0))
                    .withAction(KeyboardDeckDefaults.KEY_COPY, KeyboardDeckSlot.NORMAL,
                            shortcut("Ctrl+C", HidReports.MOD_LEFT_CTRL, HidReports.KEY_C))
                    .withAction(KeyboardDeckDefaults.KEY_PASTE, KeyboardDeckSlot.NORMAL,
                            shortcut("Ctrl+V", HidReports.MOD_LEFT_CTRL, HidReports.KEY_V))
                    .withAction(KeyboardDeckDefaults.KEY_COPY, KeyboardDeckSlot.FN,
                            shortcut("Ctrl+X", HidReports.MOD_LEFT_CTRL, HidUsage.KEY_X))
                    .withAction(KeyboardDeckDefaults.KEY_PASTE, KeyboardDeckSlot.FN,
                            shortcut("Ctrl+Shift+V",
                                    HidReports.MOD_LEFT_CTRL | HidReports.MOD_LEFT_SHIFT,
                                    HidReports.KEY_V))
                    .withAction(KeyboardDeckDefaults.KEY_ENTER, KeyboardDeckSlot.FN,
                            shortcut("Ctrl+Enter", HidReports.MOD_LEFT_CTRL, HidUsage.KEY_ENTER))
                    .withAction(KeyboardDeckDefaults.KEY_MIC, KeyboardDeckSlot.FN,
                            shortcut("Ctrl+Space", HidReports.MOD_LEFT_CTRL, HidUsage.KEY_SPACE));
        }
        return KeyboardDeckProfile.defaults();
    }

    private static void requireDefaultMappings(String hostProfileId) {
        HostProfile profile = forId(hostProfileId);
        if (!profile.defaultMappingsAvailable()) {
            throw new IllegalArgumentException(
                    "host defaults are conditional for " + profile.displayName());
        }
    }

    private static KeyboardDeckAction shortcut(String label, int modifier, int usage) {
        return KeyboardDeckAction.keyboardShortcut(label, modifier, usage);
    }

    private static String caveatFor(HostProfile profile) {
        if (profile.proven()) {
            return profile.proofNote();
        }
        return profile.proofNote() + " Preset is editable and must not be promoted as proven.";
    }

    private static HostProfile[] profilesWithStatus(HostProfile.SupportStatus status) {
        int count = 0;
        for (HostProfile profile : PROFILES) {
            if (profile.supportStatus() == status) {
                count++;
            }
        }
        HostProfile[] result = new HostProfile[count];
        int index = 0;
        for (HostProfile profile : PROFILES) {
            if (profile.supportStatus() == status) {
                result[index] = profile;
                index++;
            }
        }
        return result;
    }

    private HostProfileDefaults() {
    }
}
