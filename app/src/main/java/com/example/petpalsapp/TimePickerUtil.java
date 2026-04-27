package com.example.petpalsapp;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class TimePickerUtil {

    public interface OnTimeSelected {
        void onTime(String time);
    }

    public interface OnDateSelected {
        void onDate(String date);
    }

    // ================= TIME PICKER =================
    public static void showTimePicker(
            Context context,
            TextView targetView,
            OnTimeSelected callback
    ) {

        Calendar cal = Calendar.getInstance();
        int hrs = cal.get(Calendar.HOUR_OF_DAY);
        int min = cal.get(Calendar.MINUTE);

        TimePickerDialog dialog = new TimePickerDialog(
                context,
                AlertDialog.THEME_HOLO_DARK,
                (timePicker, hourOfDay, minute) -> {

                    int hour = hourOfDay;
                    String amPm;

                    if (hour == 0) { hour = 12; amPm = "AM"; }
                    else if (hour < 12) { amPm = "AM"; }
                    else if (hour == 12) { amPm = "PM"; }
                    else { hour -= 12; amPm = "PM"; }

                    String formattedMinute =
                            (minute < 10) ? "0" + minute : String.valueOf(minute);

                    String time = hour + ":" + formattedMinute + " " + amPm;

                    targetView.setText(time);
                    callback.onTime(time);

                },
                hrs,
                min,
                false
        );

        dialog.show();
    }

    // ================= DATE PICKER =================
    public static void showDatePicker(
            Context context,
            TextView targetView,
            OnDateSelected callback
    ) {

        Calendar cal = Calendar.getInstance();

        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH);
        int day = cal.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(
                context,
                AlertDialog.THEME_HOLO_DARK,
                (datePicker, y, m, d) -> {

                    Calendar selected = Calendar.getInstance();
                    selected.set(y, m, d);

                    SimpleDateFormat sdf =
                            new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

                    String date = sdf.format(selected.getTime());

                    targetView.setText(date);
                    callback.onDate(date);
                },
                year,
                month,
                day
        );

        dialog.show();
    }
}
