package com.example.founditapp;

import android.content.Context;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.ViewHolder> {

    private List<Message> messageList;
    private int rowLayout;
    private Context mContext;

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView messageText;

        public ViewHolder(View itemView) {
            super(itemView);
            messageText = (TextView) itemView.findViewById(R.id.messageText);
        }
    }

    public MessageAdapter(List<Message> messageList, int rowLayout, Context context) {
        this.messageList = messageList;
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
        Message m = messageList.get(i);
        viewHolder.messageText.setText(m.getText());

        LinearLayout.LayoutParams params =
                (LinearLayout.LayoutParams) viewHolder.messageText.getLayoutParams();
        if (m.isSent()) {
            //moja poraka, desno, temna
            params.gravity = Gravity.END;
            viewHolder.messageText.setBackgroundResource(R.drawable.bg_bubble_sent);
            viewHolder.messageText.setTextColor(mContext.getResources().getColor(R.color.white));
        } else {
            //poraka od drugiot, levo, svetla
            params.gravity = Gravity.START;
            viewHolder.messageText.setBackgroundResource(R.drawable.bg_bubble_received);
            viewHolder.messageText.setTextColor(mContext.getResources().getColor(R.color.text_primary));
        }
        viewHolder.messageText.setLayoutParams(params);
    }

    @Override
    public int getItemCount() {
        if (messageList == null) {
            return 0;
        } else {
            return messageList.size();
        }
    }
}