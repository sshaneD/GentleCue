package com.example.gentlecue.ui.fragments;

import android.app.AlertDialog;
import android.app.Dialog;
import android.graphics.Color;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.example.gentlecue.PreferenceUtil;
import com.example.gentlecue.QuoteManager;
import com.example.gentlecue.R;
import com.example.gentlecue.data.CalendarDay;
import com.example.gentlecue.data.Database;
import com.example.gentlecue.data.Journal;
import com.example.gentlecue.data.Quote;
import com.example.gentlecue.databinding.FragmentHomeBinding;
import com.example.gentlecue.ui.CalendarAdapter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class HomeFragment extends Fragment {

    FragmentHomeBinding binding;
    Database db;
    PreferenceUtil pref;
    private String mood;
    private RecyclerView calendarRecyclerView;
    private TextView tvMonthYear;
    private ImageButton btnPrevMonth, btnNextMonth;

    private CalendarAdapter adapter;
    private List<CalendarDay> days = new ArrayList<>();
    private Map<String, String> moodMap = new HashMap<>();

    private YearMonth currentMonth;

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = new Database(requireContext());
        pref = new PreferenceUtil(requireContext());

        calendarRecyclerView = view.findViewById(R.id.calendarRecyclerView);
        tvMonthYear = view.findViewById(R.id.tvMonthYear);
        btnPrevMonth = view.findViewById(R.id.btnPrevMonth);
        btnNextMonth = view.findViewById(R.id.btnNextMonth);
        currentMonth = YearMonth.now();

        setupRecyclerView();
        loadCalendar();

        btnPrevMonth.setOnClickListener(v -> {
            currentMonth = currentMonth.minusMonths(1);
            loadCalendar();
        });

        btnNextMonth.setOnClickListener(v -> {
            currentMonth = currentMonth.plusMonths(1);
            loadCalendar();
        });
        Quote quote = QuoteManager.getCurrentQuote(requireContext());

        binding.quoteText.setText(quote.getQuoteText());
        binding.quoteAuthor.setText(String.format("- %s", quote.getQuoteAuthor()));

        if (quote != null) {
            binding.quoteText.setText(quote.getQuoteText());
            binding.quoteAuthor.setText(String.format("- %s", quote.getQuoteAuthor()));
        }

        setMoodColor(db.getMood(LocalDate.now().toString()));
        binding.calmButton.setBackgroundTintList(null);
        binding.happyButton.setBackgroundTintList(null);
        binding.sadButton.setBackgroundTintList(null);
        binding.stressedButton.setBackgroundTintList(null);
        binding.angryButton.setBackgroundTintList(null);

        binding.calmButton.setOnClickListener(view1 -> {
            mood = "CALM";
            setMoodColor(mood);
        });
        binding.happyButton.setOnClickListener(view1 -> {
            mood = "HAPPY";
            setMoodColor(mood);
        });
        binding.sadButton.setOnClickListener(view1 -> {
            mood = "SAD";
            setMoodColor(mood);
        });
        binding.stressedButton.setOnClickListener(view1 -> {
            mood = "STRESSED";
            setMoodColor(mood);
        });
        binding.angryButton.setOnClickListener(view1 -> {
            mood = "ANGRY";
            setMoodColor(mood);
        });

        binding.saveButton.setOnClickListener(view1 -> {
            db.insertOrUpdateMood(LocalDate.now().toString(), mood);
            loadCalendar();
            Toast.makeText(requireContext(), "Saved mood for today!", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void setupRecyclerView() {
        calendarRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 7));
        adapter = new CalendarAdapter(requireContext(), days, moodMap, date -> {
            showMoodDialog(date);
        });
        calendarRecyclerView.setAdapter(adapter);
    }

    private void loadCalendar() {
        String monthPrefix = currentMonth.toString();
        moodMap.clear();
        moodMap.putAll(db.getMoodsForMonth(monthPrefix));

        days.clear();
        days.addAll(generateCalendarDays(currentMonth));

        adapter.notifyDataSetChanged();

        String formatted = currentMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.getDefault())
                + " " + currentMonth.getYear();
        tvMonthYear.setText(formatted);
    }

    private List<CalendarDay> generateCalendarDays(YearMonth yearMonth) {
        List<CalendarDay> list = new ArrayList<>();
        LocalDate firstDay = yearMonth.atDay(1);
        int daysInMonth = yearMonth.lengthOfMonth();
        int dayOfWeek = firstDay.getDayOfWeek().getValue() % 7;

        for (int i = 0; i < dayOfWeek; i++) {
            list.add(new CalendarDay("", 0, true));
        }

        for (int day = 1; day <= daysInMonth; day++) {
            String date = yearMonth + "-" + String.format("%02d", day);
            list.add(new CalendarDay(date, day, false));
        }

        return list;
    }

    private void setMoodColor(String selectedMood) {
        binding.calmButton.setBackgroundColor(Color.TRANSPARENT);
        binding.happyButton.setBackgroundColor(Color.TRANSPARENT);
        binding.sadButton.setBackgroundColor(Color.TRANSPARENT);
        binding.stressedButton.setBackgroundColor(Color.TRANSPARENT);
        binding.angryButton.setBackgroundColor(Color.TRANSPARENT);
        if (selectedMood != null) {
            switch (selectedMood) {
                case "HAPPY":
                    binding.happyButton.setBackgroundResource(R.drawable.bg_happy);
                    break;
                case "SAD":
                    binding.sadButton.setBackgroundResource(R.drawable.bg_sad);
                    break;
                case "ANGRY":
                    binding.angryButton.setBackgroundResource(R.drawable.bg_angry);
                    break;
                case "CALM":
                    binding.calmButton.setBackgroundResource(R.drawable.bg_calm);
                    break;
                case "STRESSED":
                    binding.stressedButton.setBackgroundResource(R.drawable.bg_stressed);
                    break;
            }
        }
    }

    private void showMoodDialog(String date) {
        Dialog dialog = new Dialog(requireContext());
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_mood, null);
        dialog.setContentView(view);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        dialog.show();

        if (dialog.getWindow() != null) {
            int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.85);
            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        TextView tvDate = view.findViewById(R.id.tvDate);
        MaterialButton btnHappy = view.findViewById(R.id.btnHappy);
        MaterialButton btnStressed = view.findViewById(R.id.btnStressed);
        MaterialButton btnCalm = view.findViewById(R.id.btnCalm);
        MaterialButton btnSad = view.findViewById(R.id.btnSad);
        MaterialButton btnAngry = view.findViewById(R.id.btnAngry);
        MaterialButton btnDelete = view.findViewById(R.id.btnDelete);

        LocalDate parsedDate = LocalDate.parse(date);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy");
        String formattedDate = parsedDate.format(formatter);
        tvDate.setText(formattedDate);

        btnHappy.setOnClickListener(v -> saveMoodAndDismiss(date, "HAPPY", dialog));
        btnStressed.setOnClickListener(v -> saveMoodAndDismiss(date, "STRESSED", dialog));
        btnCalm.setOnClickListener(v -> saveMoodAndDismiss(date, "CALM", dialog));
        btnSad.setOnClickListener(v -> saveMoodAndDismiss(date, "SAD", dialog));
        btnAngry.setOnClickListener(v -> saveMoodAndDismiss(date, "ANGRY", dialog));

        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Delete Mood")
                    .setMessage("Are you sure you want to delete the mood for this date?")
                    .setPositiveButton("Yes", (dialogInterface, which) -> {
                        String deletedMood = db.getMood(date);
                        db.deleteMood(date);
                        dialog.dismiss();
                        loadCalendar();

                        View parentLayout = requireActivity().findViewById(android.R.id.content);
                        com.google.android.material.snackbar.Snackbar.make(parentLayout,
                                        "Mood deleted", com.google.android.material.snackbar.Snackbar.LENGTH_LONG)
                                .setAction("Undo", undoView -> {
                                    if (deletedMood != null) {
                                        db.insertOrUpdateMood(date, deletedMood);
                                        loadCalendar();
                                    }
                                })
                                .show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void saveMoodAndDismiss(String date, String mood, Dialog dialog) {
        db.insertOrUpdateMood(date, mood);
        dialog.dismiss();
        loadCalendar();
    }
}