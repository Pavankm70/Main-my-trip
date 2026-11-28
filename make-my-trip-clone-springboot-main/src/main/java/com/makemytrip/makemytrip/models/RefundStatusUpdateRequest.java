package com.makemytrip.makemytrip.models;

public class RefundStatusUpdateRequest {
    private String adminUserId;
    private String status;
    private String note;

    public RefundStatusUpdateRequest() {}

    public RefundStatusUpdateRequest(String adminUserId, String status, String note) {
        this.adminUserId = adminUserId;
        this.status = status;
        this.note = note;
    }

    public String getAdminUserId() {
        return adminUserId;
    }

    public void setAdminUserId(String adminUserId) {
        this.adminUserId = adminUserId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}

