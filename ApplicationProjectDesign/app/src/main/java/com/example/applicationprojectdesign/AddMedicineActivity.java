package com.example.applicationprojectdesign;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class AddMedicineActivity extends AppCompatActivity {

    TextView numberOfPillsSpinner, dosageTimingSpinner;
    int selectedPillCount = -1;  // Default value indicating no selection for pills
    boolean[] selectedTimings;   // Array to track selected dosage timings
    String[] pillCountsArray, dosageTimingsArray;
    ArrayList<String> selectedDosageList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_medicine);

        // Initialize the TextViews
        numberOfPillsSpinner = findViewById(R.id.numberOfPillsSpinner);
        dosageTimingSpinner = findViewById(R.id.dosageTimingSpinner);

        // Initialize the arrays
        pillCountsArray = new String[]{"1", "2", "3", "4", "5", "6", "7", "8", "9", "10"};
        dosageTimingsArray = new String[]{"Saturday", "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
        selectedTimings = new boolean[dosageTimingsArray.length]; // Initializes all to false

        // Handle click event for the Number of Pills spinner
        numberOfPillsSpinner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder builder = new AlertDialog.Builder(AddMedicineActivity.this);
                builder.setTitle("Select Number of Pills");

                // Single-choice list for pills
                builder.setSingleChoiceItems(pillCountsArray, selectedPillCount, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        selectedPillCount = which;
                    }
                });

                builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (selectedPillCount != -1) {
                            numberOfPillsSpinner.setText(pillCountsArray[selectedPillCount]);
                        }
                    }
                });

                builder.setNegativeButton("Cancel", null);
                builder.show();
            }
        });

        // Handle click event for the Dosage Timing spinner (Multi-Select)
        dosageTimingSpinner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder builder = new AlertDialog.Builder(AddMedicineActivity.this);
                builder.setTitle("Select Dosage Timing");

                // Multi-choice list for dosage timings
                builder.setMultiChoiceItems(dosageTimingsArray, selectedTimings, new DialogInterface.OnMultiChoiceClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which, boolean isChecked) {
                        // Update selected items
                        selectedTimings[which] = isChecked;
                        if (isChecked) {
                            selectedDosageList.add(dosageTimingsArray[which]);  // Add if selected
                        } else {
                            selectedDosageList.remove(dosageTimingsArray[which]);  // Remove if deselected
                        }
                    }
                });

                builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // Display selected dosage timings in TextView
                        dosageTimingSpinner.setText(TextUtils.join(", ", selectedDosageList));
                    }
                });

                builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();  // Close dialog
                    }
                });

                builder.show();
            }
        });

        ImageView backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Your function or action
                onBackPressed();  // For example, go back
            }
        });
    }
}