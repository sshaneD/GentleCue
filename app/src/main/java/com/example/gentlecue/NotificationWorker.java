package com.example.gentlecue;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.gentlecue.data.Database;
import com.example.gentlecue.data.Quote;

import java.util.HashSet;
import java.util.Set;

public class NotificationWorker extends Worker {

    public NotificationWorker(@NonNull Context context,
                              @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();
        Database db = new Database(context);
        PreferenceUtil pref = new PreferenceUtil(context);
        Set<String> categories = pref.getSelectedCategories();

        Set<String> seenQuotes = new HashSet<>(pref.getSeenQuotes());

        Quote newQuote = db.getRandomQuoteFiltered(categories, seenQuotes);

        if (newQuote == null) {
            seenQuotes.clear();
            pref.setSeenQuotes(seenQuotes);

            newQuote = db.getRandomQuoteFiltered(categories, seenQuotes);
        }

        if (newQuote != null) {
            pref.setQuoteID(newQuote.getId());

            seenQuotes.add(String.valueOf(newQuote.getId()));
            pref.setSeenQuotes(seenQuotes);

            showNotification(newQuote);
        }
        return Result.success();
    }

    private void showNotification(Quote quote) {
        Context context = getApplicationContext();

        String channelId = "gentlecue_channel";

        String quoteNotif = quote.getQuoteText() + " - " + quote.getQuoteAuthor();

        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    "GentleCue Notifications",
                    NotificationManager.IMPORTANCE_HIGH
            );
            manager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(context, channelId)
                        .setSmallIcon(R.drawable.ic_notification)
                        .setContentTitle("GentleCue 🌸")
                        .setContentText(quoteNotif)
                        .setStyle(new NotificationCompat.BigTextStyle()
                                .bigText(quoteNotif))
                        .setPriority(NotificationCompat.PRIORITY_HIGH);

        manager.notify(1, builder.build());
    }
}