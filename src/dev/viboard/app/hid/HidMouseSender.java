package dev.viboard.app.hid;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothHidDevice;

public final class HidMouseSender {
    public static final int BUTTON_LEFT = 1;
    public static final int BUTTON_RIGHT = 1 << 1;
    public static final int BUTTON_MIDDLE = 1 << 2;

    private final byte[] report = new byte[HidReports.MOUSE_REPORT_SIZE];

    public synchronized byte[] currentReport() {
        return report.clone();
    }

    public boolean clickLeft(BluetoothHidDevice hidDevice, BluetoothDevice hostDevice) {
        boolean pressOk = send(hidDevice, hostDevice, 0, 0, 0, BUTTON_LEFT);
        boolean releaseOk = send(hidDevice, hostDevice, 0, 0, 0, 0);
        return pressOk && releaseOk;
    }

    public synchronized boolean send(
            BluetoothHidDevice hidDevice,
            BluetoothDevice hostDevice,
            int dx,
            int dy,
            int wheel,
            int buttons) {
        if (hidDevice == null || hostDevice == null) {
            return false;
        }
        report[0] = (byte) buttons;
        int count = MouseMovement.count(dx, dy);
        for (int i = 0; i < count; i++) {
            report[1] = (byte) MouseMovement.component(dx, i, count);
            report[2] = (byte) MouseMovement.component(dy, i, count);
            report[3] = (byte) (i == 0 ? HidReports.clampRelativeReportValue(wheel) : 0);
            if (!hidDevice.sendReport(hostDevice, HidDescriptor.REPORT_ID_MOUSE, report.clone())) {
                return false;
            }
        }
        return true;
    }
}
