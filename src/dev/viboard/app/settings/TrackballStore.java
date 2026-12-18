package dev.viboard.app.settings;

import android.content.Context;
import android.content.SharedPreferences;

import dev.viboard.app.input.TrackballTuning;

public final class TrackballStore {
    private final SharedPreferences prefs;

    public TrackballStore(Context context) {
        prefs = context.getSharedPreferences("viboard_trackball", Context.MODE_PRIVATE);
    }

    public TrackballTuning load() {
        TrackballTuning defaults = TrackballTuning.DEFAULTS;
        return new TrackballTuning(prefs.getInt("sensitivity", defaults.sensitivity),
                prefs.getInt("acceleration", defaults.acceleration),
                prefs.getInt("damping", defaults.damping),
                prefs.getInt("vibration", defaults.vibration));
    }

    public void save(TrackballTuning tuning) {
        prefs.edit().putInt("sensitivity", tuning.sensitivity)
                .putInt("acceleration", tuning.acceleration)
                .putInt("damping", tuning.damping)
                .putInt("vibration", tuning.vibration).apply();
    }
}
