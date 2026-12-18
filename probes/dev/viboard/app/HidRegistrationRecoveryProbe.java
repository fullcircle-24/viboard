package dev.viboard.app;

import dev.viboard.app.bluetooth.ConnectionState.Kind;

public final class HidRegistrationRecoveryProbe {
    public static void main(String[] args) {
        HidRegistrationRecovery r = new HidRegistrationRecovery();
        assert r.begin(Kind.IDLE, false);
        assert r.needsRestore(Kind.DISCONNECTED, false);
        assert !r.begin(Kind.DISCONNECTED, true); // host alone dropped
        assert r.begin(Kind.DISCONNECTED, false);
        assert !r.needsRestore(Kind.DISCONNECTED, false); // no callback loop
        r.onResume();
        assert r.begin(Kind.DISCONNECTED, false);
        r.onRegistered();
        assert r.needsRestore(Kind.DISCONNECTED, false);
        assert !r.begin(Kind.REGISTERED, true); // late success beats the timer
        assert r.begin(Kind.BLUETOOTH_OFF, false);
        for (Kind kind : new Kind[]{Kind.REQUESTING_PROFILE, Kind.PROFILE_TIMEOUT, Kind.PROFILE_READY,
                Kind.HID_UNSUPPORTED, Kind.CONNECTED, Kind.DISCONNECTING, Kind.CONNECTING}) {
            assert !r.begin(kind, false) : kind;
        }
        assert !r.needsRestore(Kind.PERMISSION_DENIED, false);
        assert r.begin(Kind.PERMISSION_REQUIRED, false);
        System.out.println("HidRegistrationRecoveryProbe passed");
    }
}
