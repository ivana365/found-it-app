package com.example.founditapp;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewTreeLifecycleOwner;

import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import java.io.File;


public class ProfileFragment extends Fragment {

    public ProfileFragment() {
        // Required empty public constructor
    }

    private ImageView ivProfilePhoto;
    private Uri cameraUri;
    private File cameraFile;
    private static final int GALLERY_REQ = 11;
    private static final int CAMERA_REQ = 12;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_profile, container, false);

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SharedPreferences prefs = getActivity().getSharedPreferences("founditapp", Context.MODE_PRIVATE);
        int userId = prefs.getInt("userId", -1);

        DatabaseHelper dbHelper = new DatabaseHelper(getActivity());
        String[] user = dbHelper.getUser(userId);

        TextView tvProfileName = (TextView) view.findViewById(R.id.tvProfileName);
        TextView tvProfileEmail = (TextView) view.findViewById(R.id.tvProfileEmail);
        tvProfileName.setText(user[0]);
        tvProfileEmail.setText(user[1]);

        Button inbox = (Button) view.findViewById(R.id.btnMyMessages);
        Button logout = view.findViewById(R.id.btnLogOut);
        Button myPosts = view.findViewById(R.id.btnMyPosts);
        Button favs = view.findViewById(R.id.btnSaved);
        ivProfilePhoto = (ImageView) view.findViewById(R.id.ivProfile);

        if (user != null && user.length > 2 && user[2].length() > 0) {
            try {
                ivProfilePhoto.setImageURI(Uri.parse(user[2]));
            } catch (SecurityException e) {
                // ако нема пристап до сликата, остани со стандардната
            }
        }

        inbox.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent toMsg = new Intent(getActivity(), InboxActivity.class);
                startActivity(toMsg);
            }
        });

        logout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences prefs = getActivity().getSharedPreferences("founditapp", Context.MODE_PRIVATE);
                prefs.edit().remove("userId").apply();

                Intent toStart = new Intent (getActivity(), LogInActivity.class);
                toStart.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); //za da go isprazni stack
                startActivity(toStart);

            }
        });

        myPosts.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), ListActivity.class);
                intent.putExtra("mode", "mine");
                startActivity(intent);
            }
        });

        favs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), ListActivity.class);
                intent.putExtra("mode", "fav");
                startActivity(intent);
            }
        });


        ivProfilePhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String[] options = new String[] {"Take photo", "Choose from gallery"};
                new AlertDialog.Builder(getActivity())
                        .setTitle("Profile photo")
                        .setItems(options, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                if (which == 0) {
                                    openCamera();
                                } else {
                                    openGallery();
                                }
                            }
                        })
                        .show();
            }
        });

    }
    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent, GALLERY_REQ);
    }

    private void openCamera() {
        File dir = new File(getActivity().getFilesDir(), "photos");
        dir.mkdirs();
        File file = new File(dir, "profile_" + System.currentTimeMillis() + ".jpg");
        cameraFile = file;

        cameraUri = FileProvider.getUriForFile(getActivity(), "com.example.founditapp.fileprovider", file);

        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, cameraUri);
        intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivityForResult(intent, CAMERA_REQ);
    }

    private void savePhoto(Uri uri) {
        SharedPreferences prefs = getActivity().getSharedPreferences("founditapp", Context.MODE_PRIVATE);
        int userId = prefs.getInt("userId", -1);

        DatabaseHelper dbHelper = new DatabaseHelper(getActivity());
        dbHelper.setUserPhoto(userId, uri.toString());
        ivProfilePhoto.setImageURI(uri);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == GALLERY_REQ && resultCode == Activity.RESULT_OK && data != null) {
            Uri uri = data.getData();
            getActivity().getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            savePhoto(uri);
        }
        if (requestCode == CAMERA_REQ && resultCode == Activity.RESULT_OK) {
            PhotoUtils.fixRotation(cameraFile);
            savePhoto(cameraUri);
        }
    }
}