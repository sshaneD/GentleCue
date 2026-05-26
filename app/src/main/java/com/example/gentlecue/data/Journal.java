package com.example.gentlecue.data;

import java.util.Date;

public class Journal {

    private int journalID;
    private String journalDate;
    private String note;

    public Journal() {
        this.journalID = -1;
        this.journalDate = null;
        this.note = null;
    }

    public String getJournalDate() {
        return journalDate;
    }

    public void setJournalDate(String journalDate) {
        this.journalDate = journalDate;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public int getJournalID() {
        return journalID;
    }

    public void setJournalID(int journalID) {
        this.journalID = journalID;
    }

}
