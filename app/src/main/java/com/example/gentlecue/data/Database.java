package com.example.gentlecue.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class Database extends SQLiteOpenHelper {

    private static String DB_NAME = "GentleCue.db";
    private static String DB_PATH;
    private Context context;

    public Database(@Nullable Context context) {
        super(context, "GentleCue.db", null, 1);
        this.context = context;
        DB_PATH = context.getDatabasePath(DB_NAME).getPath();
    }

    public void createDatabase() throws IOException {
        File dbFile = new File(DB_PATH);

        if (!dbFile.exists()) {

            File dbDir = dbFile.getParentFile();
            if (!dbDir.exists()) {
                dbDir.mkdirs();
            }

            copyDatabase();
        }
    }

    private void copyDatabase() throws IOException {
        InputStream input = context.getAssets().open(DB_NAME);
        OutputStream output = new FileOutputStream(DB_PATH);

        byte[] buffer = new byte[1024];
        int length;
        while ((length = input.read(buffer)) > 0) {
            output.write(buffer, 0, length);
        }

        output.flush();
        output.close();
        input.close();
    }

    @Override
    public void onCreate(SQLiteDatabase database) {
    }

    @Override
    public void onUpgrade(SQLiteDatabase database, int i, int i1) {
    }

    public void createJournal(String journalDate, String note) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("journalDate", journalDate);
        values.put("note", note);

        db.insert("Journals", null, values);
        db.close();
    }

    public void editJournal(int journalID, String journalDate, String note) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("journalID", journalID);
        values.put("journalDate", journalDate);
        values.put("note", note);

        db.update("Journals", values, "journalID = ?", new String[]{String.valueOf(journalID)});
        db.close();
    }

    public void deleteJournal(int journalID) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("Journals", "journalID = ?", new String[]{String.valueOf(journalID)});
        db.close();
    }

    public Journal getJournalByID(int journalID) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM Journals WHERE journalID = ?", new String[]{String.valueOf(journalID)});

        if (cursor.moveToFirst()) {
            Journal journal = new Journal();
            journal.setJournalID(cursor.getInt(cursor.getColumnIndexOrThrow("journalID")));
            journal.setJournalDate(cursor.getString(cursor.getColumnIndexOrThrow("journalDate")));
            journal.setNote(cursor.getString(cursor.getColumnIndexOrThrow("note")));
            return journal;
        }

        cursor.close();
        db.close();
        return null;
    }

    public ArrayList<Journal> getAllJournals() {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Journal> journals = new ArrayList<>();
        Cursor cursor = db.rawQuery("SELECT * FROM Journals", new String[]{});

        if (cursor.moveToFirst()) {
            do {
                Journal journal = new Journal();
                journal.setJournalID(cursor.getInt(cursor.getColumnIndexOrThrow("journalID")));
                journal.setJournalDate(cursor.getString(cursor.getColumnIndexOrThrow("journalDate")));
                journal.setNote(cursor.getString(cursor.getColumnIndexOrThrow("note")));
                journals.add(journal);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return journals;
    }

    public Quote getQuoteByID(int quoteID) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM Quotes WHERE quoteID = ?", new String[]{String.valueOf(quoteID)});

        if (cursor.moveToFirst()) {
            Quote quote = new Quote();
            quote.setId(cursor.getInt(cursor.getColumnIndexOrThrow("quoteID")));
            quote.setQuoteText(cursor.getString(cursor.getColumnIndexOrThrow("quoteText")));
            quote.setQuoteAuthor(cursor.getString(cursor.getColumnIndexOrThrow("quoteAuthor")));
            quote.setCategory(cursor.getString(cursor.getColumnIndexOrThrow("category")));
            cursor.close();
            db.close();
            return quote;
        }

        cursor.close();
        db.close();
        return null;
    }

    public Quote getRandomQuoteFiltered(Set<String> categories, Set<String> seenQuotes) {
        SQLiteDatabase db = this.getReadableDatabase();

        StringBuilder query = new StringBuilder(
                "SELECT * FROM Quotes WHERE 1=1"
        );

        ArrayList<String> argsList = new ArrayList<>();

        if (categories != null && !categories.isEmpty()) {
            query.append(" AND category IN (");

            int i = 0;
            for (String category : categories) {
                query.append("?");
                if (i < categories.size() - 1) query.append(",");
                argsList.add(category);
                i++;
            }

            query.append(")");
        }

        if (seenQuotes != null && !seenQuotes.isEmpty()) {
            query.append(" AND quoteID NOT IN (");

            int i = 0;
            for (String id : seenQuotes) {
                query.append("?");
                if (i < seenQuotes.size() - 1) query.append(",");
                argsList.add(id);
                i++;
            }

            query.append(")");
        }

        query.append(" ORDER BY RANDOM() LIMIT 1");

        String[] args = argsList.toArray(new String[0]);

        Cursor cursor = db.rawQuery(query.toString(), args);

        if (cursor.moveToFirst()) {
            Quote quote = new Quote();
            quote.setId(cursor.getInt(cursor.getColumnIndexOrThrow("quoteID")));
            quote.setQuoteText(cursor.getString(cursor.getColumnIndexOrThrow("quoteText")));
            quote.setQuoteAuthor(cursor.getString(cursor.getColumnIndexOrThrow("quoteAuthor")));
            quote.setCategory(cursor.getString(cursor.getColumnIndexOrThrow("category")));
            cursor.close();
            db.close();
            return quote;
        }

        cursor.close();
        db.close();
        return null;
    }

    public void insertOrUpdateMood(String date, String mood) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("date", date);
        values.put("mood", mood);

        db.insertWithOnConflict(
                "Moods",
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE
        );
        db.close();
    }

    public String getMood(String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT mood FROM Moods WHERE date = ?", new String[]{date});

        if (cursor.moveToFirst()) {
            String mood = cursor.getString(cursor.getColumnIndexOrThrow("mood"));
            cursor.close();
            db.close();
            return mood;
        }

        cursor.close();
        db.close();
        return null;
    }

    public Map<String, String> getMoodsForMonth(String month /*e.g. getMoodsForMonth("2026-04")*/) {
        SQLiteDatabase db = this.getReadableDatabase();
        Map<String, String> moodMap = new HashMap<>();

        Cursor cursor = db.rawQuery("SELECT date, mood FROM Moods WHERE date LIKE ?", new String[]{month + "%"});

        if (cursor.moveToFirst()) {
            do {
                String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                String mood = cursor.getString(cursor.getColumnIndexOrThrow("mood"));
                moodMap.put(date, mood);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return moodMap;
    }

    public void deleteMood(String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("Moods","date = ?", new String[]{date});
        db.close();
    }
}
