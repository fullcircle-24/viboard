package dev.viboard.app.settings;

import dev.viboard.app.profile.CommandPadProfileSet;
import dev.viboard.app.profile.HostDefaultPreset;
import dev.viboard.app.profile.HostProfile;
import dev.viboard.app.profile.HostProfileDefaults;
import dev.viboard.app.profile.KeyboardDeckProfile;
import dev.viboard.app.profile.ToolProfileDefaults;
import dev.viboard.app.profile.ToolProfileSet;

public final class ConfigSchema {
    public static final String FORMAT_ID = "viboard.config";
    public static final int CURRENT_VERSION = 1;
    public static final int MIN_SUPPORTED_VERSION = 1;

    public static final String SECTION_APP = "app";
    public static final String SECTION_TOOL_PROFILES = "tool_profiles";
    public static final String SECTION_COMMAND_PADS = "command_pads";
    public static final String SECTION_KEYBOARD_DECK = "keyboard_deck";
    public static final String SECTION_HOST_PROFILE = "host_profile";

    private static final String[] SECTION_IDS = {
            SECTION_APP,
            SECTION_TOOL_PROFILES,
            SECTION_COMMAND_PADS,
            SECTION_KEYBOARD_DECK,
            SECTION_HOST_PROFILE
    };

    private final int version;
    private final AppSettings appSettings;
    private final ToolProfileSet toolProfiles;
    private final CommandPadProfileSet commandPadProfiles;
    private final KeyboardDeckProfile keyboardDeckProfile;
    private final String hostProfileId;

    private ConfigSchema(
            int version,
            AppSettings appSettings,
            ToolProfileSet toolProfiles,
            CommandPadProfileSet commandPadProfiles,
            KeyboardDeckProfile keyboardDeckProfile,
            String hostProfileId) {
        requireSupportedVersion(version);
        this.version = version;
        this.appSettings = appSettings == null ? AppSettings.defaults() : appSettings;
        this.toolProfiles = toolProfiles == null ? ToolProfileDefaults.profileSet() : toolProfiles;
        this.commandPadProfiles = commandPadProfiles == null
                ? CommandPadProfileSet.defaults()
                : commandPadProfiles;
        this.keyboardDeckProfile = keyboardDeckProfile == null
                ? KeyboardDeckProfile.defaults()
                : keyboardDeckProfile;
        this.hostProfileId = HostProfileDefaults.forId(hostProfileId).id();
    }

    public static ConfigSchema defaults() {
        return snapshot(
                AppSettings.defaults(),
                ToolProfileDefaults.profileSet(),
                CommandPadProfileSet.defaults(),
                KeyboardDeckProfile.defaults(),
                HostProfileDefaults.MACOS_ID);
    }

    public static ConfigSchema snapshot(
            AppSettings appSettings,
            ToolProfileSet toolProfiles,
            CommandPadProfileSet commandPadProfiles,
            KeyboardDeckProfile keyboardDeckProfile,
            String hostProfileId) {
        return of(CURRENT_VERSION, appSettings, toolProfiles,
                commandPadProfiles, keyboardDeckProfile, hostProfileId);
    }

    public static ConfigSchema of(
            int version,
            AppSettings appSettings,
            ToolProfileSet toolProfiles,
            CommandPadProfileSet commandPadProfiles,
            KeyboardDeckProfile keyboardDeckProfile,
            String hostProfileId) {
        return new ConfigSchema(version, appSettings, toolProfiles,
                commandPadProfiles, keyboardDeckProfile, hostProfileId);
    }

    public int version() {
        return version;
    }

    public String formatId() {
        return FORMAT_ID;
    }

    public String formatVersionLabel() {
        return FORMAT_ID + "/v" + version;
    }

    public AppSettings appSettings() {
        return appSettings;
    }

    public ToolProfileSet toolProfiles() {
        return toolProfiles;
    }

    public CommandPadProfileSet commandPadProfiles() {
        return commandPadProfiles;
    }

    public KeyboardDeckProfile keyboardDeckProfile() {
        return keyboardDeckProfile;
    }

    public String hostProfileId() {
        return hostProfileId;
    }

    public HostProfile hostProfile() {
        return HostProfileDefaults.forId(hostProfileId);
    }

    public HostDefaultPreset hostDefaultPreset() {
        return HostProfileDefaults.presetFor(hostProfileId);
    }

    public boolean hostDefaultMappingsAvailable() {
        return hostProfile().defaultMappingsAvailable();
    }

    public boolean hostPresetMappingsAvailable() {
        return hostProfile().presetMappingsAvailable();
    }

    public String hostCaveat() {
        return hostDefaultPreset().caveat();
    }

    public String[] sectionIds() {
        return SECTION_IDS.clone();
    }

    public boolean includesSection(String sectionId) {
        for (String id : SECTION_IDS) {
            if (id.equals(sectionId)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isSupportedVersion(int version) {
        return version >= MIN_SUPPORTED_VERSION && version <= CURRENT_VERSION;
    }

    private static void requireSupportedVersion(int version) {
        if (!isSupportedVersion(version)) {
            throw new IllegalArgumentException("unsupported config schema version " + version);
        }
    }
}
