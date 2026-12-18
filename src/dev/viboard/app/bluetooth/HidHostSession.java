package dev.viboard.app.bluetooth;

import android.bluetooth.BluetoothProfile;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.LongSupplier;

/** One HID link at a time. All callbacks, host selections and timeouts run on the main thread. */
final class HidHostSession<T> {
    private static final long JOIN_MS = 12000;
    private static final long LEAVE_MS = 1500;
    private static final long TARGET_GUARD_MS = 15000;

    interface Transport<T> {
        boolean connect(T host);
        boolean disconnect(T host);
        int state(T host);
    }

    private final Transport<T> transport;
    private final Function<T, String> label;
    private final Consumer<ConnectionState> publish;
    private final BiConsumer<Runnable, Long> delay;
    private final LongSupplier elapsed;

    private T active;
    private T joining;
    private T leaving;
    private T next;
    // A failed disconnect must not silently make the old link eligible for input again.
    private T unconfirmed;
    private T last;
    private T preferred;
    private long guardUntil;
    private int generation;

    HidHostSession(Transport<T> transport, Function<T, String> label, Consumer<ConnectionState> publish,
            BiConsumer<Runnable, Long> delay, LongSupplier elapsed) {
        this.transport = transport;
        this.label = label;
        this.publish = publish;
        this.delay = delay;
        this.elapsed = elapsed;
    }

    T active() { return active; }
    T last() { return last; }
    boolean busy() { return joining != null || leaving != null; }

    void reset() {
        generation++;
        active = joining = leaving = next = unconfirmed = preferred = null;
        guardUntil = 0;
    }

    /** Called after the keyboard and mouse have released their buttons on the old link. */
    void select(T target) {
        if (target.equals(active) || target.equals(joining) || target.equals(next)) return;
        last = preferred = target;
        guardUntil = elapsed.getAsLong() + TARGET_GUARD_MS;
        if (unconfirmed != null) {
            T old = unconfirmed;
            unconfirmed = null;
            if (state(old) == BluetoothProfile.STATE_DISCONNECTED) {
                join(target, true, true);
            } else if (target.equals(old) && state(old) == BluetoothProfile.STATE_CONNECTED) {
                connected(old);
            } else {
                leave(old, target, true);
            }
        } else if (leaving != null) {
            next = target;
            publish.accept(ConnectionState.connecting(label.apply(target)));
        } else if (active != null || joining != null) {
            leave(active != null ? active : joining, target, true);
        } else {
            join(target, true, false);
        }
    }

    void disconnect() {
        preferred = null;
        next = null;
        if (active != null || joining != null) leave(active != null ? active : joining, null, true);
    }

    private void leave(T old, T target, boolean request) {
        joining = active = null;
        leaving = old;
        next = target;
        int token = ++generation;
        publish.accept(target == null ? ConnectionState.disconnecting(label.apply(old))
                : ConnectionState.connecting(label.apply(target)));
        if (request && !disconnectSafely(old) && state(old) == BluetoothProfile.STATE_DISCONNECTED) {
            if (token == generation) detached(old);
            return;
        }
        checkLeave(old, token, true);
    }

    private void checkLeave(T old, int token, boolean retry) {
        delay.accept(() -> {
            if (token != generation) return;
            // A timeout by itself is not proof that the previous computer released HID.
            if (state(old) == BluetoothProfile.STATE_DISCONNECTED) {
                detached(old);
            } else if (retry) {
                disconnectSafely(old);
                checkLeave(old, token, false);
            } else {
                generation++;
                unconfirmed = old;
                leaving = next = null;
                publish.accept(ConnectionState.switchFailed());
            }
        }, LEAVE_MS);
    }

    private void join(T target, boolean request, boolean retry) {
        int token = ++generation;
        joining = target;
        publish.accept(ConnectionState.connecting(label.apply(target)));
        if (request && !connectSafely(target)) {
            if (token != generation) return;
            if (state(target) == BluetoothProfile.STATE_CONNECTED) {
                connected(target);
            } else if (retry) {
                // Some stacks report DISCONNECTED just before the profile is ready to dial again.
                delay.accept(() -> {
                    if (token != generation) return;
                    if (state(target) == BluetoothProfile.STATE_CONNECTED) connected(target);
                    else join(target, true, false);
                }, 450L);
            } else {
                failJoin();
            }
            return;
        }
        delay.accept(() -> {
            if (token != generation) return;
            if (state(target) == BluetoothProfile.STATE_CONNECTED) {
                connected(target);
            } else {
                disconnectSafely(target);
                if (token == generation) failJoin();
            }
        }, JOIN_MS);
    }

    private void failJoin() {
        generation++;
        joining = null;
        publish.accept(ConnectionState.connectFailed());
    }

    void onState(T device, int state) {
        if (device == null) return;
        if (device.equals(unconfirmed)) {
            if (state == BluetoothProfile.STATE_DISCONNECTED) {
                unconfirmed = null;
                publish.accept(ConnectionState.disconnected(label.apply(device)));
            } else if (state == BluetoothProfile.STATE_CONNECTED) {
                disconnectSafely(device);
            }
            return;
        }
        switch (state) {
            case BluetoothProfile.STATE_CONNECTING:
                // A peer may initiate a connection even if connect() was never called locally.
                if (!busy() && active == null && !blocked(device)) join(device, false, false);
                break;
            case BluetoothProfile.STATE_CONNECTED:
                if (device.equals(active)) return;
                if (device.equals(next)) {
                    connected(device);
                } else if (leaving != null || (joining != null && !device.equals(joining))
                        || active != null || blocked(device)) {
                    disconnectSafely(device);
                } else {
                    connected(device);
                }
                break;
            case BluetoothProfile.STATE_DISCONNECTING:
                if (device.equals(active) || device.equals(joining)) leave(device, null, false);
                break;
            case BluetoothProfile.STATE_DISCONNECTED:
                detached(device);
                break;
            default:
                break;
        }
    }

    private boolean blocked(T device) {
        return preferred != null && !preferred.equals(device) && elapsed.getAsLong() < guardUntil;
    }

    private void connected(T device) {
        generation++;
        joining = leaving = next = unconfirmed = null;
        active = last = device;
        publish.accept(ConnectionState.connected(label.apply(device)));
    }

    private void detached(T device) {
        if (!device.equals(leaving) && !device.equals(active) && !device.equals(joining)) return;
        T target = next;
        boolean failed = device.equals(joining);
        generation++;
        active = joining = leaving = next = null;
        if (target != null) {
            join(target, true, true);
        } else {
            if (!failed) preferred = null;
            publish.accept(failed ? ConnectionState.connectFailed()
                    : ConnectionState.disconnected(label.apply(device)));
        }
    }

    private boolean connectSafely(T device) {
        try {
            return transport.connect(device);
        } catch (SecurityException unavailable) {
            return false;
        }
    }

    private boolean disconnectSafely(T device) {
        try {
            return transport.disconnect(device);
        } catch (SecurityException unavailable) {
            return false;
        }
    }

    private int state(T device) {
        try {
            return transport.state(device);
        } catch (SecurityException unavailable) {
            return -1;
        }
    }
}
