package com.example.applicationprojectdesign;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class VisitViewHolder extends RecyclerView.ViewHolder {

    TextView titleView;
    TextView dateView;
    TextView timeView;

    public VisitViewHolder(@NonNull View itemView){
        super(itemView);
        titleView = itemView.findViewById(R.id.textViewTitle);
        dateView = itemView.findViewById(R.id.textViewDate);
        timeView = itemView.findViewById(R.id.textViewTime);
    }
}
