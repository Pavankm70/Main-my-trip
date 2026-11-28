package com.makemytrip.makemytrip.models;

public class ReviewReportRequest {
    private String reason;
    private String details;

    public ReviewReportRequest() {}

    public ReviewReportRequest(String reason, String details) {
        this.reason = reason;
        this.details = details;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }
}

