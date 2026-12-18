package dev.viboard.app.hid;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothHidDevice;

import java.util.concurrent.Executor;

/** The worker never looks up a mutable "current host" during a send. */
public final class HidKeyboardSender {
    private final KeyboardSendQueue queue;
    private Link link;
    private boolean disconnecting;
    private boolean closed;

    public HidKeyboardSender(Executor ui) {
        queue = new KeyboardSendQueue(ui);
    }

    public KeyboardSendQueue queue() {
        return queue;
    }

    public byte[] currentReport() {
        return link == null ? new byte[HidReports.KEYBOARD_REPORT_SIZE] : link.report.clone();
    }

    /** True only when the identity of the live input connection changes. */
    public boolean update(BluetoothHidDevice service, BluetoothDevice host) {
        if (closed || disconnecting) return false;
        if (service == null || host == null) {
            if (link == null) return false;
            queue.disconnect(null);
            link = null;
        } else {
            if (link != null && service == link.service && host.equals(link.host)) return false;
            Link next = new Link(service, host);
            link = next;
            queue.connect(next::write);
        }
        return true;
    }

    public void disconnect(Runnable afterRelease) {
        if (closed || disconnecting) return;
        disconnecting = true;
        link = null;
        queue.disconnect(() -> {
            disconnecting = false;
            if (!closed) afterRelease.run();
        });
    }

    public void close(Runnable afterRelease) {
        closed = true;
        link = null;
        queue.close(afterRelease);
    }

    private static final class Link {
        final BluetoothHidDevice service;
        final BluetoothDevice host;
        volatile byte[] report = new byte[HidReports.KEYBOARD_REPORT_SIZE];

        Link(BluetoothHidDevice service, BluetoothDevice host) {
            this.service = service;
            this.host = host;
        }

        boolean write(int modifier, int key) {
            byte[] next = new byte[HidReports.KEYBOARD_REPORT_SIZE];
            next[0] = (byte) modifier;
            next[2] = (byte) key;
            report = next;
            return service.sendReport(host, HidDescriptor.REPORT_ID_KEYBOARD, next);
        }
    }
}
