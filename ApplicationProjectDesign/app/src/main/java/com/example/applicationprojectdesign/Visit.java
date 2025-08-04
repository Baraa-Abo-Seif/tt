package com.example.applicationprojectdesign;

import androidx.annotation.NonNull;

public class Visit {
    String title;
    String date;
    String time;

    public Visit(String title, String date, String time) {
        this.title = title;
        this.date = date;
        this.time = time;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getTitle() {
        return title;
    }

    @NonNull
    @Override
    public String toString() {
        return "Visit{" +
                "title='" + title + '\'' +
                ", date='" + date + '\'' +
                ", time='" + time + '\'' +
                '}';
    }

    public void setTitle(String title) {
        this.title = title;
    }
}
