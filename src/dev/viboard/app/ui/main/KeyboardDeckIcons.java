package dev.viboard.app.ui.main;

public final class KeyboardDeckIcons {
    public static int iconFor(KeyboardDeckLayout.Key key) {
        switch (key) {
            case COPY:
                return ControlButtonView.ICON_COPY;
            case PASTE:
                return ControlButtonView.ICON_PASTE;
            case DELETE:
                return ControlButtonView.ICON_DELETE;
            case FN:
                return ControlButtonView.ICON_FN;
            case ENTER:
                return ControlButtonView.ICON_ENTER;
            case UP:
                return ControlButtonView.ICON_UP;
            case TAB:
                return ControlButtonView.ICON_TAB;
            case LEFT:
                return ControlButtonView.ICON_LEFT;
            case DOWN:
                return ControlButtonView.ICON_DOWN;
            case RIGHT:
                return ControlButtonView.ICON_RIGHT;
            case MIC:
                return ControlButtonView.ICON_MIC;
            case SLASH:
            case CAPS:
                return ControlButtonView.ICON_NONE;
            case ESC:
            case SPACE:
            default:
                return ControlButtonView.ICON_NONE;
        }
    }

    private KeyboardDeckIcons() {
    }
}
