package com.example.founditapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ViewHolder> {

    private List<Item> itemList;
    private int rowLayout;
    private Context mContext;
    private DatabaseHelper dbHelper;

    //elementi od edna karticka
    public class ViewHolder extends RecyclerView.ViewHolder {
        public ImageView itemImage;
        public TextView itemName;
        public TextView itemCategory;
        public TextView itemLocation;
        public TextView itemType;
        public TextView itemTime;
        public ImageButton itemFavourite;

        public ViewHolder(View itemView) {
            super(itemView);
            itemImage = (ImageView) itemView.findViewById(R.id.itemSlika);
            itemName = (TextView) itemView.findViewById(R.id.itemIme);
            itemCategory = (TextView) itemView.findViewById(R.id.itemCategory);
            itemLocation = (TextView) itemView.findViewById(R.id.itemLokacija);
            itemType = (TextView) itemView.findViewById(R.id.itemLostFound);
            itemTime = (TextView) itemView.findViewById(R.id.itemTime);
            itemFavourite = (ImageButton) itemView.findViewById(R.id.itemFavourite);
        }
    }

    //konstruktor
    public ItemAdapter(List<Item> itemList, int rowLayout, Context context) {
        this.itemList = itemList;
        this.rowLayout = rowLayout;
        this.mContext = context;
        this.dbHelper = new DatabaseHelper(context);
    }

    //nova karticka
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(rowLayout, viewGroup, false);
        return new ViewHolder(v);
    }

    //karticka so podatoci od objava
    @Override
    public void onBindViewHolder(final ViewHolder viewHolder, int i) {
        final Item item = itemList.get(i);

        viewHolder.itemName.setText(item.getName());
        viewHolder.itemCategory.setText(item.getCategory());
        viewHolder.itemLocation.setText(item.getLocation());
        viewHolder.itemType.setText(item.getType());
        viewHolder.itemTime.setText(item.getDate());

        if ("Found".equals(item.getType())) {
            viewHolder.itemType.setBackgroundResource(R.drawable.bg_chip_found);
            viewHolder.itemType.setTextColor(ContextCompat.getColor(mContext, R.color.chip_found_text));
        } else {
            viewHolder.itemType.setBackgroundResource(R.drawable.bg_chip_lost);
            viewHolder.itemType.setTextColor(ContextCompat.getColor(mContext, R.color.chip_lost_text));
        }

        if (item.getPhoto() != null && item.getPhoto().length() > 0) {
            try {
                viewHolder.itemImage.setImageURI(Uri.parse(item.getPhoto()));
            } catch (SecurityException e) {
                viewHolder.itemImage.setImageResource(R.drawable.logo);
            }
        } else {
            viewHolder.itemImage.setImageResource(R.drawable.logo);
        }

        //favs
        SharedPreferences prefs = mContext.getSharedPreferences("founditapp", Context.MODE_PRIVATE);
        final int userId = prefs.getInt("userId", -1);

        if (dbHelper.isFavourite(userId, item.getId())) {
            viewHolder.itemFavourite.setImageResource(R.drawable.baseline_favorite_24);
        } else {
            viewHolder.itemFavourite.setImageResource(R.drawable.baseline_favorite_border_24);
        }

        viewHolder.itemFavourite.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (dbHelper.isFavourite(userId, item.getId())) {
                    dbHelper.removeFavourite(userId, item.getId());
                    viewHolder.itemFavourite.setImageResource(R.drawable.baseline_favorite_border_24);
                } else {
                    dbHelper.addFavourite(userId, item.getId());
                    viewHolder.itemFavourite.setImageResource(R.drawable.baseline_favorite_24);
                }
            }
        });

        //intent do details
        viewHolder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(mContext, DetailsActivity.class);
                intent.putExtra("id", item.getId());
                mContext.startActivity(intent);
            }
        });
    }

    //kolku oglasi ima
    @Override
    public int getItemCount() {
        if (itemList == null) {
            return 0;
        } else {
            return itemList.size();
        }
    }
}