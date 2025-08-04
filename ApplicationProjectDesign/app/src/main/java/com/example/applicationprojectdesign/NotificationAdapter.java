package com.example.applicationprojectdesign;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationViewHolder> {

    Context context;
    List<Notification> notifications;

    public NotificationAdapter(Context context, List<Notification> notifications) {
        this.context = context;
        this.notifications = notifications;
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new NotificationViewHolder(LayoutInflater.from(context).inflate(R.layout.item_notification,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        Log.d("Adapter", "Binding item at position: " + position);
        holder.titleView.setText(notifications.get(position).getTitle());
        holder.dataView.setText(notifications.get(position).getData());
        holder.timeView.setText(notifications.get(position).getTime());
        holder.dateView.setText(notifications.get(position).getDate());

    }

    @Override
    public int getItemCount() {
        Log.d("Adapter", "Number of items: " + notifications.size());
        return notifications.size();
    }
}
