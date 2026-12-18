package dev.viboard.app.profile;

import java.util.ArrayList;
import java.util.List;

public final class ToolProfileSet {
    private final ToolProfile[] profiles;

    private ToolProfileSet(ToolProfile[] profiles) {
        if (profiles == null || profiles.length == 0) {
            throw new IllegalArgumentException("profiles must not be empty");
        }
        this.profiles = normalize(profiles);
    }

    public static ToolProfileSet of(ToolProfile[] profiles) {
        return new ToolProfileSet(profiles);
    }

    public ToolProfile[] profiles() {
        return profiles.clone();
    }

    public ToolProfile[] enabledProfiles() {
        List<ToolProfile> enabled = new ArrayList<>();
        for (ToolProfile profile : profiles) {
            if (profile.enabled()) {
                enabled.add(profile);
            }
        }
        return enabled.toArray(new ToolProfile[0]);
    }

    public ToolProfile launchProfile() {
        for (ToolProfile profile : profiles) {
            if (profile.enabled() && profile.defaultOnLaunch()) {
                return profile;
            }
        }
        for (ToolProfile profile : profiles) {
            if (profile.enabled()) {
                return profile;
            }
        }
        return profiles[0];
    }

    public ToolProfile profileForId(String id) {
        for (ToolProfile profile : profiles) {
            if (profile.id().equals(id)) {
                return profile;
            }
        }
        return launchProfile();
    }

    public ToolProfile nextEnabledAfter(String currentId) {
        ToolProfile[] enabled = enabledProfiles();
        if (enabled.length == 0) {
            return launchProfile();
        }
        int currentIndex = indexOf(enabled, currentId);
        if (currentIndex < 0) {
            return launchProfile();
        }
        return enabled[(currentIndex + 1) % enabled.length];
    }

    public ToolProfile previousEnabledBefore(String currentId) {
        ToolProfile[] enabled = enabledProfiles();
        if (enabled.length == 0) {
            return launchProfile();
        }
        int currentIndex = indexOf(enabled, currentId);
        if (currentIndex < 0) {
            return launchProfile();
        }
        return enabled[(currentIndex + enabled.length - 1) % enabled.length];
    }

    public ToolProfileSet withProfile(ToolProfile updated) {
        if (updated == null) {
            throw new IllegalArgumentException("updated profile must not be null");
        }
        ToolProfile[] nextProfiles = profiles();
        for (int i = 0; i < nextProfiles.length; i++) {
            if (nextProfiles[i].id().equals(updated.id())) {
                nextProfiles[i] = updated;
                return new ToolProfileSet(nextProfiles);
            }
        }
        throw new IllegalArgumentException("unknown tool profile id " + updated.id());
    }

    public ToolProfileSet withDefaultProfile(String id) {
        ToolProfile[] nextProfiles = profiles();
        boolean found = false;
        for (int i = 0; i < nextProfiles.length; i++) {
            ToolProfile profile = nextProfiles[i];
            boolean selected = profile.id().equals(id);
            found = found || selected;
            nextProfiles[i] = profile.withDefaultOnLaunch(selected);
        }
        if (!found) {
            throw new IllegalArgumentException("unknown tool profile id " + id);
        }
        return new ToolProfileSet(nextProfiles);
    }

    public ToolProfileSet moveProfile(String id, int delta) {
        if (delta == 0) {
            return this;
        }
        ToolProfile[] nextProfiles = profiles();
        int from = indexOf(nextProfiles, id);
        if (from < 0) {
            throw new IllegalArgumentException("unknown tool profile id " + id);
        }
        int to = Math.max(0, Math.min(nextProfiles.length - 1, from + delta));
        if (from == to) {
            return this;
        }
        ToolProfile moved = nextProfiles[from];
        if (from < to) {
            System.arraycopy(nextProfiles, from + 1, nextProfiles, from, to - from);
        } else {
            System.arraycopy(nextProfiles, to, nextProfiles, to + 1, from - to);
        }
        nextProfiles[to] = moved;
        return new ToolProfileSet(nextProfiles);
    }

    private static ToolProfile[] normalize(ToolProfile[] source) {
        ToolProfile[] normalized = source.clone();
        int firstEnabled = -1;
        int defaultIndex = -1;
        for (int i = 0; i < normalized.length; i++) {
            if (normalized[i] == null) {
                throw new IllegalArgumentException("profile must not be null");
            }
            for (int j = i + 1; j < normalized.length; j++) {
                if (normalized[j] != null && normalized[i].id().equals(normalized[j].id())) {
                    throw new IllegalArgumentException("duplicate tool profile id " + normalized[i].id());
                }
            }
            if (normalized[i].enabled() && firstEnabled < 0) {
                firstEnabled = i;
            }
            if (normalized[i].enabled() && normalized[i].defaultOnLaunch() && defaultIndex < 0) {
                defaultIndex = i;
            }
        }
        if (firstEnabled < 0) {
            normalized[0] = normalized[0].withEnabled(true);
            firstEnabled = 0;
        }
        if (defaultIndex < 0) {
            defaultIndex = firstEnabled;
        }
        for (int i = 0; i < normalized.length; i++) {
            normalized[i] = normalized[i].withDefaultOnLaunch(i == defaultIndex);
        }
        return normalized;
    }

    private static int indexOf(ToolProfile[] profiles, String id) {
        for (int i = 0; i < profiles.length; i++) {
            if (profiles[i].id().equals(id)) {
                return i;
            }
        }
        return -1;
    }
}
