package dev.viboard.app.hid;

import dev.viboard.app.input.EdgeGesture;

/** Discrete app zoom and one desktop change, never a persistent modifier. */
public final class GestureShortcut implements KeyboardSendQueue.Operation {
    final int modifier;
    final int usage;
    final int repeats;

    public GestureShortcut(boolean windows, EdgeGesture.Kind kind, int steps) {
        if (steps == 0 || kind == EdgeGesture.Kind.SCROLL) throw new IllegalArgumentException();
        if (kind == EdgeGesture.Kind.DESKTOP) {
            modifier = HidReports.MOD_LEFT_CTRL | (windows ? HidReports.MOD_LEFT_GUI : 0);
            usage = steps > 0 ? HidUsage.KEY_RIGHT : HidUsage.KEY_LEFT;
            repeats = 1;
        } else {
            modifier = windows ? HidReports.MOD_LEFT_CTRL : HidReports.MOD_LEFT_GUI;
            usage = steps > 0 ? HidUsage.KEY_EQUAL : HidUsage.KEY_MINUS;
            repeats = Math.min(EdgeGesture.ZOOM_LIMIT, Math.abs(steps));
        }
    }

    @Override public boolean run(KeyboardSendQueue.Sequence sequence) {
        for (int n = 0; n < repeats; n++) {
            if (!sequence.shortcut(modifier, usage)) return false;
        }
        return true;
    }
}
