package dev.viboard.app.ui.main;

final class ControlButtonStateRules {
    static boolean actionHighlight(int icon, boolean send, boolean enabled, boolean degraded) {
        return (icon == ControlButtonView.ICON_MIC || send) && enabled && !degraded;
    }

    static boolean selectedGlowActive(boolean selectedVisual, int iconKind) {
        return selectedVisual && iconKind != ControlButtonView.ICON_HOLD;
    }

    private ControlButtonStateRules() {
    }
}
