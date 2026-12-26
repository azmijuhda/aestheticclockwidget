package com.azmijuhda.aestheticclockwidget;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.IBinder;

/** Optional lightweight foreground service listening to TIME_TICK and SCREEN_ON for zero-lag updates. */
public class ClockSyncService extends Service {
    private static final String CHANNEL_ID = "aesthetic_clock_sync";
    private static final int NOTIFICATION_ID = 4401;
    private BroadcastReceiver tickReceiver;

    public static void start(Context context) {
        context.startForegroundService(new Intent(context, ClockSyncService.class));
    }

    public static void stop(Context context) {
        context.stopService(new Intent(context, ClockSyncService.class));
    }

    @Override
    public void onCreate() {
        super.onCreate();
        ensureChannel();
        PendingIntent openApp = PendingIntent.getActivity(
            this,
            0,
            new Intent(this, MainActivity.class),
            PendingIntent.FLAG_UPDATE_CURRENT
        );
        Notification notification = new Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle("Aesthetic Clock Sync")
            .setContentText("Real-time widget updates active")
            .setContentIntent(openApp)
            .setOngoing(true)
            .build();
        startForeground(NOTIFICATION_ID, notification);

        tickReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                ClockWidgetProvider.updateAllWidgets(context);
            }
        };
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_TIME_TICK);
        filter.addAction(Intent.ACTION_SCREEN_ON);
        filter.addAction(Intent.ACTION_USER_PRESENT);
        registerReceiver(tickReceiver, filter);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        ClockWidgetProvider.updateAllWidgets(this);
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        if (tickReceiver != null) {
            unregisterReceiver(tickReceiver);
            tickReceiver = null;
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void ensureChannel() {
        NotificationManager nm = getSystemService(NotificationManager.class);
        if (nm == null) {
            return;
        }
        NotificationChannel channel = new NotificationChannel(
            CHANNEL_ID,
            "Clock Real-Time Sync",
            NotificationManager.IMPORTANCE_MIN
        );
        channel.setShowBadge(false);
        nm.createNotificationChannel(channel);
    }
}
