package com.example.founditapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ListActivity extends AppCompatActivity {

    private RecyclerView recyclerList;
    private String mode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_list);

        Toolbar gorenToolbar = (Toolbar) findViewById(R.id.appBar);
        setSupportActionBar(gorenToolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        //istata lista se koristi i za fav i za posts
        mode = getIntent().getStringExtra("mode");
        if ("fav".equals(mode)) {
            getSupportActionBar().setSubtitle("Favourites");
        } else {
            getSupportActionBar().setSubtitle("My posts");
        }

        recyclerList = (RecyclerView) findViewById(R.id.recyclerList);
        recyclerList.setLayoutManager(new LinearLayoutManager(this));

        ImageButton Home = (ImageButton) findViewById(R.id.Home);
        ImageButton Add = (ImageButton) findViewById(R.id.Add);
        ImageButton Map = (ImageButton) findViewById(R.id.Map);

        Home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent toMain = new Intent(ListActivity.this, MainActivity.class);
                toMain.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(toMain);
            }
        });

        Map.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent toMain = new Intent(ListActivity.this, MainActivity.class);
                toMain.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                toMain.putExtra("fragment", "map");
                startActivity(toMain);
            }
        });

        Add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent nov = new Intent(ListActivity.this, ReportItemActivity.class);
                startActivity(nov);
            }
        });

    }

    @Override
    protected void onResume() {
        super.onResume();
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        SharedPreferences prefs = getSharedPreferences("founditapp", MODE_PRIVATE);
        int userId = prefs.getInt("userId", -1);

        List<Item> items;
        if ("fav".equals(mode)) {
            items = dbHelper.getFavourites(userId);
        } else {
            items = dbHelper.getItemsByUser(userId);
        }
        recyclerList.setAdapter(new ItemAdapter(items, R.layout.item_card, this));
    }

    //strelka za nazad
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}