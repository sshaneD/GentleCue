package com.example.gentlecue;
import android.content.Context;
import android.util.Log;

import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.Calendar;
import java.util.concurrent.TimeUnit;

public class NotificationScheduler {

    public static void schedule(Context context) {

        PreferenceUtil prefs = new PreferenceUtil(context);

        int interval = prefs.getIntervalHours();
        int hour = prefs.getStartHour();
        int minute = prefs.getStartMinute();

        long initialDelay = getInitialDelay(hour, minute, interval);

        long delay = getInitialDelay(hour, minute, interval);

        PeriodicWorkRequest request =
                new PeriodicWorkRequest.Builder(
                        NotificationWorker.class,
                        interval, TimeUnit.HOURS
                )
                        .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
                        .build();

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "notification_work",
                ExistingPeriodicWorkPolicy.REPLACE,
                request
        );
    }

    public static void cancel(Context context) {
        WorkManager.getInstance(context).cancelAllWork();
    }

    public static long getInitialDelay(int anchorHour, int anchorMinute, int intervalHours) {

        Calendar now = Calendar.getInstance();
        Calendar anchor = Calendar.getInstance();

        anchor.set(Calendar.HOUR_OF_DAY, anchorHour);
        anchor.set(Calendar.MINUTE, anchorMinute);
        anchor.set(Calendar.SECOND, 0);
        anchor.set(Calendar.MILLISECOND, 0);

        long nowMillis = now.getTimeInMillis();
        long anchorMillis = anchor.getTimeInMillis();
        long intervalMillis = intervalHours * 60L * 60L * 1000L;
        long diff = nowMillis - anchorMillis;

        long remainder = diff % intervalMillis;

        if (remainder < 0) {
            remainder += intervalMillis;
        }

        long delay = intervalMillis - remainder;

        if (delay == intervalMillis) {
            delay = 0;
        }

        return delay;
    }
}