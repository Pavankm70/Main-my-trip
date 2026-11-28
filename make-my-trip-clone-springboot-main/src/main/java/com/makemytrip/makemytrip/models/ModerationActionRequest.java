package com.makemytrip.makemytrip.models;

public class ModerationActionRequest {
    private String action; // "APPROVE", "HIDE", "DELETE", "DISMISS"
    private String notes;

    public ModerationActionRequest() {}

    public ModerationActionRequest(String action, String notes) {
        this.action = action;
        this.notes = notes;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}

