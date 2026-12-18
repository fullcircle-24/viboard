package dev.viboard.app.bluetooth;

import static android.bluetooth.BluetoothProfile.STATE_CONNECTED;
import static android.bluetooth.BluetoothProfile.STATE_CONNECTING;
import static android.bluetooth.BluetoothProfile.STATE_DISCONNECTED;
import static android.bluetooth.BluetoothProfile.STATE_DISCONNECTING;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.TreeMap;

public final class HidHostSessionProbe implements HidHostSession.Transport<String> {
    private final List<String> calls = new ArrayList<>();
    private final Map<String, Integer> states = new HashMap<>();
    private final TreeMap<Long, List<Runnable>> timers = new TreeMap<>();
    private long now;
    private int rejections;
    private ConnectionState shown;
    private final HidHostSession<String> session = new HidHostSession<>(this, name -> name,
            state -> shown = state, (task, ms) -> timers.computeIfAbsent(now + ms,
                    ignored -> new ArrayList<>()).add(task), () -> now);

    public static void main(String[] args) {
        new HidHostSessionProbe().handoff();
        new HidHostSessionProbe().inbound();
        new HidHostSessionProbe().timeout();
        new HidHostSessionProbe().lostCallback();
        new HidHostSessionProbe().busyProfile();
        new HidHostSessionProbe().cancel();
        System.out.println("HidHostSessionProbe passed");
    }

    private void handoff() {
        event("Linux", STATE_CONNECTED);
        session.select("Mac");
        event("Linux", STATE_DISCONNECTING);
        check(session.active() == null && !shown.canSendReports() && calls.equals(List.of("-Linux")));
        event("Linux", STATE_DISCONNECTED);
        event("Linux", STATE_CONNECTING);
        event("Linux", STATE_CONNECTED);
        event("Linux", STATE_DISCONNECTED);
        check(calls.equals(List.of("-Linux", "+Mac", "-Linux")) && session.busy());
        event("Mac", STATE_CONNECTED);
        event("Linux", STATE_DISCONNECTING);
        event("Linux", STATE_DISCONNECTED);
        advance(16000);
        check("Mac".equals(session.active()) && shown.canSendReports() && !session.busy());
    }

    private void inbound() {
        event("Linux", STATE_CONNECTING);
        event("Linux", STATE_DISCONNECTED);
        check(!session.busy() && !shown.canSendReports());
        event("Linux", STATE_CONNECTING);
        advance(13000);
        check(!session.busy() && calls.equals(List.of("-Linux")));
        event("Linux", STATE_CONNECTING);
        session.select("Mac");
        event("Linux", STATE_DISCONNECTED);
        check(calls.get(calls.size() - 1).equals("+Mac"));
        event("Mac", STATE_CONNECTED);
        advance(15000);
        check("Mac".equals(session.active()));
    }

    private void timeout() {
        event("Linux", STATE_CONNECTED);
        session.select("Mac");
        advance(3500);
        check(!shown.canSendReports() && !session.busy() && !calls.contains("+Mac"));
        check("Mac".equals(session.last()));
        states.put("Linux", STATE_DISCONNECTED);
        session.select("Mac");
        check(calls.contains("+Mac"));
        advance(12500);
        check(!session.busy() && !shown.canSendReports());
    }

    private void lostCallback() {
        event("Linux", STATE_CONNECTED);
        session.select("Mac");
        states.put("Linux", STATE_DISCONNECTED);
        advance(1600);
        check(calls.equals(List.of("-Linux", "+Mac")));
        states.put("Mac", STATE_CONNECTED);
        advance(12500);
        check("Mac".equals(session.active()) && shown.canSendReports());
    }

    private void busyProfile() {
        event("Linux", STATE_CONNECTED);
        session.select("Other");
        session.select("Mac");
        rejections = 1;
        event("Linux", STATE_DISCONNECTED);
        advance(600);
        check(calls.equals(List.of("-Linux", "+Mac", "+Mac")));
        event("Mac", STATE_CONNECTED);
        session.disconnect();
        event("Mac", STATE_DISCONNECTED);
        advance(20000);
        check(!session.busy() && !shown.canSendReports());
    }

    private void cancel() {
        event("Linux", STATE_CONNECTED);
        session.select("Mac");
        rejections = 1;
        event("Linux", STATE_DISCONNECTED);
        session.reset();
        advance(20000);
        check(calls.equals(List.of("-Linux", "+Mac")) && !session.busy() && session.active() == null);
    }

    private void advance(long ms) {
        long end = now + ms;
        while (!timers.isEmpty() && timers.firstKey() <= end) {
            now = timers.firstKey();
            timers.pollFirstEntry().getValue().forEach(Runnable::run);
        }
        now = end;
    }

    private void event(String host, int state) {
        states.put(host, state);
        session.onState(host, state);
    }

    @Override public boolean connect(String host) {
        calls.add("+" + host);
        if (rejections == 0) return true;
        rejections--;
        return false;
    }

    @Override public boolean disconnect(String host) {
        calls.add("-" + host);
        return true;
    }

    @Override public int state(String host) { return states.getOrDefault(host, STATE_DISCONNECTED); }

    private void check(boolean ok) {
        if (!ok) throw new AssertionError(calls + " @ " + now + " " + shown.statusText());
    }
}
