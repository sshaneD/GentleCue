package com.example.gentlecue.ui.activities;

import static java.security.AccessController.getContext;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.gentlecue.PreferenceUtil;
import com.example.gentlecue.R;
import com.google.android.material.button.MaterialButton;

import java.util.HashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        PreferenceUtil pref = new PreferenceUtil(this);

        if (pref.isFirstRun()) {
            pref.setIntervalHours(24);
            pref.setStartHour(12);
            pref.setStartMinute(0);
            Set<String> categories = new HashSet<>();
            categories.add("Motivational");
            categories.add("Bible");
            categories.add("Inspirational");
            categories.add("Love");
            categories.add("Wisdom");
            categories.add("Life");
            pref.setSelectedCategories(categories);
            pref.setFirstRun(false);
        }
    }

    public void start(View view) {
        startActivity(new Intent(this, UserActivity.class));
    }
}