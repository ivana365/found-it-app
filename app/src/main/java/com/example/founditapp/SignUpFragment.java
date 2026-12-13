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


public class SignUpFragment extends Fragment {


    public SignUpFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_sign_up, container, false);
    }

    Button signUpSubbmit;
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        final EditText etUser = (EditText) view.findViewById(R.id.etSignUpUsername);
        final EditText etEmail = (EditText) view.findViewById(R.id.etSignUpEmail);
        final EditText etPass = (EditText) view.findViewById(R.id.etSignUpPassword);
        Button btnSubmit = (Button) view.findViewById(R.id.btnSignUpSubmit);

        final DatabaseHelper dbHelper = new DatabaseHelper(getActivity());

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = etUser.getText().toString().trim();
                String email = etEmail.getText().toString().trim();
                String password = etPass.getText().toString().trim();

                if (username.length() == 0 || email.length() == 0 || password.length() == 0) {
                    Toast.makeText(getActivity(), "Fill out all information", Toast.LENGTH_SHORT).show();
                } else{

                    int userId = dbHelper.registerUser(username, email, password);

                    if (userId == -1) {
                        Toast.makeText(getActivity(), "This email already exists", Toast.LENGTH_SHORT).show();
                    } else {
                        SharedPreferences prefs = getActivity().getSharedPreferences("founditapp", Context.MODE_PRIVATE);
                        SharedPreferences.Editor prefsEditor = prefs.edit();
                        prefsEditor.putInt("userId", userId);
                        prefsEditor.apply();

                        Toast.makeText(getActivity(), "Successful registration", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(getActivity(), MainActivity.class);
                        startActivity(intent);
                        getActivity().finish();
                    }

                }
            }
        });
    }
}