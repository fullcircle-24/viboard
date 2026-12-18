package dev.viboard.app.ui.main;

/** Visual motion only. Coordinates are in sphere radii and seconds. */
final class BallRotation {
    static final int POINTS = 2800;
    private static final float[] SURFACE = createSurface();
    private double a = 1, b, c, d;
    private float vx, vy;
    private float glideMs = 148;

    void setGlide(float ms) {
        glideMs = ms;
    }
    private long lastTouch;
    private long frame;

    private static float[] createSurface() {
        float[] result = new float[POINTS * 3];
        // Equal area sampling avoids a cluster at the rotation poles.
        double step = Math.PI * (3 - Math.sqrt(5));
        for (int i = 0; i < POINTS; i++) {
            double y = 1 - (i + .5) * 2 / POINTS;
            double ring = Math.sqrt(1 - y * y);
            result[i * 3] = (float) (Math.cos(i * step) * ring);
            result[i * 3 + 1] = (float) y;
            result[i * 3 + 2] = (float) (Math.sin(i * step) * ring);
        }
        return result;
    }

    void stop() {
        vx = vy = 0;
        lastTouch = frame = 0;
    }

    void drag(float dx, float dy, long ms) {
        rotate(dx, dy);
        long elapsed = ms - lastTouch;
        float blend = lastTouch == 0 || elapsed > 80 ? 1f : .48f;
        float dt = (blend == 1f ? 16 : Math.max(5, elapsed)) * .001f;
        vx += (dx / dt - vx) * blend;
        vy += (dy / dt - vy) * blend;
        lastTouch = ms;
    }

    boolean release(long ms) {
        float speed = (float) Math.hypot(vx, vy);
        if (glideMs <= 0 || speed < .36f || ms - lastTouch > 65) {
            stop();
            return false;
        }
        float gain = Math.min(.55f, 5.8f / speed) * (1 - (ms - lastTouch) / 65f);
        gain *= Math.min(1f, speed / 3f);
        vx *= gain;
        vy *= gain;
        frame = ms;
        return true;
    }

    boolean advance(long ms) {
        if (frame == 0 || glideMs <= 0) {
            return false;
        }
        float decay = (float) Math.exp(-Math.max(0L, ms - frame) / (double) glideMs);
        frame = ms;
        float step = (1 - decay) * glideMs * .001f;
        rotate(vx * step, vy * step);
        vx *= decay;
        vy *= decay;
        if (vx * vx + vy * vy < .0016f) {
            stop();
            return false;
        }
        return true;
    }

    private void rotate(float dx, float dy) {
        double angle = Math.hypot(dx, dy);
        if (angle < 1e-7) {
            return;
        }
        double t = Math.sin(angle * .5) / angle;
        double w = Math.cos(angle * .5);
        double x = -dy * t;
        double y = dx * t;
        double na = w * a - x * b - y * c;
        double nb = w * b + x * a + y * d;
        double nc = w * c - x * d + y * a;
        d = w * d + x * c - y * b;
        a = na;
        b = nb;
        c = nc;
    }

    void project(float radius, float[][] points, int[] counts, float[][] marks, int[] strokes) {
        float xx = (float) (1 - 2 * (c*c + d*d));
        float xy = (float) (2 * (b*c - a*d));
        float xz = (float) (2 * (b*d + a*c));
        float yx = (float) (2 * (b*c + a*d));
        float yy = (float) (1 - 2 * (b*b + d*d));
        float yz = (float) (2 * (c*d - a*b));
        float zx = (float) (2 * (b*d - a*c));
        float zy = (float) (2 * (c*d + a*b));
        float zz = (float) (1 - 2 * (b*b + c*c));
        java.util.Arrays.fill(counts, 0);
        java.util.Arrays.fill(strokes, 0);
        for (int i = 0; i < SURFACE.length; i += 3) {
            float x = SURFACE[i], y = SURFACE[i + 1], z = SURFACE[i + 2];
            float depth = zx*x + zy*y + zz*z;
            if (depth < .16f) {
                continue;
            }
            int band = Math.min(counts.length - 1, (int) (depth * counts.length));
            float[] batch = points[band];
            batch[counts[band]++] = (xx*x + xy*y + xz*z) * radius;
            batch[counts[band]++] = (yx*x + yy*y + yz*z) * radius;
        }
        for (int i = 0; i < ENGRAVING.length; i += 6) {
            float x = ENGRAVING[i], y = ENGRAVING[i + 1], z = ENGRAVING[i + 2];
            float depth = zx*x + zy*y + zz*z;
            if (depth < .28f) {
                continue;
            }
            int band = Math.min(strokes.length - 1, (int) (depth * strokes.length));
            float[] batch = marks[band];
            batch[strokes[band]++] = (xx*x + xy*y + xz*z) * radius;
            batch[strokes[band]++] = (yx*x + yy*y + yz*z) * radius;
            x = ENGRAVING[i + 3];
            y = ENGRAVING[i + 4];
            z = ENGRAVING[i + 5];
            batch[strokes[band]++] = (xx*x + xy*y + xz*z) * radius;
            batch[strokes[band]++] = (yx*x + yy*y + yz*z) * radius;
        }
    }

    private static final float[] ENGRAVING = engraving();

    // Alternating groups of three machined grooves give the eye a rolling reference.
    private static float[] engraving() {
        float[] lines = new float[9 * 12 * 3 * 6];
        int n = 0;
        for (int row = -4; row <= 4; row++) {
            double latitude = row * .343;
            int around = (int) Math.round(12 * Math.cos(latitude));
            for (int col = 0; col < around; col++) {
                double longitude = (col + .23 + (row & 1) * .5) * Math.PI * 2 / around;
                for (int groove = -1; groove <= 1; groove++) {
                    double theta = latitude + groove * .045;
                    for (int end = -1; end <= 1; end += 2) {
                        double phi = longitude + end * (groove == 0 ? .057 : .038) / Math.cos(theta);
                        double x = Math.sin(phi) * Math.cos(theta);
                        double y = Math.sin(theta);
                        lines[n++] = (float) (x * .94 - y * .341);
                        lines[n++] = (float) (x * .341 + y * .94);
                        lines[n++] = (float) (Math.cos(phi) * Math.cos(theta));
                    }
                }
            }
        }
        return java.util.Arrays.copyOf(lines, n);
    }
}
