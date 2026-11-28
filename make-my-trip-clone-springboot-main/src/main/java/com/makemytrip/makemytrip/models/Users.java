package com.makemytrip.makemytrip.models;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.ArrayList;
@Document(collection = "users")
public class Users {
    @Id
    private String _id;
    private String firstName;
    private String lastName;
    private String email;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;
    private String role;
    private String phoneNumber;
    private String token;
    private List<Booking> bookings = new ArrayList<>();;


    public String getFirstName() {return firstName;}
    public String getId() {
        return _id;
    }
    public void setId(String id) {
        this._id = id;
    }
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    public String getLastName() {
        return lastName;
    }
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    public String getPhoneNumber() {
        return phoneNumber;
    }
    public String getPassword() {return password;}
    public String getEmail() {return email;}
    public void setEmail(String email) {this.email = email;}
    public String getRole() {return role;}
    public void setPassword(String password) {this.password = password;}
    public void setRole(String role) {this.role = role;}
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public List<Booking> getBookings(){return bookings;}
    public void setBookings(List<Booking> bookings){this.bookings=bookings;}


    public static class Booking{
        private String id;
        private String type;
        private String bookingId;
        private String date;
        private String createdAt;
        private int quantity;
        private double totalPrice;

        // Cancellation and Refund extension fields (backward-compatible)
        private String bookingStatus = "CONFIRMED";
        private String cancellationReason;
        private String cancellationNote;
        private String cancelledAt;
        private String refundId;
        private String refundStatus;
        private Double originalAmount;
        private Double refundPercentage;
        private Double refundAmount;
        private Double nonRefundableAmount;
        private String refundPolicyId;
        private String expectedRefundAt;
        private String refundUpdatedAt;
        private String refundUpdatedBy;

        // Getters and Setters
        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getBookingId() {
            return bookingId;
        }

        public void setBookingId(String bookingId) {
            this.bookingId = bookingId;
        }

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(String createdAt) {
            this.createdAt = createdAt;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public double getTotalPrice() {
            return totalPrice;
        }

        public void setTotalPrice(double totalPrice) {
            this.totalPrice = totalPrice;
        }

        public String getBookingStatus() {
            return bookingStatus != null ? bookingStatus : "CONFIRMED";
        }

        public void setBookingStatus(String bookingStatus) {
            this.bookingStatus = bookingStatus;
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

        public Double getOriginalAmount() {
            return originalAmount != null ? originalAmount : totalPrice;
        }

        public void setOriginalAmount(Double originalAmount) {
            this.originalAmount = originalAmount;
        }

        public Double getRefundPercentage() {
            return refundPercentage;
        }

        public void setRefundPercentage(Double refundPercentage) {
            this.refundPercentage = refundPercentage;
        }

        public Double getRefundAmount() {
            return refundAmount;
        }

        public void setRefundAmount(Double refundAmount) {
            this.refundAmount = refundAmount;
        }

        public Double getNonRefundableAmount() {
            return nonRefundableAmount;
        }

        public void setNonRefundableAmount(Double nonRefundableAmount) {
            this.nonRefundableAmount = nonRefundableAmount;
        }

        public String getRefundPolicyId() {
            return refundPolicyId;
        }

        public void setRefundPolicyId(String refundPolicyId) {
            this.refundPolicyId = refundPolicyId;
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

        public String getRefundUpdatedBy() {
            return refundUpdatedBy;
        }

        public void setRefundUpdatedBy(String refundUpdatedBy) {
            this.refundUpdatedBy = refundUpdatedBy;
        }
    }
}