package com.makemytrip.makemytrip.models;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Document(collection = "reviews")
@CompoundIndexes({
        @CompoundIndex(name = "target_type_id_idx", def = "{'targetType': 1, 'targetId': 1}"),
        @CompoundIndex(name = "target_status_created_idx", def = "{'targetType': 1, 'targetId': 1, 'status': 1, 'createdAt': -1}"),
        @CompoundIndex(name = "user_booking_unique_idx", def = "{'userId': 1, 'bookingId': 1}", unique = true, sparse = true)
})
public class Review {

    @Id
    private String id;

    @Indexed
    private String userId;
    private String userFullName;
    private String userEmail;

    @Indexed
    private String targetType; // "HOTEL" or "FLIGHT"

    @Indexed
    private String targetId;
    private String targetName;

    @Indexed
    private String bookingId;

    private int rating; // 1 to 5 stars
    private String title;
    private String comment;

    private List<String> photos = new ArrayList<>();

    private int helpfulCount = 0;
    private Set<String> helpfulUserIds = new HashSet<>();

    private int reportCount = 0;

    @Indexed
    private String status = "APPROVED"; // "APPROVED", "HIDDEN", "REPORTED"

    private String createdAt;
    private String updatedAt;

    public Review() {
        Instant now = Instant.now();
        this.createdAt = now.toString();
        this.updatedAt = now.toString();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserFullName() {
        return userFullName;
    }

    public void setUserFullName(String userFullName) {
        this.userFullName = userFullName;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }

    public String getTargetId() {
        return targetId;
    }

    public void setTargetId(String targetId) {
        this.targetId = targetId;
    }

    public String getTargetName() {
        return targetName;
    }

    public void setTargetName(String targetName) {
        this.targetName = targetName;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public List<String> getPhotos() {
        return photos;
    }

    public void setPhotos(List<String> photos) {
        this.photos = photos != null ? photos : new ArrayList<>();
    }

    public int getHelpfulCount() {
        return helpfulCount;
    }

    public void setHelpfulCount(int helpfulCount) {
        this.helpfulCount = helpfulCount;
    }

    public Set<String> getHelpfulUserIds() {
        return helpfulUserIds;
    }

    public void setHelpfulUserIds(Set<String> helpfulUserIds) {
        this.helpfulUserIds = helpfulUserIds != null ? helpfulUserIds : new HashSet<>();
    }

    public int getReportCount() {
        return reportCount;
    }

    public void setReportCount(int reportCount) {
        this.reportCount = reportCount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}

