package com.example.applicationprojectdesign;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class VisitAdapter extends RecyclerView.Adapter<VisitViewHolder> {

    Context context;
    List<Visit> visits;

    public VisitAdapter(Context context, List<Visit> visits) {
        this.context = context;
        this.visits = visits;
    }

    @NonNull
    @Override
    public VisitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VisitViewHolder(LayoutInflater.from(context).inflate(R.layout.item_visits,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull VisitViewHolder holder, int position) {
        Log.d("Adapter", "Binding item at position: " + position);
        holder.titleView.setText(visits.get(position).getTitle());
        holder.timeView.setText(visits.get(position).getTime());
        holder.dateView.setText(visits.get(position).getDate());

    }

    @Override
    public int getItemCount() {
        Log.d("Adapter", "Number of items: " + visits.size());
        return visits.size();
    }
}
