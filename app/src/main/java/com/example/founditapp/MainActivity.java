package com.example.founditapp;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import androidx.appcompat.widget.SearchView;
import android.widget.Toast;


import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    //subtitle
    private void setScreenName(String name) {
        getSupportActionBar().setSubtitle(name);
    }

    //ova e samo za pozadina na kopceto
    private void setProfileSelected(boolean selected) {
        if (toolbarMenu == null) {
            return;
        }
        MenuItem profileItem = toolbarMenu.findItem(R.id.profile);
        if (selected) {
            profileItem.setIcon(R.drawable.profile_selected);
        } else {
            profileItem.setIcon(R.drawable.baseline_account_circle_24);
        }
    }

    //refresh na site listi otkako ke se dodade nov oglas
    private void refreshLists() {
        ((HomeFragment) getSupportFragmentManager().findFragmentById(R.id.homeFragment)).refresh();
        ((LostItemsFragment) getSupportFragmentManager().findFragmentById(R.id.lostFragment)).refresh();
        ((FoundItemsFragment) getSupportFragmentManager().findFragmentById(R.id.foundFragment)).refresh();
    }

    //filter search
    private void saveSearch(String text) {
        SharedPreferences prefs = getSharedPreferences("founditapp", MODE_PRIVATE);
        prefs.edit().putString("searchQuery", text).apply();
        refreshLists();
    }
    View homeF, lostF, foundF, mapF, profileF;
    private Menu toolbarMenu;
    private static boolean filterReset = false;
    private LinearLayout filterPanel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightStatusBars(false);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightNavigationBars(false);
        setContentView(R.layout.activity_main);

        if (!filterReset) { //ke se resetira filter samo koga prv pat se otvara main
            SharedPreferences filterPrefs = getSharedPreferences("founditapp", MODE_PRIVATE);
            filterPrefs.edit()
                    .remove("filterCategory")
                    .remove("filterDate")
                    .remove("searchQuery")
                    .apply();
            filterReset = true;
        }

        //filtriranje

        filterPanel = (LinearLayout) findViewById(R.id.filterPanel);

        final CheckBox[] boxes = new CheckBox[] {
                (CheckBox) findViewById(R.id.cbDocuments),
                (CheckBox) findViewById(R.id.cbKeys),
                (CheckBox) findViewById(R.id.cbElectronics),
                (CheckBox) findViewById(R.id.cbClothes),
                (CheckBox) findViewById(R.id.cbJewelry),
                (CheckBox) findViewById(R.id.cbOther)
        };

        Button btnApplyFilter = (Button) findViewById(R.id.btnApplyFilter);
        Button btnClearFilter = (Button) findViewById(R.id.btnClearFilter);
        final EditText etFilterDate = (EditText) findViewById(R.id.etFilterDate);

        btnApplyFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String selected = "";
                for (CheckBox cb : boxes) {
                    if (cb.isChecked()) {
                        if (selected.length() > 0) {
                            selected += ",";
                        }
                        selected += cb.getText().toString();
                    }
                }
                String date = etFilterDate.getText().toString();

                SharedPreferences prefs = getSharedPreferences("founditapp", MODE_PRIVATE);
                prefs.edit()
                        .putString("filterCategory", selected)
                        .putString("filterDate", date)
                        .apply();

                Toast.makeText(MainActivity.this, "Selected: " + selected, Toast.LENGTH_SHORT).show();
                refreshLists();
                filterPanel.setVisibility(View.GONE);
            }
        });

        btnClearFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                for (CheckBox cb : boxes) {
                    cb.setChecked(false);
                }
                etFilterDate.setText("");

                SharedPreferences prefs = getSharedPreferences("founditapp", MODE_PRIVATE);
                prefs.edit()
                        .remove("filterCategory")
                        .remove("filterDate")
                        .apply();

                refreshLists();
                filterPanel.setVisibility(View.GONE);
            }
        });

        Toolbar gorenToolbar = (Toolbar) findViewById(R.id.appBar);
        setSupportActionBar(gorenToolbar);

        homeF = findViewById(R.id.homeFragment);
        lostF = findViewById(R.id.lostFragment);
        foundF = findViewById(R.id.foundFragment);
        mapF = findViewById(R.id.mapFragment);
        profileF = findViewById(R.id.profileFragment);

        homeF.setVisibility(View.VISIBLE);
        lostF.setVisibility(View.GONE);
        foundF.setVisibility(View.GONE);
        mapF.setVisibility(View.GONE);
        profileF.setVisibility(View.GONE);


        //da ne se vrakja sekogas na main, tuku da se vrakja od tamu kade so zastanal
        String which = getIntent().getStringExtra("fragment");
        if ("map".equals(which)) {
            mapF.setVisibility(View.VISIBLE);
            homeF.setVisibility(View.GONE);
            NavBar.select(this, "map");
            setScreenName("Map");
        } else {
            homeF.setVisibility(View.VISIBLE);
            NavBar.select(this, "home");
            setScreenName("Home");
        }

        ImageButton Home = (ImageButton) findViewById(R.id.Home);
        ImageButton Add = (ImageButton) findViewById(R.id.Add); //ova so intent
        ImageButton Map = (ImageButton) findViewById(R.id.Map);

        Home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                homeF.setVisibility(View.VISIBLE);
                lostF.setVisibility(View.GONE);
                foundF.setVisibility(View.GONE);
                mapF.setVisibility(View.GONE);
                profileF.setVisibility(View.GONE);
                NavBar.select(MainActivity.this, "home");
                setProfileSelected(false);
                setScreenName("Home");
            }
        });
        Map.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                homeF.setVisibility(View.GONE);
                lostF.setVisibility(View.GONE);
                foundF.setVisibility(View.GONE);
                mapF.setVisibility(View.VISIBLE);
                profileF.setVisibility(View.GONE);
                NavBar.select(MainActivity.this, "map");
                setProfileSelected(false);
                setScreenName("Map");
            }
        });
        Add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, ReportItemActivity.class);
                startActivity(intent);
            }
        });

        etFilterDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar c = Calendar.getInstance();
                DatePickerDialog dialog = new DatePickerDialog(MainActivity.this,
                        new DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(DatePicker view, int year, int month, int day) {
                                etFilterDate.setText(String.format("%02d.%02d.%d", day, month + 1, year));
                            }
                        },
                        c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
                dialog.show();
            }
        });


    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.main_menu, menu);

        MenuItem searchItem = menu.findItem(R.id.search);
        SearchView searchView = (SearchView) searchItem.getActionView();

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                saveSearch(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                saveSearch(newText);
                return true;
            }
        });

        toolbarMenu = menu;

        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.profile) {
            homeF.setVisibility(View.GONE);
            lostF.setVisibility(View.GONE);
            foundF.setVisibility(View.GONE);
            mapF.setVisibility(View.GONE);
            profileF.setVisibility(View.VISIBLE);
            setProfileSelected(true);
            NavBar.select(this, "");
            setScreenName("Profile");
            return true;
        } else if (id == R.id.action_lost) {
            homeF.setVisibility(View.GONE);
            lostF.setVisibility(View.VISIBLE);
            foundF.setVisibility(View.GONE);
            mapF.setVisibility(View.GONE);
            profileF.setVisibility(View.GONE);
            setProfileSelected(false);
            NavBar.select(this, "home");
            setScreenName("Lost items");
            return true;
        } else if (id == R.id.action_found) {
            homeF.setVisibility(View.GONE);
            lostF.setVisibility(View.GONE);
            foundF.setVisibility(View.VISIBLE);
            mapF.setVisibility(View.GONE);
            profileF.setVisibility(View.GONE);
            NavBar.select(this, "home");
            setProfileSelected(false);
            setScreenName("Found items");
            return true;
        } else if (id == R.id.action_category){
            if (filterPanel.getVisibility() == View.VISIBLE) {
                filterPanel.setVisibility(View.GONE);
            } else {
                filterPanel.setVisibility(View.VISIBLE);
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}