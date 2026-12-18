package dev.viboard.app.profile;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class ToolProfilePersistence {
    private static final String KEY_ORDER = "profile_order";
    private static final String KEY_ENABLED = "profile_enabled";
    private static final String KEY_DEFAULT = "profile_default";
    private static final String SEPARATOR = ",";

    interface Preferences {
        String getString(String key, String defaultValue);

        Editor edit();
    }

    interface Editor {
        Editor putString(String key, String value);

        boolean commit();

        void apply();
    }

    static ToolProfileSet load(Preferences preferences) {
        ToolProfileSet defaults = ToolProfileDefaults.profileSet();
        String order = preferences.getString(KEY_ORDER, joinIds(defaults.profiles()));
        String enabled = preferences.getString(KEY_ENABLED, joinIds(defaults.enabledProfiles()));
        String defaultId = preferences.getString(KEY_DEFAULT, defaults.launchProfile().id());
        return fromStoredValues(order, enabled, defaultId);
    }

    static boolean save(Preferences preferences, ToolProfileSet profileSet) {
        ToolProfileSet safeSet = profileSet == null ? ToolProfileDefaults.profileSet() : profileSet;
        return preferences.edit()
                .putString(KEY_ORDER, joinIds(safeSet.profiles()))
                .putString(KEY_ENABLED, joinIds(safeSet.enabledProfiles()))
                .putString(KEY_DEFAULT, safeSet.launchProfile().id())
                .commit();
    }

    private static ToolProfileSet fromStoredValues(String order, String enabled, String defaultId) {
        Set<String> enabledIds = new HashSet<>();
        for (String id : splitIds(enabled)) {
            if (isKnownId(id)) {
                enabledIds.add(id);
            }
        }
        List<ToolProfile> profiles = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String id : splitIds(order)) {
            addProfile(id, enabledIds, defaultId, profiles, seen);
        }
        for (ToolProfile profile : ToolProfileDefaults.profiles()) {
            addProfile(profile.id(), enabledIds, defaultId, profiles, seen);
        }
        return ToolProfileSet.of(profiles.toArray(new ToolProfile[0]));
    }

    private static void addProfile(
            String id,
            Set<String> enabledIds,
            String defaultId,
            List<ToolProfile> profiles,
            Set<String> seen) {
        if (!isKnownId(id) || seen.contains(id)) {
            return;
        }
        seen.add(id);
        ToolProfile base = ToolProfileDefaults.forId(id);
        profiles.add(base
                .withEnabled(enabledIds.contains(id))
                .withDefaultOnLaunch(id.equals(defaultId)));
    }

    private static String joinIds(ToolProfile[] profiles) {
        StringBuilder builder = new StringBuilder();
        for (ToolProfile profile : profiles) {
            if (builder.length() > 0) {
                builder.append(SEPARATOR);
            }
            builder.append(profile.id());
        }
        return builder.toString();
    }

    private static String[] splitIds(String value) {
        if (value == null || value.trim().length() == 0) {
            return new String[0];
        }
        return value.split(SEPARATOR);
    }

    private static boolean isKnownId(String id) {
        return id != null && ToolProfileDefaults.forId(id).id().equals(id);
    }

    private ToolProfilePersistence() {
    }
}
