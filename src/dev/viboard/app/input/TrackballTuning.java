package dev.viboard.app.input;

/** Percentages except for vibration, which selects a platform-supported effect. */
public final class TrackballTuning {
    public static final TrackballTuning DEFAULTS = new TrackballTuning(100, 100, 50, 2);
    public final int sensitivity;
    public final int acceleration;
    public final int damping;
    public final int vibration;

    public TrackballTuning(int sensitivity, int acceleration, int damping, int vibration) {
        this.sensitivity = Math.max(40, Math.min(200, sensitivity));
        this.acceleration = Math.max(0, Math.min(200, acceleration));
        this.damping = Math.max(0, Math.min(100, damping));
        this.vibration = Math.max(0, Math.min(3, vibration));
    }

    public float glideMillis() {
        return 148f * (100 - damping) / 50f;
    }
}
