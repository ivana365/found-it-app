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

import java.util.ArrayList;
import java.util.List;

public class InboxActivity extends AppCompatActivity {
    private RecyclerView recyclerInbox;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_inbox);

        //sekade isto e ova
        Toolbar gorenToolbar = (Toolbar) findViewById(R.id.appBar);
        setSupportActionBar(gorenToolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setSubtitle("Messages");


        ImageButton Home = (ImageButton) findViewById(R.id.Home);
        ImageButton Add = (ImageButton) findViewById(R.id.Add);
        ImageButton Map = (ImageButton) findViewById(R.id.Map);

        Home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent toMain = new Intent(InboxActivity.this, MainActivity.class);
                toMain.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(toMain);
            }
        });

        Add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent toAdd = new Intent(InboxActivity.this, ReportItemActivity.class);
                startActivity(toAdd);
            }
        });

        Map.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent toMain = new Intent(InboxActivity.this, MainActivity.class);
                toMain.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                toMain.putExtra("fragment", "map");
                startActivity(toMain);
            }
        });

        recyclerInbox = (RecyclerView) findViewById(R.id.recyclerInbox);
        recyclerInbox.setLayoutManager(new LinearLayoutManager(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        SharedPreferences prefs = getSharedPreferences("founditapp", MODE_PRIVATE);
        int myId = prefs.getInt("userId", -1);

        //prikazuva lista so razgovori
        List<Conversation> conversations = dbHelper.getConversations(myId);
        recyclerInbox.setAdapter(new ConversationAdapter(conversations, R.layout.item_conversation, this));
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