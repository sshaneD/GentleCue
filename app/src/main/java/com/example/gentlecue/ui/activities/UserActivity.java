package com.example.gentlecue.ui.activities;

import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.FrameLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.work.ListenableWorker;

import com.example.gentlecue.NotificationScheduler;
import com.example.gentlecue.NotificationWorker;
import com.example.gentlecue.PreferenceUtil;
import com.example.gentlecue.R;
import com.example.gentlecue.data.Database;
import com.example.gentlecue.data.Quote;
import com.example.gentlecue.databinding.ActivityUserBinding;
import com.example.gentlecue.ui.fragments.HomeFragment;
import com.example.gentlecue.ui.fragments.JournalFragment;
import com.example.gentlecue.ui.fragments.SettingsFragment;

import java.util.HashSet;
import java.util.Set;

public class UserActivity extends AppCompatActivity {

    private ActivityUserBinding binding;
    Database db;
    PreferenceUtil pref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding =ActivityUserBinding.inflate(getLayoutInflater());
        EdgeToEdge.enable(this);
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, 0);
            return insets;
        });

        db = new Database(this);
        pref = new PreferenceUtil(this);

        if (pref.getQuoteID() <= -1) {
            Quote quote = db.getRandomQuoteFiltered(pref.getSelectedCategories(), pref.getSeenQuotes());
            if (quote != null) {
                pref.setQuoteID(quote.getId());
            }
        }

        pref.setJournalID(-1);

        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainer, new HomeFragment())
                .commit();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                        1
                );
            }
        }

        binding.bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.home) {
                getSupportFragmentManager().beginTransaction()
                        .setReorderingAllowed(true)
                        .replace(R.id.fragmentContainer, new HomeFragment())
                        .commit();
            }
            if (item.getItemId() == R.id.journal) {
                getSupportFragmentManager().beginTransaction()
                        .setReorderingAllowed(true)
                        .replace(R.id.fragmentContainer, new JournalFragment())
                        .commit();
            }
            if (item.getItemId() == R.id.settings) {
                getSupportFragmentManager().beginTransaction()
                        .setReorderingAllowed(true)
                        .replace(R.id.fragmentContainer, new SettingsFragment())
                        .commit();
            }
            return true;
        });
    }
}