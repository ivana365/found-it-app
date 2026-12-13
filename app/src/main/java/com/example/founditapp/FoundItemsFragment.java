package com.example.founditapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class FoundItemsFragment extends Fragment {

    private RecyclerView recyclerFound;
    public FoundItemsFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_lost_items, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerFound = (RecyclerView) view.findViewById(R.id.recyclerLost);
        recyclerFound.setHasFixedSize(true);
        recyclerFound.setLayoutManager(new LinearLayoutManager(getContext()));


    }
    public void refresh() {
        if (recyclerFound == null) {
            return;
        }
        SharedPreferences prefs = getActivity().getSharedPreferences("founditapp", Context.MODE_PRIVATE);
        String categories = prefs.getString("filterCategory", "");
        String date = prefs.getString("filterDate", "");
        String search = prefs.getString("searchQuery", "");

        DatabaseHelper dbHelper = new DatabaseHelper(getActivity());
        List<Item> items = dbHelper.getItems("Found", categories, date, search);
        recyclerFound.setAdapter(new ItemAdapter(items, R.layout.item_card, getContext()));
    }

    //refresh sekogas koga se vrakja na found items
    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }
}