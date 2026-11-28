package com.makemytrip.makemytrip.models;

public class RefundCalculationResult {
    private String bookingId;
    private double originalAmount;
    private double refundPercentage;
    private double refundAmount;
    private double nonRefundableAmount;
    private String policyId;
    private String policyDescription;
    private String status;
    private String expectedTimeline;

    public RefundCalculationResult() {}

    public RefundCalculationResult(String bookingId, double originalAmount, double refundPercentage,
                                   double refundAmount, double nonRefundableAmount, String policyId,
                                   String policyDescription, String status, String expectedTimeline) {
        this.bookingId = bookingId;
        this.originalAmount = originalAmount;
        this.refundPercentage = refundPercentage;
        this.refundAmount = refundAmount;
        this.nonRefundableAmount = nonRefundableAmount;
        this.policyId = policyId;
        this.policyDescription = policyDescription;
        this.status = status;
        this.expectedTimeline = expectedTimeline;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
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

    public String getPolicyId() {
        return policyId;
    }

    public void setPolicyId(String policyId) {
        this.policyId = policyId;
    }

    public String getPolicyDescription() {
        return policyDescription;
    }

    public void setPolicyDescription(String policyDescription) {
        this.policyDescription = policyDescription;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getExpectedTimeline() {
        return expectedTimeline;
    }

    public void setExpectedTimeline(String expectedTimeline) {
        this.expectedTimeline = expectedTimeline;
    }
}

