package com.example.founditapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class LogInFragment extends Fragment {

    public LogInFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_log_in, container, false);
    }

    Button logInSubbmit;

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        final EditText etEmail = (EditText) view.findViewById(R.id.etLoginEmail);
        final EditText etPass = (EditText) view.findViewById(R.id.etLoginPassword);
        Button btnSubmit = (Button) view.findViewById(R.id.btnLoginSubmit);

        final DatabaseHelper dbHelper = new DatabaseHelper(getActivity());

        logInSubbmit=view.findViewById(R.id.btnLoginSubmit);


        logInSubbmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String email = etEmail.getText().toString().trim();
                String password = etPass.getText().toString().trim();

                int userId = dbHelper.loginUser(email, password);
                if (userId==-1){
                    Toast.makeText(getActivity(), "Wrong email or password", Toast.LENGTH_SHORT).show();
                }
                else {
                    SharedPreferences prefs = getActivity().getSharedPreferences("founditapp", Context.MODE_PRIVATE);
                    SharedPreferences.Editor prefsEditor = prefs.edit();
                    prefsEditor.putInt("userId", userId);
                    prefsEditor.apply();

                    Toast.makeText(getActivity(), "Successful Log In", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(getActivity(), MainActivity.class);
                    startActivity(intent);
                    getActivity().finish();
                }
            }
        });

    }
}