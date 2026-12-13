package com.example.founditapp;

import android.content.Intent;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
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
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MessageActivity extends AppCompatActivity {


    private List<Message> messages;
    private MessageAdapter adapter;
    private RecyclerView recyclerMessages;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_message);

        Toolbar gorenToolbar = (Toolbar) findViewById(R.id.appBar);
        setSupportActionBar(gorenToolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);


        //podatoci od intent i od korisnik
        final int itemId = getIntent().getIntExtra("item_id", -1);
        final int otherId = getIntent().getIntExtra("receiver_id", -1);

        SharedPreferences prefs = getSharedPreferences("founditapp", MODE_PRIVATE);
        final int myId = prefs.getInt("userId", -1);

        final DatabaseHelper dbHelper = new DatabaseHelper(this);
        String otherName = dbHelper.getUser(otherId)[0];
        getSupportActionBar().setSubtitle(otherName);

        //od baza porakata
        messages = dbHelper.getMessages(myId, otherId, itemId);

        recyclerMessages = (RecyclerView) findViewById(R.id.recyclerMessages);
        recyclerMessages.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MessageAdapter(messages, R.layout.item_message, this);
        recyclerMessages.setAdapter(adapter);
        recyclerMessages.scrollToPosition(messages.size() - 1);

        //prakjanje poraka
        final EditText etMessage = (EditText) findViewById(R.id.Message);
        ImageButton btnSend = (ImageButton) findViewById(R.id.btnSend);

        btnSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String text = etMessage.getText().toString().trim();
                if (text.length() > 0) {
                    String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
                    dbHelper.insertMessage(myId, otherId, itemId, text, time);

                    messages.add(new Message(text, time, true));
                    adapter.notifyItemInserted(messages.size() - 1);
                    recyclerMessages.scrollToPosition(messages.size() - 1);
                    etMessage.setText("");
                }
            }
        });

        ImageButton Home = (ImageButton) findViewById(R.id.Home);
        ImageButton Add = (ImageButton) findViewById(R.id.Add);
        ImageButton Map = (ImageButton) findViewById(R.id.Map);

        Home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent toMain = new Intent(MessageActivity.this, MainActivity.class);
                toMain.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(toMain);
            }
        });

        Map.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent toMain = new Intent(MessageActivity.this, MainActivity.class);
                toMain.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                toMain.putExtra("fragment", "map");
                startActivity(toMain);
            }
        });

        Add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MessageActivity.this, ReportItemActivity.class));
            }
        });

    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}