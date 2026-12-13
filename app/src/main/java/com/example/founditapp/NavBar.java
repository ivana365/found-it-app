package com.example.founditapp;

import android.app.Activity;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

public class NavBar {

    // which: "home", "add", "map" или "" (ништо не е избрано)
    public static void select(Activity activity, String which) {
        update((ImageButton) activity.findViewById(R.id.Home),
                (TextView) activity.findViewById(R.id.LabelHome), which.equals("home"));
        update((ImageButton) activity.findViewById(R.id.Add),
                (TextView) activity.findViewById(R.id.LabelAdd), which.equals("add"));
        update((ImageButton) activity.findViewById(R.id.Map),
                (TextView) activity.findViewById(R.id.LabelMap), which.equals("map"));
    }

    private static void update(ImageButton button, TextView label, boolean selected) {
        button.setSelected(selected);
        if (selected) {
            label.setVisibility(View.VISIBLE);
        } else {
            label.setVisibility(View.GONE);
        }
    }
}