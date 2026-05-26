package com.example.gentlecue;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import com.example.gentlecue.data.Database;

import java.io.IOException;

public class GentleCueApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();

        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);

        Database db = new Database(this);
        try {
            db.createDatabase();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
