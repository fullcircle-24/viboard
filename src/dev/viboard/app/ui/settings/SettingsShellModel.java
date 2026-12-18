package dev.viboard.app.ui.settings;

import dev.viboard.app.ReleaseFeatureFlags;

public final class SettingsShellModel {
    public enum Tab { DEVICE, KEYS, TRACKBALL, APP }

    public static Tab defaultTab() {
        return Tab.DEVICE;
    }

    public static Tab[] visibleTabs() {
        if (ReleaseFeatureFlags.SHOW_TRACKBALL_SETTINGS) {
            return Tab.values();
        }
        return new Tab[] {Tab.DEVICE, Tab.KEYS, Tab.APP};
    }

    public static boolean isTabVisible(Tab tab) {
        if (tab == null) return false;
        for (Tab visible : visibleTabs()) {
            if (visible == tab) {
                return true;
            }
        }
        return false;
    }

    private SettingsShellModel() {
    }
}
