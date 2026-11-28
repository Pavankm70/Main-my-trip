package com.makemytrip.makemytrip.models;

public class CancellationRequest {
    private String userId;
    private String bookingId;
    private String reason;
    private String cancellationNote;

    public CancellationRequest() {}

    public CancellationRequest(String userId, String bookingId, String reason, String cancellationNote) {
        this.userId = userId;
        this.bookingId = bookingId;
        this.reason = reason;
        this.cancellationNote = cancellationNote;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getCancellationNote() {
        return cancellationNote;
    }

    public void setCancellationNote(String cancellationNote) {
        this.cancellationNote = cancellationNote;
    }
}

