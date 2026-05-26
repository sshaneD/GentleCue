package com.example.gentlecue.ui;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gentlecue.PreferenceUtil;
import com.example.gentlecue.R;
import com.example.gentlecue.data.Journal;
import com.example.gentlecue.ui.activities.JournalActivity;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;

public class JournalAdapter extends RecyclerView.Adapter<JournalAdapter.ViewHolder> {

    Context context;
    ArrayList<Journal> journals;
    PreferenceUtil pref;

    public JournalAdapter(Context context, ArrayList<Journal> journals) {
        this.context = context;
        this.journals = journals;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.journal_recycler, parent, false);
        pref = new PreferenceUtil(context);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Journal journal = journals.get(position);
        holder.journalDate.setText(journal.getJournalDate());
        holder.note.setText(journal.getNote());
        holder.expandBtn.setOnClickListener(view -> {
            pref.setJournalID(journal.getJournalID());
            context.startActivity(new Intent(context, JournalActivity.class));
        });
    }

    @Override
    public int getItemCount() {
        return journals.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView journalDate, note;
        MaterialButton expandBtn;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            journalDate = itemView.findViewById(R.id.journalDate);
            note = itemView.findViewById(R.id.note);
            expandBtn = itemView.findViewById(R.id.expandBtn);
        }
    }

}
