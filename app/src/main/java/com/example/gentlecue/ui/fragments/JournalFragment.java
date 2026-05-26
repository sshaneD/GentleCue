package com.example.gentlecue.ui.fragments;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.gentlecue.PreferenceUtil;
import com.example.gentlecue.R;
import com.example.gentlecue.data.Database;
import com.example.gentlecue.ui.JournalAdapter;
import com.example.gentlecue.ui.activities.JournalActivity;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

public class JournalFragment extends Fragment {

    Database db;
    PreferenceUtil pref;

    public JournalFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_journal, container, false);

        db = new Database(requireContext());
        pref = new PreferenceUtil(requireContext());

        RecyclerView journalRecycler = view.findViewById(R.id.recycler_journals);

        journalRecycler.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, true));
        journalRecycler.setAdapter(new JournalAdapter(getContext(), db.getAllJournals()));

        ExtendedFloatingActionButton fab = view.findViewById(R.id.addJournal);
        fab.setOnClickListener(view1 -> {
            startActivity(new Intent(requireContext(), JournalActivity.class));
        });

        return view;
    }
}