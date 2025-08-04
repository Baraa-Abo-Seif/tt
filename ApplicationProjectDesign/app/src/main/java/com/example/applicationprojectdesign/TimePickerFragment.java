package com.example.applicationprojectdesign;

import android.app.Dialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.widget.TimePicker;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import java.util.Calendar;

public class TimePickerFragment extends DialogFragment implements TimePickerDialog.OnTimeSetListener {

    public interface OnTimeSetListener {
        void onTimeSet(int hourOfDay, int minute);
    }

    // Define an interface to pass the selected time to the activity
    public interface OnTimeSelectedListener {
        void onTimeSelected(int hourOfDay, int minute);
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        // Set current time as default
        final Calendar c = Calendar.getInstance();
        int hour = c.get(Calendar.HOUR_OF_DAY);
        int minute = c.get(Calendar.MINUTE);

        return new TimePickerDialog(getActivity(), this, hour, minute, DateFormat.is24HourFormat(getActivity()));
    }

    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
        // Get the hosting activity and check if it implements the interface
        OnTimeSelectedListener listener = (OnTimeSelectedListener) getActivity();
        if (listener != null) {
            listener.onTimeSelected(hourOfDay, minute); // Pass the selected time to the activity
        }
    }
    }





