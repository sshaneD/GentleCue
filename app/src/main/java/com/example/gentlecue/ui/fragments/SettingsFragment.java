package com.example.gentlecue.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.NumberPicker;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.gentlecue.NotificationScheduler;
import com.example.gentlecue.PreferenceUtil;
import com.example.gentlecue.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Set;

public class SettingsFragment extends Fragment {

    PreferenceUtil pref;
    int interval;
    int hour;
    int minute;

    public SettingsFragment() {

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        pref = new PreferenceUtil(requireContext());

        interval = pref.getIntervalHours();
        hour = pref.getStartHour();
        minute = pref.getStartMinute();

        TextView intervalText = view.findViewById(R.id.intervalText);
        TextView startTimeText = view.findViewById(R.id.startTimeText);

        intervalText.setText("Every " + (pref.getIntervalHours() > 1 ? pref.getIntervalHours() + " Hours" : "Hour"));
        LocalTime startTime = LocalTime.of(pref.getStartHour(), pref.getStartMinute());
        startTimeText.setText(startTime.format(DateTimeFormatter.ofPattern("h:mm a")));

        MaterialButton intervalBtn = view.findViewById(R.id.intervalBtn);
        intervalBtn.setOnClickListener(view1 -> {
            NumberPicker numberPicker = new NumberPicker(requireContext());
            numberPicker.setMinValue(1);
            numberPicker.setMaxValue(24);
            numberPicker.setValue(pref.getIntervalHours());

            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Set Quote Interval")
                    .setView(numberPicker)
                    .setPositiveButton("Set", (dialog, which) -> {
                        int selectedInterval = numberPicker.getValue();
                        intervalText.setText("Every " + (selectedInterval > 1 ? selectedInterval + " Hours" : "Hour"));
                        pref.setIntervalHours(selectedInterval);
                        NotificationScheduler.cancel(requireContext());
                        NotificationScheduler.schedule(requireContext());
                        Toast.makeText(requireContext(), "Quote Interval Changed!", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        MaterialButton startTimeBtn = view.findViewById(R.id.startTimeBtn);
        startTimeBtn.setOnClickListener(view1 -> {
            MaterialTimePicker timePicker = new MaterialTimePicker.Builder()
                    .setHour(pref.getStartHour())
                    .setMinute(pref.getStartMinute())
                    .setTimeFormat(TimeFormat.CLOCK_12H)
                    .setTitleText("Set Quote Start Time")
                    .setInputMode(MaterialTimePicker.INPUT_MODE_KEYBOARD)
                    .build();

            timePicker.addOnPositiveButtonClickListener(view2 -> {
                hour = timePicker.getHour();
                minute = timePicker.getMinute();
                pref.setStartHour(hour);
                pref.setStartMinute(minute);
                LocalTime selectedTime = LocalTime.of(hour, minute);
                startTimeText.setText(selectedTime.format(DateTimeFormatter.ofPattern("h:mm a")));
                NotificationScheduler.cancel(requireContext());
                NotificationScheduler.schedule(requireContext());
                Toast.makeText(requireContext(), "Quote Start Time Changed!", Toast.LENGTH_SHORT).show();
            });

            timePicker.show(requireActivity().getSupportFragmentManager(), "Set Start Time");
        });

        MaterialCheckBox motivational = view.findViewById(R.id.motivationalCBox);
        MaterialCheckBox bible = view.findViewById(R.id.bibleCBox);
        MaterialCheckBox inspirational = view.findViewById(R.id.inspirationalCBox);
        MaterialCheckBox love = view.findViewById(R.id.loveCBox);
        MaterialCheckBox wisdom = view.findViewById(R.id.wisdomCBox);
        MaterialCheckBox life = view.findViewById(R.id.lifeCBox);

        if (!pref.getSelectedCategories().contains("Motivational")) motivational.setChecked(false);
        if (!pref.getSelectedCategories().contains("Bible")) bible.setChecked(false);
        if (!pref.getSelectedCategories().contains("Inspirational")) inspirational.setChecked(false);
        if (!pref.getSelectedCategories().contains("Love")) love.setChecked(false);
        if (!pref.getSelectedCategories().contains("Wisdom")) wisdom.setChecked(false);
        if (!pref.getSelectedCategories().contains("Life")) life.setChecked(false);

        MaterialButton saveButton = view.findViewById(R.id.saveButton);
        saveButton.setOnClickListener(view1 -> {
            Set<String> selectedCategories = new HashSet<>();
            if (motivational.isChecked()) selectedCategories.add("Motivational");
            if (bible.isChecked()) selectedCategories.add("Bible");
            if (inspirational.isChecked()) selectedCategories.add("Inspirational");
            if (love.isChecked()) selectedCategories.add("Love");
            if (wisdom.isChecked()) selectedCategories.add("Wisdom");
            if (life.isChecked()) selectedCategories.add("Life");

            pref.setSelectedCategories(selectedCategories);
            pref.setSeenQuotes(new HashSet<>());

            if (selectedCategories.isEmpty()) {
                Toast.makeText(requireContext(), "Select at least one category", Toast.LENGTH_SHORT).show();
                motivational.setChecked(true);
                bible.setChecked(true);
                inspirational.setChecked(true);
                love.setChecked(true);
                wisdom.setChecked(true);
                life.setChecked(true);
                selectedCategories.add("Motivational");
                selectedCategories.add("Bible");
                selectedCategories.add("Inspirational");
                selectedCategories.add("Love");
                selectedCategories.add("Wisdom");
                selectedCategories.add("Life");
                return;
            }

            Toast.makeText(requireContext(), "Preferences Saved!", Toast.LENGTH_SHORT).show();
        });

        return view;
    }
}