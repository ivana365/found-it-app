package com.example.founditapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class DetailsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        //ova e toolbarot i plus ima naslov i podnaslov
        Toolbar gorenToolbar = (Toolbar) findViewById(R.id.appBar);
        setSupportActionBar(gorenToolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setSubtitle("Details");

        //gleda so koj intent e dojden i cita koj e id
        Intent intent = getIntent();
        final int itemId = intent.getIntExtra("id", -1);

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        Item item = dbHelper.getItem(itemId); //cita od baza za koj item e

        final int ownerId = (item != null) ? item.getUserId() : -1; //ako item ne e null, togas ima korisnik

        if (item != null) { //cita podatoci za objavata
            ((TextView) findViewById(R.id.detailName)).setText(item.getName());

            TextView detailType = (TextView) findViewById(R.id.detailType);
            detailType.setText(item.getType());

            if ("Found".equals(item.getType())) {//zeleno za found crveno za lost
                detailType.setBackgroundResource(R.drawable.bg_chip_found);
                detailType.setTextColor(getResources().getColor(R.color.chip_found_text));
            } else {
                detailType.setBackgroundResource(R.drawable.bg_chip_lost);
                detailType.setTextColor(getResources().getColor(R.color.chip_lost_text));
            }

            ((TextView) findViewById(R.id.detailTime)).setText(item.getDate());
            ((TextView) findViewById(R.id.detailLocation)).setText(item.getLocation());
            ((TextView) findViewById(R.id.detailDescription)).setText(item.getDescription());
            ((TextView) findViewById(R.id.detailContact)).setText(item.getPhone());

            ImageView detailImage = (ImageView) findViewById(R.id.detailImage);

            //ako ima slika (treba sekogas da ima poso e zadolzitelno) stavi ja, ako ne default logo
            if (item.getPhoto() != null && item.getPhoto().length() > 0) {
                try {
                    detailImage.setImageURI(Uri.parse(item.getPhoto()));
                } catch (SecurityException e) {
                    detailImage.setImageResource(R.drawable.logo);
                }
            } else {
                detailImage.setImageResource(R.drawable.logo);
            }
        }

        //da se prikaze na mala mapa
        final Item shownItem = item;
        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.detailMap);

        if (shownItem != null && (shownItem.getLat() != 0 || shownItem.getLng() != 0)) {
            mapFragment.getMapAsync(new OnMapReadyCallback() {
                @Override
                public void onMapReady(GoogleMap googleMap) {
                    googleMap.getUiSettings().setZoomControlsEnabled(true);
                    LatLng position = new LatLng(shownItem.getLat(), shownItem.getLng());
                    googleMap.addMarker(new MarkerOptions()
                            .position(position)
                            .title(shownItem.getName()));
                    googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(position, 15));
                }
            });
        } else {
            // no coordinates: hide the map
            findViewById(R.id.detailMap).setVisibility(View.GONE);
        }

        //ako ne e sopstven oglas, strelka za poraka
        ImageButton btnMessage = (ImageButton) findViewById(R.id.btnMessage);
        btnMessage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent toMessage = new Intent(DetailsActivity.this, MessageActivity.class);
                toMessage.putExtra("item_id", itemId);
                toMessage.putExtra("receiver_id", ownerId);
                toMessage.putExtra("phone",
                        ((TextView) findViewById(R.id.detailContact)).getText().toString());
                startActivity(toMessage);
            }
        });

        LinearLayout ownerButtons = (LinearLayout) findViewById(R.id.ownerButtons);
        Button btnResolved = (Button) findViewById(R.id.btnResolved);
        Button btnDelete = (Button) findViewById(R.id.btnDelete);
        Button btnEdit = (Button) findViewById(R.id.btnEdit);

        SharedPreferences prefs = getSharedPreferences("founditapp", MODE_PRIVATE);
        int currentUserId = prefs.getInt("userId", -1);

        if (item != null && item.getUserId() == currentUserId) {
            ownerButtons.setVisibility(View.VISIBLE);
            btnMessage.setVisibility(View.GONE);
        }

        btnResolved.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new DatabaseHelper(DetailsActivity.this).markResolved(itemId);
                Toast.makeText(DetailsActivity.this, "Resolved", Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new DatabaseHelper(DetailsActivity.this).deleteItem(itemId);
                Toast.makeText(DetailsActivity.this, "Deleted", Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        btnEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent toEdit = new Intent(DetailsActivity.this, ReportItemActivity.class);
                toEdit.putExtra("edit_id", itemId);
                startActivityForResult(toEdit, 5);
            }
        });

        //kopcinja od dolen toolbar
        ImageButton Home = (ImageButton) findViewById(R.id.Home);
        ImageButton Add = (ImageButton) findViewById(R.id.Add);
        ImageButton Map = (ImageButton) findViewById(R.id.Map);

        Home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent toMain = new Intent(DetailsActivity.this, MainActivity.class);
                toMain.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(toMain);
            }
        });

        Map.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent toMain = new Intent(DetailsActivity.this, MainActivity.class);
                toMain.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                toMain.putExtra("fragment", "map");
                startActivity(toMain);
            }
        });

        Add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent nov = new Intent(DetailsActivity.this, ReportItemActivity.class);
                startActivity(nov);
            }
        });
    }

    //za update koga se pravi na objava
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 5 && resultCode == RESULT_OK) {
            recreate();
        }
    }

    //strelka za nazad vo toolbar
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}