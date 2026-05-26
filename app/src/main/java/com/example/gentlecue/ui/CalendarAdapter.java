package com.example.gentlecue.ui;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gentlecue.R;
import com.example.gentlecue.data.CalendarDay;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class CalendarAdapter extends RecyclerView.Adapter<CalendarAdapter.DayViewHolder> {

    private Context context;
    private List<CalendarDay> days;
    private Map<String, String> moodMap;
    private OnDateClickListener listener;

    public CalendarAdapter(Context context, List<CalendarDay> days, Map<String, String> moodMap, OnDateClickListener listener) {
        this.context = context;
        this.days = days;
        this.moodMap = moodMap;
        this.listener = listener;
    }

    public interface OnDateClickListener {
        void onDateClick(String date);
    }

    @NonNull
    @Override
    public DayViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_day, parent, false);
        return new DayViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DayViewHolder holder, int position) {
        CalendarDay day = days.get(position);

        if (day.isEmpty) {
            holder.tvDay.setText("");
            holder.tvDay.setBackgroundResource(R.drawable.bg_day_default);
            holder.tvDay.setOnClickListener(null);
            return;
        }

        holder.tvDay.setText(String.valueOf(day.dayNumber));
        holder.tvDay.setBackgroundResource(R.drawable.bg_day_default);
        int backgroundRes = R.drawable.bg_day_default;

        String mood = moodMap.get(day.date);

        if (mood != null) {
            switch (mood) {
                case "HAPPY":
                    backgroundRes = R.drawable.bg_happy;
                    break;
                case "SAD":
                    backgroundRes = R.drawable.bg_sad;
                    break;
                case "ANGRY":
                    backgroundRes = R.drawable.bg_angry;
                    break;
                case "CALM":
                    backgroundRes = R.drawable.bg_calm;
                    break;
                case "STRESSED":
                    backgroundRes = R.drawable.bg_stressed;
                    break;
            }
        }

        LocalDate today = LocalDate.now();
        LocalDate cellDate = LocalDate.parse(day.date);
        boolean isToday = cellDate.equals(today);

        if (isToday) {
            Drawable moodDrawable = ContextCompat.getDrawable(context, backgroundRes);
            Drawable todayDrawable = ContextCompat.getDrawable(context, R.drawable.bg_today);

            Drawable[] layers = new Drawable[]{moodDrawable, todayDrawable};
            LayerDrawable layerDrawable = new LayerDrawable(layers);

            holder.tvDay.setBackground(layerDrawable);
        } else {
            holder.tvDay.setBackgroundResource(backgroundRes);
        }

        holder.tvDay.setOnClickListener(v -> {
            if (listener != null) listener.onDateClick(day.date);
        });

        if (cellDate.isAfter(today)) holder.tvDay.setOnClickListener(null);
    }

    @Override
    public int getItemCount() {
        return days.size();
    }

    static class DayViewHolder extends RecyclerView.ViewHolder {
        TextView tvDay;

        public DayViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDay = itemView.findViewById(R.id.tvDay);
        }
    }
}