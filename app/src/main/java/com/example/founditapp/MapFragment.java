package com.example.founditapp;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.view.View;

import androidx.core.app.ActivityCompat;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.HashMap;
import java.util.List;

public class MapFragment extends SupportMapFragment implements OnMapReadyCallback {

    private GoogleMap mMap;
    private Marker lastMarker;       //posledno kliknat

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        getMapAsync(this);
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);

        //ako se klikne na detalis nad markerot, da odi na details
        mMap.setOnInfoWindowClickListener(new GoogleMap.OnInfoWindowClickListener() {
            @Override
            public void onInfoWindowClick(Marker marker) {
                if (marker.getTag() == null) {
                    return;
                }
                Intent intent = new Intent(getActivity(), DetailsActivity.class);
                intent.putExtra("id", (Integer) marker.getTag());
                startActivity(intent);
            }
        });

        //prv klik se javuva detali, vtor klik na balonceto da odi na details
        mMap.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {
            @Override
            public boolean onMarkerClick(Marker marker) {
                if (marker.getTag() == null) {
                    return false;
                }
                if (marker.equals(lastMarker)) {
                    lastMarker = null;
                    Intent intent = new Intent(getActivity(), DetailsActivity.class);
                    intent.putExtra("id", (Integer) marker.getTag());
                    startActivity(intent);
                    return true;
                }
                lastMarker = marker;
                return false;
            }
        });

        //ako se klikne kade bilo na mapa, se isklucuva detalot za balonceto
        mMap.setOnMapClickListener(new GoogleMap.OnMapClickListener() {
            @Override
            public void onMapClick(LatLng latLng) {
                lastMarker = null;
            }
        });

        loadMarkers(); //vcituvanje markeri
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mMap != null) {
            loadMarkers();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (mMap != null) {
            loadMarkers();
        }
    }

    //se vcituvaat site markeri, kamerata se mesti na current lokacija i ima sina tocka za korisnikot
    private void loadMarkers() {
        mMap.clear();
        lastMarker = null;

        DatabaseHelper dbHelper = new DatabaseHelper(getActivity());
        List<Item> items = dbHelper.getItems(null);

        //kolku oglasi ima na lokacija
        HashMap<String, Integer> counts = new HashMap<String, Integer>();

        for (Item item : items) {
            //izostavi tie so nemet lokacija
            if (item.getLat() == 0 && item.getLng() == 0) {
                continue;
            }

            double markerLat = item.getLat();
            double markerLng = item.getLng();

            //ako ima oglas na ovaa lokacija, da se pomesti malku za da se gleda
            String key = markerLat + "," + markerLng;
            int n = 0;
            if (counts.containsKey(key)) {
                n = counts.get(key);
            }
            counts.put(key, n + 1);

            if (n > 0) {
                double angle = n * (Math.PI / 3);
                double radius = 0.00012 * (1 + (n - 1) / 6);
                markerLat += radius * Math.cos(angle);
                markerLng += radius * Math.sin(angle);
            }

            //boja
            float color = "Lost".equals(item.getType())
                    ? BitmapDescriptorFactory.HUE_RED
                    : BitmapDescriptorFactory.HUE_GREEN;

            Marker marker = mMap.addMarker(new MarkerOptions()
                    .position(new LatLng(markerLat, markerLng))
                    .title(item.getName())
                    .snippet(item.getType())
                    .icon(BitmapDescriptorFactory.defaultMarker(color)));
            marker.setTag(item.getId());
        }

        if (ActivityCompat.checkSelfPermission(getActivity(),
                android.Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
        }

        Location myLoc = getMyLocation();
        if (myLoc != null) {
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(
                    new LatLng(myLoc.getLatitude(), myLoc.getLongitude()), 13));
        } else {
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(41.9981, 21.4254), 11));//ako ne znae lok na skopje
        }
    }

    //tekovna lokacija
    private Location getMyLocation() {
        LocationManager lm =
                (LocationManager) getActivity().getSystemService(Context.LOCATION_SERVICE);

        if (ActivityCompat.checkSelfPermission(getActivity(),
                android.Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION}, 1);
            return null;
        }

        Location loc = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);
        if (loc == null) {
            loc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
        }
        if (loc == null) {
            loc = lm.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER);
        }
        return loc;
    }
}