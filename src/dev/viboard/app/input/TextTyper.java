package dev.viboard.app.input;

import dev.viboard.app.hid.HidUsage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class TextTyper {
    private static final int HID_REPORT_DELAY_MS = 35;

    public interface KeyEmitter {
        boolean send(int modifier, int usage);
    }

    private final TextSendStrategy strategy = TextSendStrategy.instance();
    private final int interReportDelayMillis;

    public TextTyper() {
        this(0);
    }

    public TextTyper(int interReportDelayMillis) {
        if (interReportDelayMillis < 0) {
            throw new IllegalArgumentException("interReportDelayMillis must be >= 0.");
        }
        this.interReportDelayMillis = interReportDelayMillis;
    }

    public static TextTyper hidPaced() {
        return new TextTyper(HID_REPORT_DELAY_MS);
    }

    private void requireSupported(String text) {
        if (!strategy.isPrintableAscii(text)) {
            throw new IllegalArgumentException("TextTyper supports printable ASCII, tab, and line breaks only.");
        }
    }

    public List<HidUsage.KeyStroke> keystrokesFor(String text) {
        requireSupported(text);
        List<HidUsage.KeyStroke> strokes = new ArrayList<>();
        for (int i = 0; i < text.length(); i++) {
            strokes.add(HidUsage.usAscii(text.charAt(i)));
        }
        return Collections.unmodifiableList(strokes);
    }

    public int reportCountFor(String text) {
        int warmUpReportCount = interReportDelayMillis == 0 ? 0 : 2;
        requireSupported(text);
        return warmUpReportCount + text.length() * 2;
    }

    public boolean type(String text, KeyEmitter emitter) {
        if (emitter == null) {
            throw new IllegalArgumentException("KeyEmitter is required.");
        }
        requireSupported(text);
        if (!warmUpKeyboard(emitter)) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            HidUsage.KeyStroke stroke = HidUsage.usAscii(text.charAt(i));
            boolean pressed = emitter.send(stroke.modifier(), stroke.usage());
            boolean pressHeld = pressed && pauseBetweenReports();
            boolean released = releaseKey(emitter);
            if (!pressed || !pressHeld || !released) {
                return false;
            }
            if (!pauseBetweenReports()) {
                return false;
            }
        }
        return true;
    }

    private boolean warmUpKeyboard(KeyEmitter emitter) {
        if (interReportDelayMillis == 0) {
            return true;
        }
        return releaseKey(emitter) && pauseBetweenReports()
                && releaseKey(emitter) && pauseBetweenReports();
    }

    private boolean releaseKey(KeyEmitter emitter) {
        for (int attempt = 0; attempt < 3; attempt++) {
            if (emitter.send(0, 0)) {
                return true;
            }
        }
        return false;
    }

    private boolean pauseBetweenReports() {
        if (interReportDelayMillis == 0) {
            return true;
        }
        try {
            Thread.sleep(interReportDelayMillis);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}
