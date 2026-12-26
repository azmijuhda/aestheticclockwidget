package com.azmijuhda.aestheticclockwidget;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.widget.RemoteViews;
import java.util.Calendar;

/** AppWidgetProvider rendering the selected clock style and scheduling minute ticks. */
public class ClockWidgetProvider extends AppWidgetProvider {
    public static final String ACTION_TICK = "com.azmijuhda.aestheticclockwidget.ACTION_TICK";
    public static final String ACTION_TAP_REFRESH =
        "com.azmijuhda.aestheticclockwidget.ACTION_TAP_REFRESH";
    private static final int ALARM_REQUEST_CODE = 1001;
    private static final int TAP_REQUEST_CODE = 1002;

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent != null ? intent.getAction() : null;
        if (ACTION_TICK.equals(action)
                || ACTION_TAP_REFRESH.equals(action)
                || Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)
                || Intent.ACTION_DATE_CHANGED.equals(action)
                || Intent.ACTION_BOOT_COMPLETED.equals(action)) {
            updateAllWidgets(context);
            syncServiceState(context);
        }
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        updateWidgets(context, appWidgetManager, appWidgetIds);
        scheduleNextMinute(context);
        syncServiceState(context);
    }

    @Override
    public void onAppWidgetOptionsChanged(
            Context context, AppWidgetManager appWidgetManager, int appWidgetId, Bundle newOptions) {
        updateWidgets(context, appWidgetManager, new int[] {appWidgetId});
    }

    @Override
    public void onEnabled(Context context) {
        updateAllWidgets(context);
        syncServiceState(context);
    }

    @Override
    public void onDisabled(Context context) {
        cancelNextMinute(context);
        ClockSyncService.stop(context);
    }

    public static void updateAllWidgets(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        ComponentName provider = new ComponentName(context, ClockWidgetProvider.class);
        int[] ids = manager.getAppWidgetIds(provider);
        if (ids != null && ids.length > 0) {
            updateWidgets(context, manager, ids);
            scheduleNextMinute(context);
        } else {
            cancelNextMinute(context);
        }
    }

    public static void syncServiceState(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, ClockWidgetProvider.class));
        if (ids != null && ids.length > 0 && ClockPrefs.isAlwaysSync(context)) {
            ClockSyncService.start(context);
        } else {
            ClockSyncService.stop(context);
        }
    }

    private static void updateWidgets(
            Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        Calendar now = Calendar.getInstance();
        DisplayMetrics dm = context.getResources().getDisplayMetrics();

        for (int appWidgetId : appWidgetIds) {
            Bundle opts = appWidgetManager.getAppWidgetOptions(appWidgetId);
            int widthDp = opts != null ? opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 180) : 180;
            int heightDp = opts != null ? opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 180) : 180;
            if (widthDp <= 0) {
                widthDp = 180;
            }
            if (heightDp <= 0) {
                heightDp = 180;
            }

            int reqW = Math.round(widthDp * dm.density);
            int reqH = Math.round(heightDp * dm.density);
            int maxSide = Math.max(reqW, reqH);
            if (maxSide > 440) {
                float ratio = 440f / maxSide;
                reqW = Math.round(reqW * ratio);
                reqH = Math.round(reqH * ratio);
            }

            Bitmap bitmap = ClockRenderer.render(context, reqW, reqH, now);
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_clock);
            views.setImageViewBitmap(R.id.clock_image, bitmap);
            views.setOnClickPendingIntent(R.id.clock_image, createTapPendingIntent(context));

            appWidgetManager.updateAppWidget(appWidgetId, views);
        }
    }

    private static PendingIntent createTapPendingIntent(Context context) {
        int tapAction = ClockPrefs.getTapAction(context);
        if (tapAction == ClockPrefs.TAP_CLOCK_APP) {
            Intent clockIntent = new Intent("android.intent.action.SHOW_ALARMS");
            clockIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            if (clockIntent.resolveActivity(context.getPackageManager()) != null) {
                return PendingIntent.getActivity(
                    context, TAP_REQUEST_CODE, clockIntent, PendingIntent.FLAG_UPDATE_CURRENT
                );
            }
        } else if (tapAction == ClockPrefs.TAP_REFRESH_ONLY) {
            Intent refreshIntent = new Intent(context, ClockWidgetProvider.class);
            refreshIntent.setAction(ACTION_TAP_REFRESH);
            return PendingIntent.getBroadcast(
                context, TAP_REQUEST_CODE, refreshIntent, PendingIntent.FLAG_UPDATE_CURRENT
            );
        }

        Intent settingsIntent = new Intent(context, MainActivity.class);
        settingsIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return PendingIntent.getActivity(
            context, TAP_REQUEST_CODE, settingsIntent, PendingIntent.FLAG_UPDATE_CURRENT
        );
    }

    private static PendingIntent createAlarmPendingIntent(Context context) {
        Intent intent = new Intent(context, ClockWidgetProvider.class);
        intent.setAction(ACTION_TICK);
        return PendingIntent.getBroadcast(
            context, ALARM_REQUEST_CODE, intent, PendingIntent.FLAG_UPDATE_CURRENT
        );
    }

    private static void scheduleNextMinute(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }
        long nowMs = System.currentTimeMillis();
        long nextMinuteMs = ((nowMs / 60000L) + 1L) * 60000L + 150L;
        PendingIntent pi = createAlarmPendingIntent(context);
        alarmManager.cancel(pi);
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC, nextMinuteMs, pi);
    }

    private static void cancelNextMinute(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.cancel(createAlarmPendingIntent(context));
        }
    }
}
