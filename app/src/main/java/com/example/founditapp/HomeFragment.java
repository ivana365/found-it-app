package com.example.founditapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private RecyclerView recyclerHome;

    public HomeFragment() {
        //prazen
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerHome = (RecyclerView) view.findViewById(R.id.recyclerHome);
        recyclerHome.setHasFixedSize(true);
        recyclerHome.setLayoutManager(new LinearLayoutManager(getContext()));
    }

    public void refresh() {
        if (recyclerHome == null) {
            return;
        }
        SharedPreferences prefs = getActivity().getSharedPreferences("founditapp", Context.MODE_PRIVATE);
        String categories = prefs.getString("filterCategory", "");
        String date = prefs.getString("filterDate", "");
        String search = prefs.getString("searchQuery", "");

        DatabaseHelper dbHelper = new DatabaseHelper(getActivity());
        List<Item> items = dbHelper.getItems(null, categories, date, search);
        recyclerHome.setAdapter(new ItemAdapter(items, R.layout.item_card, getContext()));
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }
}