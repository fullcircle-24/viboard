package dev.viboard.app;

import dev.viboard.app.bluetooth.ConnectionState.Kind;

/** One automatic recovery per foreground visit or successful HID registration. */
final class HidRegistrationRecovery {
    private boolean retried;

    void onResume() { retried = false; }
    void onRegistered() { retried = false; }

    boolean needsRestore(Kind kind, boolean registered) {
        if (registered) return false;
        // A phone may return from system Bluetooth settings with no service or no registration.
        return kind == Kind.IDLE || kind == Kind.BLUETOOTH_OFF
                || (kind == Kind.DISCONNECTED && !retried);
    }

    boolean begin(Kind kind, boolean registered) {
        // Permission callbacks also use this path. Never overlap an outstanding request
        // or replace a late profile callback after a timeout.
        if (registered) return false;
        if (kind == Kind.PERMISSION_REQUIRED || kind == Kind.PERMISSION_DENIED) return true;
        if (!needsRestore(kind, false)) return false;
        if (kind == Kind.DISCONNECTED) retried = true;
        return true;
    }
}
