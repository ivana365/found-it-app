package com.example.founditapp;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.MenuItem;
import android.view.View;
import android.widget.Adapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.FileProvider;
import androidx.core.view.WindowCompat;

import java.io.File;
import java.io.IOException;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ReportItemActivity extends AppCompatActivity {

    private static final int req_code = 1;
    private static final int PICK_REQ = 2;

    private ImageView ivPhoto;
    private Uri cameraUri;
    private File cameraFile;
    private String photoUri = "";
    private static final int GALLERY_REQ = 3;
    private static final int CAMERA_REQ = 4;
    private double lat = 0;
    private double lng = 0;
    private String coordsText = "";
    private EditText etLocation;

    //-1 e nov oglas, inaku edit
    private int editId = -1;

    //od koordinati vo ulica
    private String getPlaceName(double la, double ln) {
        try {
            Geocoder geocoder = new Geocoder(this, Locale.getDefault());
            List<Address> list = geocoder.getFromLocation(la, ln, 1);
            if (list != null && !list.isEmpty()) {
                Address a = list.get(0);
                String text = "";

                if (a.getThoroughfare() != null) {
                    text = a.getThoroughfare();
                    if (a.getSubThoroughfare() != null) {
                        text += " " + a.getSubThoroughfare();
                    }
                    if (a.getLocality() != null) {
                        text += ", " + a.getLocality();
                    }
                } else if (a.getAddressLine(0) != null) {
                    text = a.getAddressLine(0);
                }

                if (text.length() > 0) {
                    return text;
                }
            }
        } catch (IOException e) {

        }
        return la + ", " + ln; //ako nesto ne e vo red, koordinati
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent, GALLERY_REQ);
    }

    private void openCamera() {
        File dir = new File(getFilesDir(), "photos");
        dir.mkdirs();
        File file = new File(dir, "photo_" + System.currentTimeMillis() + ".jpg");
        cameraFile = file;

        cameraUri = FileProvider.getUriForFile(this, "com.example.founditapp.fileprovider", file);

        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, cameraUri);
        intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivityForResult(intent, CAMERA_REQ);
    }

    private Location getMyLocation() {
        LocationManager locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION}, req_code);
            return null;
        }

        Location loc = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
        if (loc == null) {
            loc = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
        }
        if (loc == null) {
            loc = locationManager.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER);
        }
        return loc;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_report_item);

        // EDIT: дали уредуваме постоечки оглас?
        editId = getIntent().getIntExtra("edit_id", -1);

        if (editId == -1) {
            NavBar.select(this, "add");
        } else {
            NavBar.select(this, "");
        }

        // top bar
        Toolbar gorenToolbar = (Toolbar) findViewById(R.id.appBar);
        setSupportActionBar(gorenToolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        if (editId == -1) {
            getSupportActionBar().setSubtitle("New item");
        } else {
            getSupportActionBar().setSubtitle("Edit item");
        }


        ImageButton Home = (ImageButton) findViewById(R.id.Home);
        ImageButton Map = (ImageButton) findViewById(R.id.Map);

        Home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent toMain = new Intent(ReportItemActivity.this, MainActivity.class);
                toMain.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(toMain);
            }
        });

        Map.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent toMain = new Intent(ReportItemActivity.this, MainActivity.class);
                toMain.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                toMain.putExtra("fragment", "map");
                startActivity(toMain);
            }
        });

        //polinja na formata za prijava
        final EditText etItemName = (EditText) findViewById(R.id.ItemName);
        final EditText etDescription = (EditText) findViewById(R.id.Description);
        final EditText etDate = (EditText) findViewById(R.id.etDate);
        etLocation = (EditText) findViewById(R.id.etLocation);
        final EditText etPhone = (EditText) findViewById(R.id.etPhone);
        final Spinner spCategory = (Spinner) findViewById(R.id.spCategory);
        final RadioButton rbLost = (RadioButton) findViewById(R.id.rbLost);
        Button btnSubmit = (Button) findViewById(R.id.btnSubmit);
        Button btnCurrentLocation = (Button) findViewById(R.id.btnCurrentLocation);
        ivPhoto = (ImageView) findViewById(R.id.ivPhoto);
        Button btnAddPhoto = (Button) findViewById(R.id.btnAddPhoto);

        final DatabaseHelper dbHelper = new DatabaseHelper(this);

        //ako e edit, da se popolnat polinja so starite vrednosti
        if (editId != -1) {
            btnSubmit.setText("Save changes");//se menuva tekstot na button

            Item old = dbHelper.getItem(editId);
            if (old != null) {
                etItemName.setText(old.getName());
                etDescription.setText(old.getDescription());
                etDate.setText(old.getDate());
                etLocation.setText(old.getLocation());
                etPhone.setText(old.getPhone());

                Adapter adapter = spCategory.getAdapter();
                for (int i = 0; i < adapter.getCount(); i++) {
                    if (adapter.getItem(i).toString().equals(old.getCategory())) {
                        spCategory.setSelection(i);
                    }
                }

                if ("Found".equals(old.getType())) {
                    ((RadioButton) findViewById(R.id.rbFound)).setChecked(true);
                } else {
                    rbLost.setChecked(true);
                }

                lat = old.getLat();
                lng = old.getLng();
                coordsText = old.getLocation();

                if (old.getPhoto() != null && old.getPhoto().length() > 0) {
                    photoUri = old.getPhoto();
                    try {
                        ivPhoto.setImageURI(Uri.parse(photoUri));
                    } catch (SecurityException e) {
                        ivPhoto.setImageResource(R.drawable.logo);
                    }
                }
            }
        }

        btnAddPhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String[] options = new String[] {"Take photo", "Choose from gallery"};
                new AlertDialog.Builder(ReportItemActivity.this)
                        .setTitle("Add photo")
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

        etDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar c = Calendar.getInstance();
                DatePickerDialog dialog = new DatePickerDialog(ReportItemActivity.this,
                        new DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(DatePicker view, int year, int month, int day) {
                                etDate.setText(String.format("%02d.%02d.%d", day, month + 1, year));
                            }
                        },
                        c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
                dialog.show();
            }
        });

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etItemName.getText().toString().trim();
                String description = etDescription.getText().toString().trim();
                String date = etDate.getText().toString().trim();
                String phone = etPhone.getText().toString().trim();
                String locationCheck = etLocation.getText().toString().trim();

                if (name.length() == 0) {
                    etItemName.setError("Enter a name");
                    return;
                }
                if (description.length() == 0) {
                    etDescription.setError("Enter a description");
                    return;
                }
                if (date.length() == 0) {
                    Toast.makeText(ReportItemActivity.this, "Select a date", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (locationCheck.length() == 0) {
                    etLocation.setError("Enter or pick a location");
                    return;
                }
                if (phone.length() == 0) {
                    etPhone.setError("Enter a phone number");
                    return;
                }
                if (photoUri.length() == 0) {
                    Toast.makeText(ReportItemActivity.this, "Add a photo", Toast.LENGTH_SHORT).show();
                    return;
                }

                String type = rbLost.isChecked() ? "Lost" : "Found";
                String category = spCategory.getSelectedItem().toString();

                SharedPreferences prefs = getSharedPreferences("founditapp", MODE_PRIVATE);
                int userId = prefs.getInt("userId", -1);

                String locationText = etLocation.getText().toString().trim();

                if (!locationText.equals(coordsText)) {
                    lat = 0;
                    lng = 0;
                }

                if (lat == 0 && lng == 0 && locationText.length() > 0) {
                    try {
                        Geocoder geocoder = new Geocoder(ReportItemActivity.this, Locale.getDefault());
                        // search mainly around Skopje
                        List<Address> results = geocoder.getFromLocationName(
                                locationText, 1, 41.90, 21.30, 42.05, 21.55);
                        if (results != null && !results.isEmpty()) {
                            lat = results.get(0).getLatitude();
                            lng = results.get(0).getLongitude();
                        } else {
                            Toast.makeText(ReportItemActivity.this,
                                    "Location not found on the map", Toast.LENGTH_SHORT).show();
                        }
                    } catch (IOException e) {
                        Toast.makeText(ReportItemActivity.this,
                                "No internet connection to look up the location",
                                Toast.LENGTH_SHORT).show();
                    }
                }

                if (editId != -1) {
                    dbHelper.updateItem(editId, name, description, category, date,
                            locationText, phone, type, photoUri, lat, lng);
                    Toast.makeText(ReportItemActivity.this,
                            "Changes saved", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    dbHelper.insertItem(name, description, category, date,
                            locationText, phone, type, photoUri, userId, lat, lng);
                    Toast.makeText(ReportItemActivity.this,
                            "Your item has been posted", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
        });

        btnCurrentLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Location loc = getMyLocation();
                if (loc == null) {
                    Toast.makeText(ReportItemActivity.this,
                            "Cannot access your location. Check Settings.",
                            Toast.LENGTH_LONG).show();
                } else {
                    lat = loc.getLatitude();
                    lng = loc.getLongitude();
                    String place = getPlaceName(lat, lng);
                    coordsText = place;
                    etLocation.setText(place);
                }
            }
        });

        Button btnPickOnMap = (Button) findViewById(R.id.btnPickOnMap);
        btnPickOnMap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ReportItemActivity.this, PickLocationActivity.class);
                startActivityForResult(intent, PICK_REQ);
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

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_REQ && resultCode == RESULT_OK && data != null) {
            lat = data.getDoubleExtra("lat", 0);
            lng = data.getDoubleExtra("lng", 0);
            String place = getPlaceName(lat, lng);
            coordsText = place;
            etLocation.setText(place);
        }
        if (requestCode == CAMERA_REQ && resultCode == RESULT_OK) {
            PhotoUtils.fixRotation(cameraFile);
            photoUri = cameraUri.toString();
            ivPhoto.setImageURI(cameraUri);
        }
        if (requestCode == CAMERA_REQ && resultCode == RESULT_OK) {
            photoUri = cameraUri.toString();
            ivPhoto.setImageURI(cameraUri);
        }
    }
}