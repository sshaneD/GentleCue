package com.example.gentlecue;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

public class PreferenceUtil {
    private final SharedPreferences sharedPreferences;

    public PreferenceUtil(Context context) {
        this.sharedPreferences = context.getApplicationContext().getSharedPreferences("prefs", Context.MODE_PRIVATE);
    }

    public boolean isFirstRun() {
        return sharedPreferences.getBoolean("isFirstRun", true);
    }

    public void setFirstRun(boolean isFirst) {
        sharedPreferences.edit().putBoolean("isFirstRun", isFirst).apply();
    }

    public void setQuoteID(int quoteID) {
        sharedPreferences.edit().putInt("quote_id", quoteID).apply();
    }

    public int getQuoteID() {
        return sharedPreferences.getInt("quote_id", -1);
    }

    public void setJournalID(int journalID) {
        sharedPreferences.edit().putInt("journal_id", journalID).apply();
    }

    public int getJournalID() {
        return sharedPreferences.getInt("journal_id", -1);
    }

    public void setIntervalHours(int hours) {
        sharedPreferences.edit().putInt("interval_hours", hours).apply();
    }

    public int getIntervalHours() {
        return sharedPreferences.getInt("interval_hours", 1); // default 1 hour
    }

    public void setStartHour(int hour) {
        sharedPreferences.edit().putInt("start_hour", hour).apply();
    }

    public int getStartHour() {
        return sharedPreferences.getInt("start_hour", 8); // default 8 AM
    }

    public void setStartMinute(int minute) {
        sharedPreferences.edit().putInt("start_minute", minute).apply();
    }

    public int getStartMinute() {
        return sharedPreferences.getInt("start_minute", 0);
    }

    public void setSelectedCategories(Set<String> categories) {
        sharedPreferences.edit().putStringSet("selected_categories", categories).apply();
    }

    public Set<String> getSelectedCategories() {
        return sharedPreferences.getStringSet("selected_categories", new HashSet<>());
    }

    public void setSeenQuotes(Set<String> seenQuotes) {
        sharedPreferences.edit().putStringSet("seen_quotes", seenQuotes).apply();
    }

    public Set<String> getSeenQuotes() {
        return sharedPreferences.getStringSet("seen_quotes", new HashSet<>());
    }
}
