package com.example.founditapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class LogInActivity extends AppCompatActivity {

    private View loginForm;
    private View signUpForm;
    private Button btnLogin;
    private Button btnSignUp;


    //ova e samo za pozadina na kopceto
    private void selectTab(boolean loginSelected) {
        int accent = ContextCompat.getColor(this, R.color.accent);
        int white = ContextCompat.getColor(this, R.color.surface);
        int gray = ContextCompat.getColor(this, R.color.text_secondary);
        int soft = ContextCompat.getColor(this, R.color.soft);

        if (loginSelected) {
            btnLogin.setBackgroundTintList(ColorStateList.valueOf(accent));
            btnLogin.setTextColor(white);
            btnSignUp.setBackgroundTintList(ColorStateList.valueOf(soft));
            btnSignUp.setTextColor(gray);
        } else {
            btnSignUp.setBackgroundTintList(ColorStateList.valueOf(accent));
            btnSignUp.setTextColor(white);
            btnLogin.setBackgroundTintList(ColorStateList.valueOf(soft));
            btnLogin.setTextColor(gray);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //da ostane najaven
        SharedPreferences prefs = getSharedPreferences("founditapp", MODE_PRIVATE);
        if (prefs.getInt("userId", -1) != -1) {
            startActivity(new Intent(LogInActivity.this, MainActivity.class));
            finish();
            return;
        }

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_log_in);

        btnLogin = findViewById(R.id.btnLogin);
        btnSignUp = findViewById(R.id.btnSignUp);
        loginForm = findViewById(R.id.loginFragment);
        signUpForm = findViewById(R.id.signupFragment);
        signUpForm.setVisibility(View.GONE);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginForm.setVisibility(View.VISIBLE);
                signUpForm.setVisibility(View.GONE);
                selectTab(true);
            }
        });

        btnSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginForm.setVisibility(View.GONE);
                signUpForm.setVisibility(View.VISIBLE);
                selectTab(false);
            }
        });
    }
}