package com.example.gentlecue.ui.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.gentlecue.PreferenceUtil;
import com.example.gentlecue.R;
import com.example.gentlecue.data.Database;
import com.example.gentlecue.data.Journal;
import com.example.gentlecue.databinding.ActivityJournalBinding;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class JournalActivity extends AppCompatActivity {

    ActivityJournalBinding binding;
    Database db;
    PreferenceUtil pref;
    int journalID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityJournalBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = new Database(this);
        pref = new PreferenceUtil(this);

        journalID = pref.getJournalID();

        if (journalID > -1) {
            Journal journal = db.getJournalByID(journalID);
            binding.dateEdited.setText(journal.getJournalDate());
            binding.noteInput.setText(journal.getNote());
        }

        binding.dateEdited.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy")));

        binding.backButton.setOnClickListener(view -> {
            pref.setJournalID(-1);
            startActivity(new Intent(this, UserActivity.class));
        });
        binding.saveNoteButton.setOnClickListener(view -> {
            if (journalID <= -1) {
                db.createJournal(
                        LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy")),
                        binding.noteInput.getText().toString());
                Toast.makeText(this, "Saved to Journal!", Toast.LENGTH_SHORT).show();
            }
            else {
                db.editJournal(journalID,
                        LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy")),
                        binding.noteInput.getText().toString());
                Toast.makeText(this, "Journal Entry Saved!", Toast.LENGTH_SHORT).show();
            }
            pref.setJournalID(-1);
            startActivity(new Intent(this, UserActivity.class));
        });
        binding.deleteButton.setOnClickListener(view -> {
            if (journalID > -1) {
                new AlertDialog.Builder(this)
                        .setTitle("Delete Journal")
                        .setMessage("Are you sure you want to delete this journal entry?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            db.deleteJournal(journalID);
                            Toast.makeText(this, "Journal Entry Deleted!", Toast.LENGTH_SHORT).show();
                            pref.setJournalID(-1);
                            startActivity(new Intent(this, UserActivity.class));
                        })
                        .setNegativeButton("No", (dialog, which) -> {
                            dialog.dismiss();
                        })
                        .show();
            } else {
                startActivity(new Intent(this, UserActivity.class));
            }
        });
    }
}