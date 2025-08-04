package com.example.applicationprojectdesign;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class NotificationActivity extends AppCompatActivity {

    RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_notification);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        recyclerView = findViewById(R.id.recyclerView);
        genNotification();

        @SuppressLint({"MissingInflatedId", "LocalSuppress"}) ImageView backButton = findViewById(R.id.backNotArrow);
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Your function or action
                onBackPressed();  // For example, go back
            }
        });

    }

    @SuppressLint("NotifyDataSetChanged")
    private void genNotification(){
        List<Notification> notificationList = new ArrayList<Notification>();

        notificationList.add(new Notification("New Caregiver Added", "A new caregiver, Roza, has been added to Ahmmed's care circle.","Sept 20, 2024","3:00 PM"));
        notificationList.add(new Notification("Check-in Alert","Ahmmed hasn't been active for the past hour.","Sept 23, 2024", "1:30 PM"));
        notificationList.add(new Notification("Medication Reminder","It's time for your next dose of Donepezil","Sept 25, 2024", "3:00 PM"));

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        NotificationAdapter adapter = new NotificationAdapter(this, notificationList);
        recyclerView.setAdapter(adapter);
        adapter.notifyDataSetChanged();
    }
}