package com.example.applicationprojectdesign;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class NotificationViewHolder extends RecyclerView.ViewHolder {

    TextView titleView, dataView;
    TextView dateView;
    TextView timeView;

    public NotificationViewHolder(@NonNull View itemView){
        super(itemView);
        titleView = itemView.findViewById(R.id.textViewTitle);
        dataView = itemView.findViewById(R.id.textViewData);
        dateView = itemView.findViewById(R.id.textViewDate);
        timeView = itemView.findViewById(R.id.textViewTime);
    }
}
