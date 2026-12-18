package dev.viboard.app.runtime;

import android.app.Notification;
import dev.viboard.app.R;
import dev.viboard.app.i18n.UiText;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import dev.viboard.app.MainActivity;
import dev.viboard.app.bluetooth.ConnectionState;

public final class HidForegroundService extends Service {
    private static final String TAG = "ViboardHidService";
    private static final String ACTION_START = "dev.viboard.app.action.START_FOREGROUND";
    private static final String CHANNEL_ID = "hid_connection";
    private static final int NOTIFICATION_ID = 100;

    private static final String EXTRA_TITLE = "title";

    public static void start(Context context, ConnectionState state) {
        Intent intent = new Intent(context, HidForegroundService.class);
        intent.setAction(ACTION_START);
        // State details can include the paired host name and Bluetooth address.
        intent.putExtra(EXTRA_TITLE, state.title());
        try {
            // Some compatibility layers reject foreground promotion for this HID
            // service type. Starting as a normal service avoids Android's
            // startForegroundService timeout while still allowing promotion on
            // builds that accept it.
            context.startService(intent);
        } catch (RuntimeException ignored) {
            Log.w(TAG, "HID service start skipped.");
        }
    }

    public static void stop(Context context) {
        context.stopService(new Intent(context, HidForegroundService.class));
    }

    @Override
    public void onCreate() {
        super.onCreate();
        ensureNotificationChannel();
        promoteToForeground(buildNotification(
                "Viboard HID active",
                "Preparing Bluetooth HID connection."));
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null || !ACTION_START.equals(intent.getAction())) {
            stopSelf(startId);
            return START_NOT_STICKY;
        }
        String title = intent.getStringExtra(EXTRA_TITLE);
        promoteToForeground(buildNotification(title, "Bluetooth keyboard and mouse service"));
        return START_STICKY;
    }

    private void promoteToForeground(Notification notification) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                        NOTIFICATION_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE);
            } else {
                startForeground(NOTIFICATION_ID, notification);
            }
        } catch (RuntimeException ignored) {
            Log.w(TAG, "Foreground promotion failed; stopping service.");
            stopSelf();
        }
    }

    @Override
    public void onDestroy() {
        stopForegroundCompat();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private Notification buildNotification(String title, String detail) {
        UiText words = new UiText(this);
        Intent activityIntent = new Intent(this, MainActivity.class);
        activityIntent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                activityIntent,
                pendingIntentFlags());

        Notification.Builder builder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(this, CHANNEL_ID)
                : new Notification.Builder(this);
        builder.setSmallIcon(android.R.drawable.stat_sys_data_bluetooth)
                .setContentTitle(words.label(safeText(title, "Viboard HID connected")))
                .setContentText(words.get(R.string.notification))
                .setContentIntent(pendingIntent)
                .setCategory(Notification.CATEGORY_SERVICE)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setLocalOnly(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            builder.setVisibility(Notification.VISIBILITY_PUBLIC);
        }
        return builder.build();
    }

    private void ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                new UiText(this).get(R.string.channel),
                NotificationManager.IMPORTANCE_LOW);
        channel.setDescription(new UiText(this).get(R.string.channel_description));
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.createNotificationChannel(channel);
        }
    }

    private int pendingIntentFlags() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        }
        return PendingIntent.FLAG_UPDATE_CURRENT;
    }

    private String safeText(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value;
    }

    private void stopForegroundCompat() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE);
        } else {
            stopForeground(true);
        }
    }
}
