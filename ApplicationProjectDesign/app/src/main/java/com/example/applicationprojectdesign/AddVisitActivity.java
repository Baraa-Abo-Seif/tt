package com.example.applicationprojectdesign;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.DialogFragment;

import java.util.Calendar;

public class AddVisitActivity extends AppCompatActivity implements TimePickerFragment.OnTimeSelectedListener {

    private EditText inputFieldDate;
    private Button timePickerButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_visit);

        inputFieldDate = findViewById(R.id.inputFieldDate);
        inputFieldDate.setOnClickListener(v -> showDatePickerDialog());

        // Time picker button setup
        timePickerButton = findViewById(R.id.timePickerButton);

        ImageView backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Your function or action
                onBackPressed();  // For example, go back
            }
        });
    }

    // Show the TimePickerDialog when the button is clicked
    public void showTimePickerDialog(View v) {
        DialogFragment newFragment = new TimePickerFragment();
        newFragment.show(getSupportFragmentManager(), "TimePicker");
    }

    // Implement the listener to receive selected time
    @Override
    public void onTimeSelected(int hourOfDay, int minute) {
        // Convert 24-hour format to 12-hour format
        String amPm;
        int hourIn12Format;

        if (hourOfDay >= 12) {
            amPm = "PM";
            hourIn12Format = hourOfDay == 12 ? 12 : hourOfDay - 12;
        } else {
            amPm = "AM";
            hourIn12Format = hourOfDay == 0 ? 12 : hourOfDay; // midnight case
        }

        // Format minute to always show two digits
        String formattedMinute = String.format("%02d", minute);

        // Set the time on the button text
        String selectedTime = String.format("%d:%s %s", hourIn12Format, formattedMinute, amPm);
        timePickerButton.setText(selectedTime);
    }

    private void showDatePickerDialog() {
        // Get current date
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        // Create a DatePickerDialog
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    // Date is selected, update the EditText
                    selectedMonth = selectedMonth + 1; // Months are indexed from 0
                    String selectedDate = String.format("%02d / %02d / %04d", selectedDay, selectedMonth, selectedYear);
                    inputFieldDate.setText(selectedDate);
                },
                year, month, day
        );

        datePickerDialog.show();
    }
}