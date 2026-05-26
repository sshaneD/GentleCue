package com.example.gentlecue.data;

public class CalendarDay {
    public String date;   // "2026-03-21"
    public int dayNumber;
    public boolean isEmpty;

    public CalendarDay(String date, int dayNumber, boolean isEmpty) {
        this.date = date;
        this.dayNumber = dayNumber;
        this.isEmpty = isEmpty;
    }
}
