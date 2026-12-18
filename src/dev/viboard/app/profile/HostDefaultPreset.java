package dev.viboard.app.profile;

public final class HostDefaultPreset {
    private final HostProfile hostProfile;
    private final CommandPadProfileSet commandPadProfileSet;
    private final KeyboardDeckProfile keyboardDeckProfile;
    private final String caveat;

    private HostDefaultPreset(
            HostProfile hostProfile,
            CommandPadProfileSet commandPadProfileSet,
            KeyboardDeckProfile keyboardDeckProfile,
            String caveat) {
        if (hostProfile == null) {
            throw new IllegalArgumentException("hostProfile must not be null");
        }
        this.hostProfile = hostProfile;
        this.commandPadProfileSet = commandPadProfileSet == null
                ? CommandPadProfileSet.defaults()
                : commandPadProfileSet;
        this.keyboardDeckProfile = keyboardDeckProfile == null
                ? KeyboardDeckProfile.defaults()
                : keyboardDeckProfile;
        this.caveat = requireCaveat(caveat);
    }

    public static HostDefaultPreset of(
            HostProfile hostProfile,
            CommandPadProfileSet commandPadProfileSet,
            KeyboardDeckProfile keyboardDeckProfile,
            String caveat) {
        return new HostDefaultPreset(hostProfile, commandPadProfileSet, keyboardDeckProfile, caveat);
    }

    public HostProfile hostProfile() {
        return hostProfile;
    }

    public CommandPadProfileSet commandPadProfileSet() {
        return commandPadProfileSet;
    }

    public KeyboardDeckProfile keyboardDeckProfile() {
        return keyboardDeckProfile;
    }

    public boolean proven() {
        return hostProfile.proven();
    }

    public boolean conditional() {
        return !proven();
    }

    public String caveat() {
        return caveat;
    }

    private static String requireCaveat(String value) {
        if (value == null || value.trim().length() == 0) {
            throw new IllegalArgumentException("caveat must not be empty");
        }
        return value.trim();
    }
}
