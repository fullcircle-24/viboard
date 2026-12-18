package dev.viboard.app.input;

/** Velocity and uninterrupted travel are measured in the home layout's design units. */
final class PointerGain {
    private static final float PRECISION = .64f;
    private static final float FULL_TRAVEL = 198f;
    private static final float RAMP_START = 18f;
    private static final float MAX_BOOST = 3.05f;
    private static final float SPEED_LIMIT = 4.6f; // HID counts per millisecond
    private static final float MAX_STEP = 78f;

    private TrackballTuning tuning = TrackballTuning.DEFAULTS;
    private long lastMs;
    private float speed;
    private float travel;
    private float previousX;
    private float previousY;
    private float remainderX;
    private float remainderY;

    void configure(TrackballTuning tuning) {
        this.tuning = tuning;
    }

    void reset(long ms) {
        lastMs = ms;
        speed = travel = previousX = previousY = remainderX = remainderY = 0;
    }

    float sample(float dx, float dy, long ms) {
        float distance = (float) Math.hypot(dx, dy);
        long dt = Math.max(1, ms - lastMs);
        if (distance < .001f) {
            return PRECISION;
        }
        boolean reversal = previousX * dx + previousY * dy < 0;
        if (dt > 90 || reversal) {
            reset(ms);
        }
        float instant = distance / dt;
        if (travel == 0 || instant < speed) {
            // Brake immediately when the user slows to acquire a target.
            speed = instant;
        } else {
            speed += (instant - speed) * (1f - (float) Math.exp(-dt / 23f));
        }
        lastMs = ms;
        previousX = dx;
        previousY = dy;
        float start = travel;
        travel = Math.min(FULL_TRAVEL, travel + distance);
        float ramp = start >= FULL_TRAVEL ? 1f
                : (integral(start + distance) - integral(start)) / distance;
        float accel = tuning.acceleration * .01f;
        float boost = .5f * smooth(.14f, .62f, speed)
                + MAX_BOOST * smooth(.38f, 1.56f, speed) * ramp;
        float factor = (PRECISION + accel * boost) * (tuning.sensitivity * .01f);

        // Approach the limit smoothly along the motion vector. Discard excess speed
        // instead of queuing displacement after the finger has already stopped.
        float requested = distance * factor;
        float brake = 1f + (50 - tuning.damping) * .007f;
        float limit = Math.min(MAX_STEP, SPEED_LIMIT * dt) * brake;
        float knee = limit * .66f;
        if (requested <= knee) {
            return factor;
        }
        float headroom = limit - knee;
        return (knee + headroom * (1f - (float) Math.exp((knee - requested) / headroom))) / distance;
    }

    int x(float amount) {
        amount += remainderX;
        int whole = Math.round(amount);
        remainderX = amount - whole;
        return whole;
    }

    int y(float amount) {
        amount += remainderY;
        int whole = Math.round(amount);
        remainderY = amount - whole;
        return whole;
    }

    private static float smooth(float low, float high, float value) {
        float t = Math.max(0, Math.min(1, (value - low) / (high - low)));
        return t * t * (3 - 2 * t);
    }

    // Integrate smoothstep across each sample so batching does not skip the slow start.
    private static float integral(float distance) {
        float span = FULL_TRAVEL - RAMP_START;
        if (distance >= FULL_TRAVEL) {
            return span * .5f + distance - FULL_TRAVEL;
        }
        float t = Math.max(0, (distance - RAMP_START) / span);
        return span * t * t * t * (1 - .5f * t);
    }
}
