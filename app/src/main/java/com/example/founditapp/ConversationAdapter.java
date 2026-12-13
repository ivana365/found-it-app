package com.example.founditapp;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ConversationAdapter extends RecyclerView.Adapter<ConversationAdapter.ViewHolder> {

    private List<Conversation> conversationList;
    private int rowLayout;
    private Context mContext;

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView convName;
        public TextView convTime;
        public TextView convLast;

        public ViewHolder(View itemView) {
            super(itemView);
            convName = (TextView) itemView.findViewById(R.id.convName);
            convTime = (TextView) itemView.findViewById(R.id.convTime);
            convLast = (TextView) itemView.findViewById(R.id.convLast);
        }
    }

    public ConversationAdapter(List<Conversation> conversationList, int rowLayout, Context context) {
        this.conversationList = conversationList;
        this.rowLayout = rowLayout;
        this.mContext = context;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext()).inflate(rowLayout, viewGroup, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder viewHolder, int i) {
        final Conversation c = conversationList.get(i);
        viewHolder.convName.setText(c.getName());
        viewHolder.convTime.setText(c.getTime());
        viewHolder.convLast.setText(c.getLastMessage());

        viewHolder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(mContext, MessageActivity.class);
                intent.putExtra("item_id", c.getItemId());
                intent.putExtra("receiver_id", c.getOtherId());
                mContext.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return conversationList == null ? 0 : conversationList.size();
    }
}
