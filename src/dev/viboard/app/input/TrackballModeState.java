package dev.viboard.app.input;

import dev.viboard.app.hid.HidMouseSender;

public final class TrackballModeState {
    private Mode mode = Mode.MOVE;
    private boolean selectDragActive;

    public Mode mode() {
        return mode;
    }

    public Mode cycle() {
        switch (mode) {
            case MOVE:
                mode = Mode.SELECT;
                break;
            case SELECT:
            default:
                mode = Mode.MOVE;
                break;
        }
        selectDragActive = false;
        return mode;
    }

    public Output move(int dx, int dy, boolean holdMouseDown) {
        if (holdMouseDown) {
            return Output.mouse(dx, dy, HidMouseSender.BUTTON_LEFT);
        }
        switch (mode) {
            case SELECT:
                selectDragActive = true;
                return Output.mouse(dx, dy, HidMouseSender.BUTTON_LEFT);
            case MOVE:
            default:
                return Output.mouse(dx, dy, 0);
        }
    }

    public Output finishGesture() {
        if (!selectDragActive) {
            return Output.none();
        }
        selectDragActive = false;
        return Output.mouse(0, 0, 0);
    }

    public void cancelGesture() {
        selectDragActive = false;
    }

    public boolean isSelectDragActive() {
        return selectDragActive;
    }

    public enum Mode {
        MOVE("Move"),
        SELECT("Select");

        private final String label;

        Mode(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    public static final class Output {
        public enum Kind {
            NONE,
            MOUSE
        }

        private static final Output NONE = new Output(Kind.NONE, 0, 0, 0, 0);

        private final Kind kind;
        private final int dx;
        private final int dy;
        private final int wheel;
        private final int buttons;

        private Output(Kind kind, int dx, int dy, int wheel, int buttons) {
            this.kind = kind;
            this.dx = dx;
            this.dy = dy;
            this.wheel = wheel;
            this.buttons = buttons;
        }

        static Output none() {
            return NONE;
        }

        static Output mouse(int dx, int dy, int buttons) {
            return new Output(Kind.MOUSE, dx, dy, 0, buttons);
        }

        public Kind kind() {
            return kind;
        }

        public int dx() {
            return dx;
        }

        public int dy() {
            return dy;
        }

        public int wheel() {
            return wheel;
        }

        public int buttons() {
            return buttons;
        }
    }
}
