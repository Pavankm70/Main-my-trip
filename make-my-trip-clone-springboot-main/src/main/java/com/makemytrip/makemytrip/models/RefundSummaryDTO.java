package com.makemytrip.makemytrip.models;

public class RefundSummaryDTO {
    private String userId;
    private String userEmail;
    private String userName;
    private String bookingId;
    private String bookingType;
    private String refundId;
    private String refundStatus;
    private double originalAmount;
    private double refundPercentage;
    private double refundAmount;
    private double nonRefundableAmount;
    private String cancellationReason;
    private String cancellationNote;
    private String cancelledAt;
    private String expectedRefundAt;
    private String refundUpdatedAt;
    private String refundPolicyId;
    private String refundUpdatedBy;

    public RefundSummaryDTO() {}

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public String getBookingType() {
        return bookingType;
    }

    public void setBookingType(String bookingType) {
        this.bookingType = bookingType;
    }

    public String getRefundId() {
        return refundId;
    }

    public void setRefundId(String refundId) {
        this.refundId = refundId;
    }

    public String getRefundStatus() {
        return refundStatus;
    }

    public void setRefundStatus(String refundStatus) {
        this.refundStatus = refundStatus;
    }

    public double getOriginalAmount() {
        return originalAmount;
    }

    public void setOriginalAmount(double originalAmount) {
        this.originalAmount = originalAmount;
    }

    public double getRefundPercentage() {
        return refundPercentage;
    }

    public void setRefundPercentage(double refundPercentage) {
        this.refundPercentage = refundPercentage;
    }

    public double getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(double refundAmount) {
        this.refundAmount = refundAmount;
    }

    public double getNonRefundableAmount() {
        return nonRefundableAmount;
    }

    public void setNonRefundableAmount(double nonRefundableAmount) {
        this.nonRefundableAmount = nonRefundableAmount;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public void setCancellationReason(String cancellationReason) {
        this.cancellationReason = cancellationReason;
    }

    public String getCancellationNote() {
        return cancellationNote;
    }

    public void setCancellationNote(String cancellationNote) {
        this.cancellationNote = cancellationNote;
    }

    public String getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(String cancelledAt) {
        this.cancelledAt = cancelledAt;
    }

    public String getExpectedRefundAt() {
        return expectedRefundAt;
    }

    public void setExpectedRefundAt(String expectedRefundAt) {
        this.expectedRefundAt = expectedRefundAt;
    }

    public String getRefundUpdatedAt() {
        return refundUpdatedAt;
    }

    public void setRefundUpdatedAt(String refundUpdatedAt) {
        this.refundUpdatedAt = refundUpdatedAt;
    }

    public String getRefundPolicyId() {
        return refundPolicyId;
    }

    public void setRefundPolicyId(String refundPolicyId) {
        this.refundPolicyId = refundPolicyId;
    }

    public String getRefundUpdatedBy() {
        return refundUpdatedBy;
    }

    public void setRefundUpdatedBy(String refundUpdatedBy) {
        this.refundUpdatedBy = refundUpdatedBy;
    }
}

